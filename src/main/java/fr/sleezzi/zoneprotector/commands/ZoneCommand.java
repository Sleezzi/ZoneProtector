package fr.sleezzi.zoneprotector.commands;


import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import fr.sleezzi.zoneprotector.Player;
import fr.sleezzi.zoneprotector.ZoneProtector;
import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.listeners.SelectionToolListeners;
import fr.sleezzi.zoneprotector.selection.PlayerSelection;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;

public class ZoneCommand {
    private static SuggestionProvider<ServerCommandSource> suggestZoneNames(ZoneManager zoneManager) {
        return (ctx, builder) -> {
            zoneManager.getAllZones().stream()
                    .map(ProtectedZone::getName)
                    .filter(name -> name.toLowerCase().startsWith(builder.getRemaining().toLowerCase()))
                    .forEach(builder::suggest);
            return builder.buildFuture();
        };
    }
    private static final SuggestionProvider<ServerCommandSource> SUGGEST_FLAGS = (ctx, builder) -> {
        for (ProtectedZone.Flag flag : ProtectedZone.Flag.values()) {
            if (flag.name().toLowerCase().startsWith(builder.getRemaining().toLowerCase())) {
                builder.suggest(flag.name());
            }
        }
        return builder.buildFuture();
    };
    private static final SuggestionProvider<ServerCommandSource> SUGGEST_BOOL = (ctx, builder) -> {
        List.of("true", "false").stream()
                .filter(v -> v.startsWith(builder.getRemaining().toLowerCase()))
                .forEach(builder::suggest);
        return builder.buildFuture();
    };

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher, ZoneManager zoneManager) {
        dispatcher.register(
                CommandManager.literal("zone")
                        .requires(src -> src.getPlayer() != null && Player.isOp(src.getPlayer(), src.getWorld())) // Seuls les ops
                        // /zone create <nom>
                        .then(CommandManager.literal("create")
                                .then(CommandManager.argument("name", StringArgumentType.word())
                                        .executes(ctx -> {
                                            String name = StringArgumentType.getString(ctx, "name");
                                            return createZone(ctx.getSource(), zoneManager, name);
                                        })
                                )
                        )

                        // /zone delete <nom>
                        .then(CommandManager.literal("delete")
                                .then(
                                        CommandManager
                                                .argument("name", StringArgumentType.word())
                                                .suggests(suggestZoneNames(zoneManager))
                                                .executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    return deleteZone(ctx.getSource(), zoneManager, name);
                                                })
                                )
                        )

                        // /zone list
                        .then(CommandManager.literal("list")
                                .executes(ctx -> listZones(ctx.getSource(), zoneManager))
                        )

                        // /zone info <nom>
                        .then(CommandManager.literal("info")
                                .then(
                                        CommandManager
                                                .argument("name", StringArgumentType.word())
                                                .suggests(suggestZoneNames(zoneManager))
                                                .executes(ctx -> {
                                                    String name = StringArgumentType.getString(ctx, "name");
                                                    return infoZone(ctx.getSource(), zoneManager, name);
                                                })
                                )
                        )

                        // /zone flag <nom> <flag> <true|false>
                        .then(CommandManager.literal("flag")
                                .then(
                                        CommandManager
                                                .argument("name", StringArgumentType.word())
                                                .suggests(suggestZoneNames(zoneManager))
                                                .then(
                                                        CommandManager
                                                                .argument("flag", StringArgumentType.word())
                                                                .suggests(SUGGEST_FLAGS)
                                                                .then(
                                                                        CommandManager
                                                                                .argument("value", StringArgumentType.word())
                                                                                .suggests(SUGGEST_BOOL)
                                                                                .executes(ctx -> {
                                                                                    String name  = StringArgumentType.getString(ctx, "name");
                                                                                    String flag  = StringArgumentType.getString(ctx, "flag");
                                                                                    String value = StringArgumentType.getString(ctx, "value");
                                                                                    return setFlag(ctx.getSource(), zoneManager, name, flag, value);
                                                                                })
                                                )
                                        )
                                )
                        )

                        // /zone wand  — donne l'outil de sélection
                        .then(CommandManager.literal("wand")
                                .executes(ctx -> giveWand(ctx.getSource()))
                        )
        );
    }

    private static int createZone(ServerCommandSource source, ZoneManager zoneManager, String name) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("Cette commande doit être exécutée par un joueur."));
            return 0;
        }

        PlayerSelection sel = SelectionToolListeners.getSelection(player.getUuid());
        if (!sel.isComplete()) {
            source.sendError(Text.literal("Sélectionnez d'abord deux positions avec le wand (/zone wand)."));
            return 0;
        }

        ProtectedZone zone = new ProtectedZone(
                name, sel.getWorldId(), sel.getPos1(), sel.getPos2(), player.getUuid()
        );

        if (!zoneManager.addZone(zone)) {
            source.sendError(Text.literal("Une zone avec ce nom existe déjà."));
            return 0;
        }

        sel.reset();
        source.sendFeedback(() -> Text.literal(
                "§aZone §e" + name + " §acréée (" + zone.getVolume() + " blocs)."
        ), true);
        return 1;
    }

    private static int deleteZone(ServerCommandSource source, ZoneManager zoneManager, String name) {
        if (!zoneManager.removeZone(name)) {
            source.sendError(Text.literal("Zone '" + name + "' introuvable."));
            return 0;
        }
        source.sendFeedback(() -> Text.literal("§cZone §e" + name + " §csupprimée."), true);
        return 1;
    }

    private static int listZones(ServerCommandSource source, ZoneManager zoneManager) {
        List<ProtectedZone> zones = zoneManager.getAllZones();
        if (zones.isEmpty()) {
            source.sendFeedback(() -> Text.literal("§7Aucune zone protégée."), false);
            return 1;
        }
        source.sendFeedback(() -> Text.literal("§6=== Zones protégées ==="), false);
        for (ProtectedZone z : zones) {
            source.sendFeedback(() -> Text.literal(
                    "§e" + z.getName() + " §7[" + z.getWorldId() + "] " +
                            z.getMin() + " → " + z.getMax()
            ), false);
        }
        return 1;
    }

    private static int infoZone(ServerCommandSource source, ZoneManager zoneManager, String name) {
        return zoneManager.getZone(name).map(zone -> {
            source.sendFeedback(() -> Text.literal("§6=== Zone : §e" + zone.getName() + " §6==="), false);
            source.sendFeedback(() -> Text.literal("§7Monde : " + zone.getWorldId()), false);
            source.sendFeedback(() -> Text.literal("§7Min : " + zone.getMin()), false);
            source.sendFeedback(() -> Text.literal("§7Max : " + zone.getMax()), false);
            source.sendFeedback(() -> Text.literal("§7Volume : " + zone.getVolume() + " blocs"), false);
            source.sendFeedback(() -> Text.literal("§7Flags :"), false);
            zone.getFlags().forEach((flag, enabled) ->
                    source.sendFeedback(() -> Text.literal(
                            "  §7- " + flag.name() + " : " + (enabled ? "§aON" : "§cOFF")
                    ), false)
            );
            return 1;
        }).orElseGet(() -> {
            source.sendError(Text.literal("Zone '" + name + "' introuvable."));
            return 0;
        });
    }

    private static int setFlag(ServerCommandSource source, ZoneManager zoneManager,
                               String name, String flagStr, String valueStr) {
        ProtectedZone zone = zoneManager.getZone(name).orElse(null);
        if (zone == null) {
            source.sendError(Text.literal("Zone '" + name + "' introuvable."));
            return 0;
        }

        ProtectedZone.Flag flag;
        try {
            flag = ProtectedZone.Flag.valueOf(flagStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            source.sendError(Text.literal(
                    "Flag invalide. Valeurs possibles : BLOCK_BREAK, BLOCK_PLACE, MOB_DAMAGE, PVP"
            ));
            return 0;
        }

        boolean value = valueStr.equalsIgnoreCase("true") || valueStr.equals("1");
        zone.setFlag(flag, value);
        zoneManager.saveZone(zone);

        source.sendFeedback(() -> Text.literal(
                "§aFlag §e" + flag.name() + " §adéfini à §e" + value + " §apour la zone §e" + name
        ), true);
        return 1;
    }

    private static int giveWand(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("Commande joueur uniquement."));
            return 0;
        }
        net.minecraft.item.ItemStack wand = new net.minecraft.item.ItemStack(
                fr.sleezzi.zoneprotector.selection.SelectionTool.WAND_ITEM
        );
        player.getInventory().insertStack(wand);
        source.sendFeedback(() -> Text.literal(
                "§aOutil de sélection donné. §7Clic gauche = Pos1, Clic droit = Pos2."
        ), false);
        return 1;
    }
}
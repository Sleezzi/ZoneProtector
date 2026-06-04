package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.selection.PlayerSelection;
import fr.sleezzi.zoneprotector.selection.SelectionTool;
import fr.sleezzi.zoneprotector.Player;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class SelectionToolListeners {
    private static final Map<UUID, PlayerSelection> selections = new HashMap<>();
    private final ZoneManager zoneManager;

    public SelectionToolListeners(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    /** Clic gauche = Pos1 */
    public AttackBlockCallback onLeftClick() {
        return (PlayerEntity player, World world, Hand hand, BlockPos pos, Direction direction) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

            ItemStack held = player.getMainHandStack();
            if (!SelectionTool.isWand(held)) return ActionResult.PASS;

            String worldId = world.getRegistryKey().getValue().toString();
            PlayerSelection sel = selections.computeIfAbsent(player.getUuid(), PlayerSelection::new);
            sel.setPos1(worldId, pos);

            Player.success(serverPlayer, "Pos1 définie : (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");

            return ActionResult.FAIL; // Empêche le cassage du bloc
        };
    }

    /** Clic droit = Pos2 */
    public UseBlockCallback onRightClick() {
        return (PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) -> {
            if (world.isClient()) return ActionResult.PASS;
            if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;

            ItemStack held = player.getMainHandStack();
            if (!SelectionTool.isWand(held)) return ActionResult.PASS;

            BlockPos pos = hitResult.getBlockPos();
            String worldId = world.getRegistryKey().getValue().toString();
            PlayerSelection sel = selections.computeIfAbsent(player.getUuid(), PlayerSelection::new);
            sel.setPos2(worldId, pos);

            Player.success(serverPlayer, "Pos2 définie : (" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")");

            return ActionResult.SUCCESS;
        };
    }

    public static Map<UUID, PlayerSelection> getSelections() {
        return selections;
    }

    public static PlayerSelection getSelection(UUID playerId) {
        return selections.computeIfAbsent(playerId, PlayerSelection::new);
    }
}

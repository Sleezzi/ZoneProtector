package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.Player;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class InteractListener implements UseBlockCallback {

    public static boolean isInteractible(BlockState block) {
        String name = Registries.BLOCK.getId(block.getBlock()).toString();
        return (
                block.isIn(BlockTags.DOORS) ||
                block.isIn(BlockTags.TRAPDOORS) ||
                block.isIn(BlockTags.BUTTONS) ||
                block.isIn(BlockTags.ALL_SIGNS) ||
                block.isIn(BlockTags.BEDS) ||
                block.isIn(BlockTags.FENCE_GATES) ||
                block.isIn(BlockTags.CANDLES) ||
                name.equals("minecraft:lever") ||
                name.equals("minecraft:repeater") ||
                name.equals("minecraft:cauldron") ||
                block.hasBlockEntity()
        );
    }

    private final ZoneManager zoneManager;

    public InteractListener(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (world.isClient()) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;

        if (serverPlayer.getGameMode() == GameMode.CREATIVE) return ActionResult.PASS;
//        if (Player.isOp(serverPlayer, world)) return ActionResult.PASS;

        BlockPos pos = hitResult.getBlockPos();
        String worldId = world.getRegistryKey().getValue().toString();

        BlockState block = world.getBlockState(pos);

        if (!isInteractible(block) || player.isSneaky()) return ActionResult.PASS;

        if (zoneManager.isActionBlocked(worldId, pos.offset(hitResult.getSide()), ProtectedZone.Flag.INTERACT)) {
            if (!block.isIn(BlockTags.PRESSURE_PLATES)) { // Ne pas envoyer de message quand un joueur marche sur une plaque de pression
                Player.warn(serverPlayer, "Zone protégée : vous ne pouvez pas interagir avec ce block");
            }

            Player.resync(serverPlayer);

            return ActionResult.FAIL;
        }
        return ActionResult.PASS;
    }
}
package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.Player;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class BlockBreakListener implements PlayerBlockBreakEvents.Before {

    private final ZoneManager zoneManager;

    public BlockBreakListener(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    @Override
    public boolean beforeBlockBreak(World world, PlayerEntity player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
        if (world.isClient()) return true;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return true;

        if (serverPlayer.getGameMode() == GameMode.CREATIVE) return true;
        if (Player.isOp(serverPlayer, world)) return true;

        String worldId = world.getRegistryKey().getValue().toString();
        if (zoneManager.isActionBlocked(worldId, pos, ProtectedZone.Flag.BLOCK_BREAK)) {
            Player.warn(serverPlayer, "Zone protégée : vous ne pouvez pas casser de blocs ici.");
            Player.resync(serverPlayer);
            return false;
        }
        return true;
    }
}
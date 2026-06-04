package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.Player;
import fr.sleezzi.zoneprotector.ZoneProtector;
import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class UseItemListener implements UseItemCallback {
    private final ZoneManager zoneManager;

    public static boolean isPlacable(ItemStack itemStack) {
        Item item = itemStack.getItem();
        String name = Registries.ITEM.getId(item).toString();
        ZoneProtector.LOGGER.warn(name);
        return (
                item instanceof FluidModificationItem
        );
    }

    public UseItemListener(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand) {
        if (world.isClient()) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;
        if (serverPlayer.getGameMode() == GameMode.CREATIVE) return ActionResult.PASS;
        if (Player.isOp(serverPlayer, world)) return ActionResult.PASS;

        ItemStack held = player.getMainHandStack();

        if (!isPlacable(held)) return ActionResult.PASS;

        HitResult hit = player.raycast(5.0, 0, false);

        if (!(hit instanceof BlockHitResult blockHit)) return ActionResult.PASS;

        BlockPos targetPos = blockHit.getBlockPos().offset(blockHit.getSide());
        String worldId = world.getRegistryKey().getValue().toString();

        if (zoneManager.isActionBlocked(worldId, targetPos, ProtectedZone.Flag.BLOCK_PLACE)) {
            Player.warn(serverPlayer, "Zone protégée : vous ne pouvez pas poser de blocs ici.");
            Player.resync(serverPlayer);
            return ActionResult.FAIL;
        }

        return ActionResult.PASS;
    }
}
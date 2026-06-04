package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.Player;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class EntityDamageListener implements AttackEntityCallback {

    private final ZoneManager zoneManager;

    public EntityDamageListener(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hitResult) {
        if (world.isClient()) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;

        if (serverPlayer.getGameMode() == GameMode.CREATIVE) return ActionResult.PASS;
        if (Player.isOp(serverPlayer, world)) return ActionResult.PASS;

        String worldId = world.getRegistryKey().getValue().toString();


        // Vérifie MOB_DAMAGE pour les mobs
        if (entity instanceof MobEntity) {
            if (zoneManager.isActionBlocked(worldId, entity.getBlockPos(), ProtectedZone.Flag.MOB_DAMAGE)) {
                Player.warn(serverPlayer, "Zone protégée : vous ne pouvez pas attaquer les mobs ici.");
                return ActionResult.FAIL;
            }
        }

        // Vérifie PVP pour les joueurs
        if (entity instanceof PlayerEntity) {
            if (zoneManager.isActionBlocked(worldId, entity.getBlockPos(), ProtectedZone.Flag.PVP)) {
                Player.warn(serverPlayer, "Zone protégée : le PvP est désactivé ici.");

                return ActionResult.FAIL;
            }
        }

        return ActionResult.PASS;
    }
}
package fr.sleezzi.zoneprotector.listeners;

import fr.sleezzi.zoneprotector.ZoneProtector;
import fr.sleezzi.zoneprotector.data.ProtectedZone;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.Player;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FlintAndSteelItem;
import net.minecraft.item.FluidModificationItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.BoatItem;
import net.minecraft.item.BrushItem;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.EnderEyeItem;
import net.minecraft.item.ItemFrameItem;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.ShearsItem;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public class BlockPlaceListener implements UseBlockCallback {

    public static boolean isPlacable(ItemStack itemStack) {
        Item item = itemStack.getItem();
        String name = Registries.ITEM.getId(item).toString();
        ZoneProtector.LOGGER.warn(name);
        return (
                item instanceof BlockItem ||
                item instanceof FlintAndSteelItem ||
                item instanceof EggItem ||
                item instanceof SpawnEggItem ||
                item instanceof BoatItem ||
                item instanceof BrushItem ||
                item instanceof EndCrystalItem ||
                item instanceof EnderEyeItem ||
                item instanceof ItemFrameItem ||
                item instanceof BoneMealItem ||
                item instanceof ShearsItem ||
                itemStack.isIn(ItemTags.SHOVELS) ||
                itemStack.isIn(ItemTags.AXES) ||
                itemStack.isIn(ItemTags.HOES) ||
                itemStack.isIn(ItemTags.CREEPER_IGNITERS)
        );
    }

    private final ZoneManager zoneManager;

    public BlockPlaceListener(ZoneManager zoneManager) {
        this.zoneManager = zoneManager;
    }

    @Override
    public ActionResult interact(PlayerEntity player, World world, Hand hand, BlockHitResult hitResult) {
        if (world.isClient()) return ActionResult.PASS;
        if (!(player instanceof ServerPlayerEntity serverPlayer)) return ActionResult.PASS;

        if (serverPlayer.getGameMode() == GameMode.CREATIVE) return ActionResult.PASS;
        if (Player.isOp(serverPlayer, world)) return ActionResult.PASS;

        BlockPos pos = hitResult.getBlockPos();
        String worldId = world.getRegistryKey().getValue().toString();

        if (!isPlacable(serverPlayer.getStackInArm(Arm.LEFT)) && !isPlacable(serverPlayer.getStackInArm(Arm.RIGHT))) return ActionResult.PASS; // Si le joueur n'a pas de block dans la main gauche et droit

        BlockState clickedBlock = world.getBlockState(pos);

        if (InteractListener.isInteractible(clickedBlock) && !player.isSneaky()) return ActionResult.PASS; // Si le joueur a intéragie avec un block

        if (zoneManager.isActionBlocked(worldId, pos.offset(hitResult.getSide()), ProtectedZone.Flag.BLOCK_PLACE)) {
            Player.warn(serverPlayer, "Zone protégée : Vous ne pouvez pas poser de bloc ici");
            Player.resync(serverPlayer);
            return ActionResult.FAIL;
        }
        return ActionResult.PASS;
    }
}
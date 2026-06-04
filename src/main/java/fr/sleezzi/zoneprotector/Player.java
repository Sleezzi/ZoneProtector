package fr.sleezzi.zoneprotector;

import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Collection;
import java.util.Iterator;

public class Player {
    public static void send(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal(message), false);
    }
    public static void playSound(ServerPlayerEntity player, SoundEvent sound, SoundCategory category, float volume, float pitch) {
        player.networkHandler.sendPacket(new PlaySoundS2CPacket(
                Registries.SOUND_EVENT.getEntry(sound),
                category,
                player.getX(),
                player.getY(),
                player.getZ(),
                volume,
                pitch,
                player.getEntityWorld().getRandom().nextLong()
        ));
    }

    public static void announce(ServerPlayerEntity player, String message) {
        send(player, message);
        playSound(player, SoundEvents.ENTITY_ARROW_HIT, SoundCategory.MASTER, 1f, 1f);
    }
    public static void warn(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal("§c" + message), false);
        playSound(player, SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.MASTER, 1f, 1f);
    }
    public static void success(ServerPlayerEntity player, String message) {
        player.sendMessage(Text.literal("§a" + message), false);
        playSound(player, SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.MASTER, 1f, 1f);
    }
    public static void resync(ServerPlayerEntity player) {
        player.getInventory().markDirty();
        player.playerScreenHandler.syncState();
    }
    public static boolean isOp(@NotNull ServerPlayerEntity player, World world) {
        if (world.isClient()) return false;
        ServerWorld serverWorld = (ServerWorld) world;
        MinecraftServer server = serverWorld.getServer();
        if (server == null) return false;

        return server.getPlayerManager().isOperator(player.getPlayerConfigEntry());
    }
}

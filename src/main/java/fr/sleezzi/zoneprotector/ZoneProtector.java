package fr.sleezzi.zoneprotector;

import fr.sleezzi.zoneprotector.commands.ZoneCommand;
import fr.sleezzi.zoneprotector.data.ZoneManager;
import fr.sleezzi.zoneprotector.listeners.*;
import fr.sleezzi.zoneprotector.selection.SelectionTool;
import fr.sleezzi.zoneprotector.storage.ZoneStorage;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZoneProtector implements ModInitializer {
	public static final String MOD_ID = "zoneprotector";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static ZoneManager zoneManager;
	private static ZoneStorage zoneStorage;

	@Override
	public void onInitialize() {
		LOGGER.info("ZoneProtector initialisation.");

		zoneStorage = new ZoneStorage();
		zoneManager = new ZoneManager(zoneStorage);
		zoneManager.loadAll();

		SelectionTool.initialize();

		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			ZoneCommand.register(dispatcher, zoneManager);
		});

		PlayerBlockBreakEvents.BEFORE.register(new BlockBreakListener(zoneManager));
		UseBlockCallback.EVENT.register(new BlockPlaceListener(zoneManager));
		UseBlockCallback.EVENT.register(new InteractListener(zoneManager));
		UseItemCallback.EVENT.register(new UseItemListener(zoneManager));
		AttackBlockCallback.EVENT.register(new SelectionToolListeners(zoneManager).onLeftClick());
		UseBlockCallback.EVENT.register(new SelectionToolListeners(zoneManager).onRightClick());
		AttackEntityCallback.EVENT.register(new EntityDamageListener(zoneManager));

		LOGGER.info("ZoneProtector initialized.");
	}

	public static ZoneManager getZoneManager() { return zoneManager; }
	public static ZoneStorage getZoneStorage() { return zoneStorage; }
}
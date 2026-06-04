package fr.sleezzi.zoneprotector.storage;

import com.google.gson.*;
import fr.sleezzi.zoneprotector.ZoneProtector;
import fr.sleezzi.zoneprotector.data.ProtectedZone;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.math.BlockPos;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class ZoneStorage {

    private final Path storageDir;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ZoneStorage() {
        this.storageDir = FabricLoader.getInstance()
                .getGameDir()
                .resolve("data")
                .resolve(ZoneProtector.MOD_ID);
        try {
            Files.createDirectories(storageDir);
        } catch (IOException e) {
            ZoneProtector.LOGGER.error("Impossible de créer le dossier de stockage", e);
        }
    }

    public void save(ProtectedZone zone) {
        Path file = storageDir.resolve(zone.getName().toLowerCase() + ".json");
        try (Writer writer = Files.newBufferedWriter(file)) {
            gson.toJson(serialize(zone), writer);
        } catch (IOException e) {
            ZoneProtector.LOGGER.error("Erreur lors de la sauvegarde de la zone " + zone.getName(), e);
        }
    }

    public List<ProtectedZone> loadAll() {
        List<ProtectedZone> result = new ArrayList<>();
        File[] files = storageDir.toFile().listFiles((d, n) -> n.endsWith(".json"));
        if (files == null) return result;
        for (File f : files) {
            try (Reader reader = new FileReader(f)) {
                JsonObject obj = gson.fromJson(reader, JsonObject.class);
                result.add(deserialize(obj));
            } catch (Exception e) {
                ZoneProtector.LOGGER.error("Erreur lors du chargement de " + f.getName(), e);
            }
        }
        return result;
    }

    public void delete(String name) {
        Path file = storageDir.resolve(name.toLowerCase() + ".json");
        try {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            ZoneProtector.LOGGER.error("Erreur lors de la suppression de la zone " + name, e);
        }
    }

    // --- Sérialisation ---

    private JsonObject serialize(ProtectedZone zone) {
        JsonObject obj = new JsonObject();
        obj.addProperty("name", zone.getName());
        obj.addProperty("world", zone.getWorldId());
        obj.addProperty("createdBy", zone.getCreatedBy().toString());
        obj.add("min", serializePos(zone.getMin()));
        obj.add("max", serializePos(zone.getMax()));
        JsonObject flags = new JsonObject();
        zone.getFlags().forEach((flag, val) -> flags.addProperty(flag.name(), val));
        obj.add("flags", flags);
        return obj;
    }

    private ProtectedZone deserialize(JsonObject obj) {
        String name     = obj.get("name").getAsString();
        String world    = obj.get("world").getAsString();
        UUID createdBy  = UUID.fromString(obj.get("createdBy").getAsString());
        BlockPos min    = deserializePos(obj.getAsJsonObject("min"));
        BlockPos max    = deserializePos(obj.getAsJsonObject("max"));
        Map<ProtectedZone.Flag, Boolean> flags = new EnumMap<>(ProtectedZone.Flag.class);
        obj.getAsJsonObject("flags").entrySet().forEach(e -> {
            try {
                flags.put(ProtectedZone.Flag.valueOf(e.getKey()), e.getValue().getAsBoolean());
            } catch (IllegalArgumentException ignored) {}
        });
        return new ProtectedZone(name, world, min, max, flags, createdBy);
    }

    private JsonObject serializePos(BlockPos pos) {
        JsonObject o = new JsonObject();
        o.addProperty("x", pos.getX());
        o.addProperty("y", pos.getY());
        o.addProperty("z", pos.getZ());
        return o;
    }

    private BlockPos deserializePos(JsonObject o) {
        return new BlockPos(
                o.get("x").getAsInt(),
                o.get("y").getAsInt(),
                o.get("z").getAsInt()
        );
    }
}
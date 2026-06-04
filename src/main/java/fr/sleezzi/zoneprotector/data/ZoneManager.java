package fr.sleezzi.zoneprotector.data;

import fr.sleezzi.zoneprotector.storage.ZoneStorage;
import net.minecraft.util.math.BlockPos;

import java.util.*;
        import java.util.stream.Collectors;

public class ZoneManager {

    private final Map<String, ProtectedZone> zones = new LinkedHashMap<>();
    private final ZoneStorage storage;

    public ZoneManager(ZoneStorage storage) {
        this.storage = storage;
    }

    public void loadAll() {
        zones.clear();
        storage.loadAll().forEach(z -> zones.put(z.getName().toLowerCase(), z));
    }

    public boolean addZone(ProtectedZone zone) {
        String key = zone.getName().toLowerCase();
        if (zones.containsKey(key)) return false;
        zones.put(key, zone);
        storage.save(zone);
        return true;
    }

    public boolean removeZone(String name) {
        String key = name.toLowerCase();
        if (!zones.containsKey(key)) return false;
        zones.remove(key);
        storage.delete(key);
        return true;
    }

    public Optional<ProtectedZone> getZone(String name) {
        return Optional.ofNullable(zones.get(name.toLowerCase()));
    }

    public List<ProtectedZone> getAllZones() {
        return new ArrayList<>(zones.values());
    }

    /** Retourne toutes les zones qui contiennent cette position dans ce monde */
    public List<ProtectedZone> getZonesAt(String worldId, BlockPos pos) {
        return zones.values().stream()
                .filter(z -> z.contains(worldId, pos))
                .collect(Collectors.toList());
    }

    /** Vérifie si une action est bloquée par au moins une zone */
    public boolean isActionBlocked(String worldId, BlockPos pos, ProtectedZone.Flag flag) {
        return getZonesAt(worldId, pos).stream()
                .anyMatch(z -> z.isFlagEnabled(flag));
    }

    public void saveZone(ProtectedZone zone) {
        storage.save(zone);
    }
}
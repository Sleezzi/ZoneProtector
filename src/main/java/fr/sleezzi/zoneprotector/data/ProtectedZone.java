package fr.sleezzi.zoneprotector.data;

import net.minecraft.util.math.BlockPos;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProtectedZone {

    public enum Flag {
        BLOCK_BREAK,    // Empêche de casser des blocs
        INTERACT,       // Empêche d'interagir avec des blocs
        BLOCK_PLACE,    // Empêche de poser des blocs
        MOB_DAMAGE,     // Empêche de taper les mobs
        PVP             // Empêche le PvP entre joueurs
    }

    private final String name;
    private final String worldId;
    private final BlockPos min;
    private final BlockPos max;
    private final Map<Flag, Boolean> flags;
    private final UUID createdBy;

    public ProtectedZone(String name, String worldId, BlockPos pos1, BlockPos pos2, UUID createdBy) {
        this.name = name;
        this.worldId = worldId;
        this.min = new BlockPos(
                Math.min(pos1.getX(), pos2.getX()),
                Math.min(pos1.getY(), pos2.getY()),
                Math.min(pos1.getZ(), pos2.getZ())
        );
        this.max = new BlockPos(
                Math.max(pos1.getX(), pos2.getX()),
                Math.max(pos1.getY(), pos2.getY()),
                Math.max(pos1.getZ(), pos2.getZ())
        );
        this.createdBy = createdBy;
        // Flags activés par défaut
        this.flags = new HashMap<>();
        for (Flag flag : Flag.values()) {
            flags.put(flag, true);
        }
    }

    // Constructeur de désérialisation
    public ProtectedZone(String name, String worldId, BlockPos min, BlockPos max,
                         Map<Flag, Boolean> flags, UUID createdBy) {
        this.name = name;
        this.worldId = worldId;
        this.min = min;
        this.max = max;
        this.flags = flags;
        this.createdBy = createdBy;
    }

    public boolean contains(String worldId, BlockPos pos) {
        if (!this.worldId.equals(worldId)) return false;
        return pos.getX() >= min.getX() && pos.getX() <= max.getX()
                && pos.getY() >= min.getY() && pos.getY() <= max.getY()
                && pos.getZ() >= min.getZ() && pos.getZ() <= max.getZ();
    }

    public boolean isFlagEnabled(Flag flag) {
        return flags.getOrDefault(flag, true);
    }

    public void setFlag(Flag flag, boolean value) {
        flags.put(flag, value);
    }

    // --- Getters ---
    public String getName()         { return name; }
    public String getWorldId()      { return worldId; }
    public BlockPos getMin()        { return min; }
    public BlockPos getMax()        { return max; }
    public Map<Flag, Boolean> getFlags() { return flags; }
    public UUID getCreatedBy()      { return createdBy; }

    public int getVolume() {
        return (max.getX() - min.getX() + 1)
                * (max.getY() - min.getY() + 1)
                * (max.getZ() - min.getZ() + 1);
    }
}
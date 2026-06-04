package fr.sleezzi.zoneprotector.selection;

import net.minecraft.util.math.BlockPos;

import java.util.UUID;

public class PlayerSelection {

    private final UUID playerId;
    private BlockPos pos1;
    private BlockPos pos2;
    private String worldId;

    public PlayerSelection(UUID playerId) {
        this.playerId = playerId;
    }

    public void setPos1(String worldId, BlockPos pos) {
        this.worldId = worldId;
        this.pos1 = pos;
    }

    public void setPos2(String worldId, BlockPos pos) {
        this.worldId = worldId;
        this.pos2 = pos;
    }

    public boolean isComplete() {
        return pos1 != null && pos2 != null && worldId != null;
    }

    public BlockPos getPos1()   { return pos1; }
    public BlockPos getPos2()   { return pos2; }
    public String getWorldId()  { return worldId; }
    public UUID getPlayerId()   { return playerId; }

    public void reset() {
        pos1 = null;
        pos2 = null;
    }
}
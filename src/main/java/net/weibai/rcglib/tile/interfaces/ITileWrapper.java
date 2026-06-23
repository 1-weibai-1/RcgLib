package net.weibai.rcglib.tile.interfaces;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;
import net.weibai.rcglib.api.Chunk3D;

public interface ITileWrapper {

    BlockPos getBlockPos();

    Level getLevel();

    default GlobalPos getTileGlobalPos() {
        return GlobalPos.of(getLevel().dimension(), getBlockPos());
    }

    default Chunk3D getTileChunk() {
        return new Chunk3D(getTileGlobalPos());
    }
}
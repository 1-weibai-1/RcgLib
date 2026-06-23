package net.weibai.rcglib.api;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Chunk3D - 是 ChunkPos 的扩展，它还考虑了区块所在的维度。
 */
public class Chunk3D extends ChunkPos {

    public final ResourceKey<Level> dimension;

    /**
     * 从定义的区块 x、区块 z 和维度值创建一个 Chunk3D。
     *
     * @param dimension 维度 ID
     * @param x         区块 X 坐标
     * @param z         区块 Z 坐标
     */
    public Chunk3D(ResourceKey<Level> dimension, int x, int z) {
        super(x, z);
        this.dimension = dimension;
    }

    /**
     * 根据定义的区块位置和维度值创建一个 Chunk3D。
     *
     * @param dimension 维度 ID
     * @param chunkPos  块位置的长表示
     *
     * @since 10.3.2
     */
    public Chunk3D(ResourceKey<Level> dimension, long chunkPos) {
        this(dimension, getX(chunkPos), getZ(chunkPos));
    }

    /**
     * 根据定义的区块位置和维度值创建一个 Chunk3D。
     *
     * @param dimension 维度 ID
     * @param chunkPos  块位置
     */
    public Chunk3D(ResourceKey<Level> dimension, ChunkPos chunkPos) {
        this(dimension, chunkPos.x, chunkPos.z);
    }

    /**
     * 根据给定全局位置的位置信息创建一个 Chunk3D。
     *
     * @param pos 位置
     */
    public Chunk3D(GlobalPos pos) {
        this(pos.dimension(), SectionPos.blockToSectionCoord(pos.pos().getX()), SectionPos.blockToSectionCoord(pos.pos().getZ()));
    }

    /**
     * 计算给定半径内围绕此区块的区块集合。
     *
     * @param chunkRadius 以块为单位的半径。
     *
     * @return 在以该区块为中心的给定半径内的一组区块。
     */
    public Set<Chunk3D> expand(int chunkRadius) {
        if (chunkRadius < 0) {
            throw new IllegalArgumentException("Chunk radius cannot be negative.");
        } else if (chunkRadius == 1) {
            return Collections.singleton(this);
        }
        Set<Chunk3D> ret = new HashSet<>();
        for (int i = x - chunkRadius; i <= x + chunkRadius; i++) {
            for (int j = z - chunkRadius; j <= z + chunkRadius; j++) {
                ret.add(new Chunk3D(dimension, i, j));
            }
        }
        return ret;
    }

    @NotNull
    @Override
    public String toString() {
        return "[Chunk3D: " + x + ", " + z + ", dim=" + dimension.location() + "]";
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Chunk3D other && other.x == x && other.z == z && other.dimension == dimension;
    }

    @Override
    public int hashCode() {
        int code = 1;
        code = 31 * code + x;
        code = 31 * code + z;
        code = 31 * code + dimension.hashCode();
        return code;
    }
}

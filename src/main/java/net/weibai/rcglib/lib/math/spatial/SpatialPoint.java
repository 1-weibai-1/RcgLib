package net.weibai.rcglib.lib.math.spatial;

import com.google.common.base.MoreObjects;
import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.Rotation;
import net.weibai.rcglib.api.annotations.NothingNullByDefault;

import javax.annotation.concurrent.Immutable;
import java.util.Objects;
import java.util.stream.IntStream;

/**
 * 空间点，描述一个空间中的点，用来存储块相对于空间中某个点的位置。
 * @author 1-weibai-1
 * @date 2025/11/12
 */

@NothingNullByDefault
@Immutable
public class SpatialPoint extends BlockPos{
    public static final Codec<SpatialPoint> CODEC;
    public static final SpatialPoint ZERO;
    public SpatialPoint(int x, int y, int z){
        super(x, y, z);

    }
    public SpatialPoint (Vec3i vec3i){
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }
    public SpatialPoint (BlockPos spatialBlockPos){
        this(spatialBlockPos.getX(), spatialBlockPos.getY(), spatialBlockPos.getZ());
    }

    @Override
    protected SpatialPoint setX(int x) {
        this.x = x;
        return this;
    }
    @Override
    protected SpatialPoint setY(int y) {
        this.y = y;
        return this;
    }
    @Override
    protected SpatialPoint setZ(int z) {
        this.z = z;
        return this;
    }
    public SpatialPoint copy(SpatialPoint point){
        return new SpatialPoint(point.getX(), point.getY(), point.getZ());
    }
    public SpatialPoint copy(Vec3i vec3i){
        return new SpatialPoint(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }
    public SpatialPoint copy(BlockPos pos){
        return new SpatialPoint(pos.getX(), pos.getY(), pos.getZ());
    }
    public SpatialPoint relative(Direction direction) {
        return new SpatialPoint(this.getX() + direction.getStepX(), this.getY() + direction.getStepY(), this.getZ() + direction.getStepZ());
    }
    public SpatialPoint immutable() {
        return this;
    }
    public SpatialPoint rotate(Rotation rotation) {
        switch (rotation) {
            case NONE:
            default:
                return this;
            case CLOCKWISE_90:
                return new SpatialPoint(-this.getZ(), this.getY(), this.getX());
            case CLOCKWISE_180:
                return new SpatialPoint(-this.getX(), this.getY(), -this.getZ());
            case COUNTERCLOCKWISE_90:
                return new SpatialPoint(this.getZ(), this.getY(), -this.getX());
        }
    }

    @Override
    public String toString() {
        return MoreObjects.toStringHelper(this).add("x", this.getX()).add("y", this.getY()).add("z", this.getZ()).toString();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SpatialPoint that)) return false;
        return getX() == that.getX() && getY() == that.getY() && getZ() == that.getZ();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getX(), getY(), getZ());
    }

    static {
        CODEC = Codec.INT_STREAM.comapFlatMap((intStream) -> Util.fixedSize(intStream, 3).map((ints) -> new SpatialPoint(ints[0], ints[1], ints[2])), (s) -> IntStream.of(new int[]{s.getX(), s.getY(), s.getZ()}));
        ZERO = new SpatialPoint(0, 0, 0);
    }
}

package net.weibai.rcglib.api;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.weibai.rcglib.api.annotations.NothingNullByDefault;
import net.weibai.rcglib.api.text.APILang;
import net.weibai.rcglib.api.text.IHasTranslationKey.IHasEnumNameTranslationKey;
import net.weibai.rcglib.api.text.ILangEntry;

import java.util.Locale;
import java.util.function.IntFunction;

@NothingNullByDefault
public enum RelativeSide implements IHasEnumNameTranslationKey, StringRepresentable {
    FRONT(APILang.FRONT),
    LEFT(APILang.LEFT),
    RIGHT(APILang.RIGHT),
    BACK(APILang.BACK),
    TOP(APILang.TOP),
    BOTTOM(APILang.BOTTOM);

    /**
     * 根据名称对边进行序列化的编解码器。
     *
     * @since 10.6.0
     */
    public static final Codec<RelativeSide> CODEC = StringRepresentable.fromEnum(RelativeSide::values);
    /**
     * 通过索引获取边，对于超出范围的索引会进行环绕处理。
     *
     * @since 10.6.0
     */
    public static final IntFunction<RelativeSide> BY_ID = ByIdMap.continuous(RelativeSide::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
    /**
     * 用于按索引同步双方的流编解码器。
     *
     * @since 10.6.0
     */
    public static final StreamCodec<ByteBuf, RelativeSide> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, RelativeSide::ordinal);

    private final String serializedName;
    private final ILangEntry langEntry;

    RelativeSide(ILangEntry langEntry) {
        this.serializedName = name().toLowerCase(Locale.ROOT);
        this.langEntry = langEntry;
    }

    @Override
    public String getTranslationKey() {
        return langEntry.getTranslationKey();
    }

    /**
     * 根据方块所朝的方向获取 {@link Direction}。
     *
     * @param facing 方块朝向的方向。
     *
     * @return 根据其所面向的方向，该方向表示此相对侧实际上代表的是方块的哪一侧。
     */
    public Direction getDirection(Direction facing) {
        return switch (this) {
            case FRONT -> facing;
            case BACK -> facing.getOpposite();
            case LEFT -> facing == Direction.DOWN || facing == Direction.UP ? Direction.EAST : facing.getClockWise();
            case RIGHT -> facing == Direction.DOWN || facing == Direction.UP ? Direction.WEST : facing.getCounterClockWise();
            case TOP -> switch (facing) {
                case DOWN -> Direction.NORTH;
                case UP -> Direction.SOUTH;
                default -> Direction.UP;
            };
            case BOTTOM -> switch (facing) {
                case DOWN -> Direction.SOUTH;
                case UP -> Direction.NORTH;
                default -> Direction.DOWN;
            };
        };
    }

    /**
     * 根据一个面的方向和方块的朝向获取 {@link RelativeSide}。
     *
     * @param facing 方块朝向的方向。
     * @param side   我们想要知道这个方块的哪一侧是 {@link RelativeSide}。
     *
     * @return 基于某一侧的 {@link RelativeSide}，以及方块的朝向。
     *
     * @apiNote 当朝上或朝下时，哪个面是哪个面的计算，就像它朝北并绕X轴旋转一样进行。
     */
    public static RelativeSide fromDirections(Direction facing, Direction side) {
        if (side == facing) {
            return FRONT;
        } else if (side == facing.getOpposite()) {
            return BACK;
        } else if (facing == Direction.DOWN || facing == Direction.UP) {
            return switch (side) {
                case NORTH -> facing == Direction.DOWN ? TOP : BOTTOM;
                case SOUTH -> facing == Direction.DOWN ? BOTTOM : TOP;
                case WEST -> RIGHT;
                case EAST -> LEFT;
                default -> throw new IllegalStateException("Case should have been caught earlier.");
            };
        } else if (side == Direction.DOWN) {
            return BOTTOM;
        } else if (side == Direction.UP) {
            return TOP;
        } else if (side == facing.getCounterClockWise()) {
            return RIGHT;
        } else if (side == facing.getClockWise()) {
            return LEFT;
        }
        //回退到前面，永远不应该到这里
        return FRONT;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }
}

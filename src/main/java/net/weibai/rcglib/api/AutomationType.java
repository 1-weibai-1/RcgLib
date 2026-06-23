package net.weibai.rcglib.api;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

public enum AutomationType {
    /**
     * 外部交互（第三方与机器的互动）
     */
    EXTERNAL,
    /**
     * 内部交互（机器与其自身内容的互动）
     */
    INTERNAL,
    /**
     * 手动交互（玩家手动操作，例如在图形用户界面中）
     */
    MANUAL;

    /**
     * 辅助方法将 null 侧转换为内部自动化类型，将其他任何内容转换为外部自动化类型。
     *
     * @since 10.5.13
     */
    public static AutomationType handler(@Nullable Direction side) {
        return side == null ? INTERNAL : EXTERNAL;
    }
}
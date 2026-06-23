package net.weibai.rcglib.api;

import net.minecraft.util.FastColor;

/**
 * Mekanism's API 支持颜色映射的颜色接口。
 *
 * @since 10.4.0
 */
public interface SupportsColorMap {

    /**
     * 通过除以255获取该颜色RGB值的0-1范围（用于OpenGL着色）。
     *
     * @param index - R:0, G:1, B:2
     *
     * @return 颜色值
     */
    default float getColor(int index) {
        return getRgbCode()[index] / 255F;
    }

    /**
     * 获取该对象在给定 alpha 值下的打包颜色表示。
     *
     * @param alpha 在将颜色打包到0到255之间时使用的Alpha值
     *
     * @return 打包颜色
     *
     * @since 10.6.0
     */
    default int getPackedColor(int alpha) {
        return FastColor.ARGB32.color(alpha, getPackedColor());
    }

    /**
     * 获取此对象的完全不透明打包颜色表示。
     *
     * @return 打包颜色
     *
     * @since 10.6.0
     */
    int getPackedColor();

    /**
     * 获取红色、绿色和蓝色的颜色值，作为整数（范围：0 - 255）。
     *
     * @return 颜色值。
     *
     * @apiNote 修改返回的数组会导致该颜色对象所表示的颜色发生变化，因此不应这样做。
     */
    int[] getRgbCode();

    /**
     * 获取红色、绿色和蓝色的颜色值，作为浮点数（范围：0 - 1）。
     *
     * @return 颜色值。
     */
    default float[] getRgbCodeFloat() {
        return new float[]{getColor(0), getColor(1), getColor(2)};
    }

    /**
     * 从颜色图集中设置此颜色的内部颜色表示。
     *
     * @param color 颜色数据。
     *
     * @apiNote 此方法主要用于<strong>INTERNAL</strong>使用。
     */
    void setColorFromAtlas(int[] color);
}
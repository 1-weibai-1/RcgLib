package net.weibai.rcglib.api.text;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;

/**
 * 用于在我们的语言枚举中创建格式化翻译的辅助接口
 */
@MethodsReturnNonnullByDefault
public interface ILangEntry extends IHasTranslationKey {

    /**
     * 翻译这个 {@link ILangEntry} 使用“智能”替换方案以允许自动替换，并进行着色。
     */
    default MutableComponent translate(Object... args) {
        return TextComponentUtil.smartTranslate(getTranslationKey(), args);
    }

    /**
     * 翻译这个 {@link ILangEntry} 使用“智能”替换方案以允许自动替换，并进行着色。
     */
    default MutableComponent translate() {
        return TextComponentUtil.translate(getTranslationKey());
    }

    /**
     * 翻译这个 {@link ILangEntry} 并应用 {@link net.minecraft.network.chat.TextColor} 给定的 {@link EnumColor} 到 {@link Component}.
     */
    default MutableComponent translateColored(EnumColor color, Object... args) {
        return translateColored(color.getColor(), args);
    }

    /**
     * 翻译这个 {@link ILangEntry} 并应用 {@link net.minecraft.network.chat.TextColor} 给定的 {@link EnumColor} 到 {@link Component}.
     */
    default MutableComponent translateColored(EnumColor color) {
        return translateColored(color.getColor());
    }

    /**
     * 翻译这个 {@link ILangEntry} 并应用 {@link net.minecraft.network.chat.TextColor} 到 {@link Component}.
     *
     * @since 10.4.0
     */
    default MutableComponent translateColored(TextColor color, Object... args) {
        return TextComponentUtil.build(color, translate(args));
    }

    /**
     * 翻译这个 {@link ILangEntry} 并应用 {@link net.minecraft.network.chat.TextColor} 到 {@link Component}.
     *
     * @since 10.4.0
     */
    default MutableComponent translateColored(TextColor color) {
        return TextComponentUtil.build(color, translate());
    }
}
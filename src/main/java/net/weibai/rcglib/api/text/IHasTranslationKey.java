package net.weibai.rcglib.api.text;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.common.TranslatableEnum;
import org.jetbrains.annotations.NotNull;

@MethodsReturnNonnullByDefault
public interface IHasTranslationKey {

    /**
     * 获取该对象的翻译键。
     */
    String getTranslationKey();

    /**
     * 辅助接口，同时实现了 Neo 的 TranslatableEnum 接口
     * @since 10.7.3
     */
    interface IHasEnumNameTranslationKey extends IHasTranslationKey, TranslatableEnum {

        @NotNull
        @Override
        default Component getTranslatedName() {
            return TextComponentUtil.translate(getTranslationKey());
        }
    }
}
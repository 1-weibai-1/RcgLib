package net.weibai.rcglib.api.text;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.weibai.rcglib.api.inventory.IHashedItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TextComponentUtil {

    private static final Component TEXT_NULL = getString("null");

    private TextComponentUtil() {
    }

    /**
     * 帮助将整数颜色样式应用于给定的文本组件。
     *
     * @param component 颜色组件。
     * @param color     应用的 RGB 颜色。
     *
     * @return 彩色组件。
     */
    public static MutableComponent color(MutableComponent component, int color) {
        return component.setStyle(component.getStyle()
                .withColor(TextColor.fromRgb(color)));
    }

    /**
     * 使用“智能”组合系统将组件列表构建成可格式化的文本组件，以允许自动替换，并支持颜色设置
     * 放。
     *
     * @param components 论证组成部分。
     *
     * @return 可格式化文本组件。
     */
    public static MutableComponent build(Object... components) {
        //TODO: 确认仅将它们附加到第一个文本组件是否正常工作。
        // 我怀疑我们需要向下链式操作并以这种方式附加它，以保证格式一致
        // 从一次调用到下一次调用而不重置回
        MutableComponent result = null;
        Style cachedStyle = Style.EMPTY;
        for (Object component : components) {
            if (component == null) {
                //如果组件不存在，就跳过它
                continue;
            } else if (component instanceof Holder<?> holder && holder.isBound()) {
                //如果持有者有值，请尝试获取其值，并根据存储的值获取翻译
                component = holder.value();
            }
            MutableComponent current = null;
            switch (component) {
                case IHasTextComponent hasTextComponent -> current = hasTextComponent.getTextComponent().copy();
                case IHasTranslationKey hasTranslationKey -> current = translate(hasTranslationKey.getTranslationKey());
                case EnumColor color -> cachedStyle = cachedStyle.withColor(color.getColor());
                case TextColor color -> cachedStyle = cachedStyle.withColor(color);
                //只需附加文本组件（如果有传入的话）
                case Component c -> current = c.copy();
                case ChatFormatting formatting -> cachedStyle = cachedStyle.applyFormat(formatting);
                case ClickEvent event -> cachedStyle = cachedStyle.withClickEvent(event);
                case HoverEvent event -> cachedStyle = cachedStyle.withHoverEvent(event);
                case Block block -> current = block.getName().copy();
                case Item item -> current = item.getDescription().copy();
                case ItemStack stack -> current = stack.getHoverName().copy();
                case IHashedItem item -> current = item.getInternalStack().getHoverName().copy();
                case FluidStack stack -> current = stack.getHoverName().copy();
                case Fluid fluid -> current = fluid.getFluidType().getDescription().copy();
                case EntityType<?> entityType -> current = entityType.getDescription().copy();
                case Level level -> current = level.getDescription().copy();
                case Direction direction -> current = getTranslatedDirection(direction);
                case Boolean bool -> current = getTranslatedBoolean(bool);
                //回退到通用替代方案
                //这可以处理字符串、数字以及我们不一定知道的任何类型
                default -> current = getString(component.toString());
            }
            if (current == null) {
                //如果我们没有要添加的组件，就不要添加
                continue;
            }
            if (!cachedStyle.isEmpty()) {
                //应用样式并重置
                current.setStyle(cachedStyle);
                cachedStyle = Style.EMPTY;
            }
            if (result == null) {
                result = current;
            } else {
                result.append(current);
            }
        }
        //TODO: 让这个更像 smartTranslate？包括在我们已经设置了这种格式的地方使用连续格式
        // 然后转换它
        //忽略任何尾随的格式
        return result;
    }

    private static MutableComponent getTranslatedBoolean(boolean bool) {
        return (bool ? APILang.TRUE_LOWER : APILang.FALSE_LOWER).translate();
    }

    private static MutableComponent getTranslatedDirection(Direction direction) {
        return (switch (direction) {
            case DOWN -> APILang.DOWN;
            case UP -> APILang.UP;
            case NORTH -> APILang.NORTH;
            case SOUTH -> APILang.SOUTH;
            case WEST -> APILang.WEST;
            case EAST -> APILang.EAST;
        }).translate();
    }

    /**
     * 辅助方法，用于调用字符串文本组件的构造函数，并将所有不间断空格转换为空格，以便正确显示。
     *
     * @param component 字符串
     *
     * @return 字符串文本组件。
     */
    public static MutableComponent getString(String component) {
        return Component.literal(cleanString(component));
    }

    /**
     * 用于清理字符串并将所有不间断空格转换为空格，以确保它们能正确显示的工具。
     *
     * @param component 字符串
     *
     * @return 已清理的字符串
     */
    private static String cleanString(String component) {
        return component.replace("\u00A0", " ")//不间断空格
                .replace("\u202f", " ");//窄不间断空格
    }

    /**
     * 帮助调用翻译文本组件的构造函数，以防我们将来需要进行任何额外处理。
     *
     * @param key  翻译键。
     *
     * @return 翻译文本组件。
     */
    public static MutableComponent translate(String key) {
        return Component.translatable(key);
    }

    /**
     * 帮助调用翻译文本组件的构造函数，以防我们将来需要进行任何额外处理。
     *
     * @param key  翻译键。
     * @param args 参数
     *
     * @return 翻译文本组件。
     */
    public static MutableComponent translate(String key, Object... args) {
        return Component.translatable(key, args);
    }

    /**
     * 比 {@link #translate(String, Object...)} 更智能的版本，它使用“智能”参数替换方案以允许自动替换，并支持着色功能。
     *
     * @param key        翻译键。
     * @param components 论证组成部分。
     *
     * @return 翻译文本组件。
     */
    public static MutableComponent smartTranslate(String key, Object... components) {
        if (components.length == 0) {
            //如果我们没有任何参数，就直接跳过，创建翻译键
            return translate(key);
        }
        List<Object> args = new ArrayList<>();
        Style cachedStyle = Style.EMPTY;
        for (Object component : components) {
            if (component == null) {
                //如果组件不存在，也要添加它，因为我们可能想要替换它
                // 在格式化文本中使用字面上的空值
                args.add(TEXT_NULL);
                cachedStyle = Style.EMPTY;
                continue;
            } else if (component instanceof Holder<?> holder && holder.isBound()) {
                //如果持有者有值，请尝试获取其值，并根据存储的值获取翻译
                component = holder.value();
            }
            MutableComponent current = null;
            if (component instanceof Component c) {
                //只需附加文本组件（如果有传入的话）
                current = c.copy();
            } else if (component instanceof IHasTextComponent hasTextComponent) {
                current = hasTextComponent.getTextComponent().copy();
            } else if (component instanceof IHasTranslationKey hasTranslationKey) {
                current = translate(hasTranslationKey.getTranslationKey());
            } else if (component instanceof Block block) {
                current = block.getName().copy();
            } else if (component instanceof Item item) {
                current = item.getDescription().copy();
            } else if (component instanceof ItemStack stack) {
                current = stack.getHoverName().copy();
            } else if (component instanceof IHashedItem item) {
                current = item.getInternalStack().getHoverName().copy();
            } else if (component instanceof FluidStack stack) {
                current = stack.getHoverName().copy();
            } else if (component instanceof Fluid fluid) {
                current = fluid.getFluidType().getDescription().copy();
            } else if (component instanceof EntityType<?> entityType) {
                current = entityType.getDescription().copy();
            } else if (component instanceof Level level) {
                current = level.getDescription().copy();
            } else if (component instanceof Direction direction) {
                current = getTranslatedDirection(direction);
            } else if (component instanceof Boolean bool) {
                current = getTranslatedBoolean(bool);
            }
            //格式化
            else if (component instanceof EnumColor color && cachedStyle.getColor() == null) {
                //缓存样式中尚未设置颜色，请应用颜色
                cachedStyle = cachedStyle.withColor(color.getColor());
                continue;
            } else if (component instanceof TextColor color && cachedStyle.getColor() == null) {
                //缓存样式中尚未设置颜色，请应用颜色
                cachedStyle = cachedStyle.withColor(color);
                continue;
            } else if (component instanceof ChatFormatting formatting && !hasStyleType(cachedStyle, formatting)) {
                //特定格式尚未在缓存样式中，应用它
                cachedStyle = cachedStyle.applyFormat(formatting);
                continue;
            } else if (component instanceof ClickEvent event && cachedStyle.getClickEvent() == null) {
                //缓存样式中尚未设置点击事件，请添加该事件
                cachedStyle = cachedStyle.withClickEvent(event);
                continue;
            } else if (component instanceof HoverEvent event && cachedStyle.getHoverEvent() == null) {
                //缓存样式中尚未设置悬停事件，请添加该事件
                cachedStyle = cachedStyle.withHoverEvent(event);
                continue;
            } else if (!cachedStyle.isEmpty()) {
                //只有在我们有缓存格式的情况下才要尝试这些检查，因为
                // 否则我们只是想使用原始文本
                if (component instanceof EnumColor color) {
                    //如果我们的格式中已经有颜色，则允许使用 EnumColor 的名称
                    current = color.getName();
                } else {
                    //退回到直接替换，以便我们可以正确地为其着色——这处理字符串、数字以及任何我们不一定知道的类型
                    current = getString(component.toString());
                }
            } else if (component instanceof String str) {
                //如果我们没有格式化它，并且它是一个字符串，请确保我们将其清理干净
                component = cleanString(str);
            } else if (!TranslatableContents.isAllowedPrimitiveArgument(component)) {
                //如果它不是支持的原始类型，将其转换为字符串，因为字符串是支持的类型
                //注意：我们不必将其转换为组件，因为字符串可以作为参数使用，不过如果后面需要应用样式，我们会将其转换为组件
                component = cleanString(component.toString());
            }
            if (!cachedStyle.isEmpty()) {
                //如果我们没有文本组件，那么我们只能忽略格式，直接将其作为参数添加。（注意：由于有回退机制，这种情况绝不应该发生）
                if (current == null) {
                    current = getString(component.toString());
                }
                //否则，我们先应用格式，然后再添加它
                args.add(current.setStyle(cachedStyle));
                cachedStyle = Style.EMPTY;
            } else {
                args.add(Objects.requireNonNullElse(current, component));
            }
        }
        if (!cachedStyle.isEmpty()) {
            //将尾随格式添加为颜色名称或直接添加
            //注意：我们知道数组中至少有一个元素，因此这里不需要进行安全检查
            Object lastComponent = components[components.length - 1];
            if (lastComponent == null) {
                //几率上这永远不会是真的，因为有一种风格，但还是检查一下。
                args.add(TEXT_NULL);
            } else if (lastComponent instanceof EnumColor color) {
                args.add(color.getName());
            } else if (lastComponent instanceof Component || TranslatableContents.isAllowedPrimitiveArgument(lastComponent)) {
                //这种情况很可能永远不会发生，但我们会检查它，以看看是否能避免将其转换为字符串
                args.add(lastComponent);
            } else {
                //如果它不是支持的原始类型，将其转换为字符串，因为字符串是支持的类型
                //注意：我们不必将其转换为组件，因为字符串对于参数是有效的
                args.add(cleanString(lastComponent.toString()));
            }
            //TODO: 如果我们有多种尾随格式类型，例如颜色和斜体，我们可能最终会希望更好地处理如何将它们添加到参数中。
        }
        return translate(key, args.toArray());
    }

    private static boolean hasStyleType(Style current, ChatFormatting formatting) {
        return switch (formatting) {
            case OBFUSCATED -> current.isObfuscated();
            case BOLD -> current.isBold();
            case STRIKETHROUGH -> current.isStrikethrough();
            case UNDERLINE -> current.isUnderlined();
            case ITALIC -> current.isItalic();
            case RESET -> current.isEmpty();
            default -> current.getColor() != null;
        };
    }
}

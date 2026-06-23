package net.weibai.rcglib.api.functions;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.TriPredicate;
import net.neoforged.neoforge.fluids.FluidStack;
import net.weibai.rcglib.api.AutomationType;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiPredicate;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

/**
 * 辅助类，用于减少为常量谓词创建重复对象的需求。
 */
@SuppressWarnings("unchecked")
public class ConstantPredicates {

    private ConstantPredicates() {
    }

    /**
     * 返回布尔值的供应者 {@code true}.
     *
     * @since 10.5.0
     */
    public static final BooleanSupplier ALWAYS_TRUE = () -> true;

    /**
     * 退货的供应商 {@code 0L}.
     *
     * @since 10.6.6
     */
    public static final LongSupplier ZERO_LONG = () -> 0;

    private static final Predicate<Object> alwaysTrue = t -> true;
    private static final BiPredicate<Object, Object> alwaysTrueBi = (t, u) -> true;
    private static final TriPredicate<Object, Object, Object> alwaysTrueTri = (t, u, v) -> true;

    /**
     * 表示一个用于检查物品堆是否为空的谓词。
     *
     * @since 10.5.15
     */
    public static final Predicate<ItemStack> ITEM_EMPTY = ItemStack::isEmpty;
    /**
     * 表示一个用于检查流体堆是否为空的谓词。
     *
     * @since 10.5.15
     */
    public static final Predicate<FluidStack> FLUID_EMPTY = FluidStack::isEmpty;
//    /**
//     * 表示一个用于检查化学堆是否为空的谓词。
//     *
//     * @since 10.7.0
//     */
//    public static final Predicate<ChemicalStack> CHEMICAL_EMPTY = ChemicalStack::isEmpty;

    private static final Predicate<Object> alwaysFalse = t -> false;
    private static final BiPredicate<Object, Object> alwaysFalseBi = (t, u) -> false;
    private static final TriPredicate<Object, Object, Object> alwaysFalseTri = (t, u, v) -> false;

    private static final BiPredicate<Object, @NotNull AutomationType> internalOnly = (t, automationType) -> automationType == AutomationType.INTERNAL;
    private static final BiPredicate<Object, @NotNull AutomationType> notExternal = (t, automationType) -> automationType != AutomationType.EXTERNAL;
    private static final BiPredicate<Object, @NotNull AutomationType> manualOnly = (t, automationType) -> automationType == AutomationType.MANUAL;

    /**
     * 返回一个返回的 {@code Predicate} {@code true} 适用于任何输入。
     */
    public static <T> Predicate<T> alwaysTrue() {
        return (Predicate<T>) alwaysTrue;
    }

    /**
     * 返回一个返回布尔值的 {@code BiPredicate} {@code true} 适用于任何输入。
     */
    public static <T, U> BiPredicate<T, U> alwaysTrueBi() {
        return (BiPredicate<T, U>) alwaysTrueBi;
    }

    /**
     * 返回一个 {@code TriPredicate} ，该 {@code Predicate} 返回 {@code true} 适用于任何输入。
     */
    public static <T, U, V> TriPredicate<T, U, V> alwaysTrueTri() {
        return (TriPredicate<T, U, V>) alwaysTrueTri;
    }

    /**
     * 返回一个返回的{@code false} {@code false} 适用于任何输入。
     */
    public static <T> Predicate<T> alwaysFalse() {
        return (Predicate<T>) alwaysFalse;
    }

    /**
     * 返回一个返回布尔值的 {@code BiPredicate} {@code false} 适用于任何输入。
     */
    public static <T, V> BiPredicate<T, V> alwaysFalseBi() {
        return (BiPredicate<T, V>) alwaysFalseBi;
    }

    /**
     * 返回一个 {@code TriPredicate} ，该 {@code Predicate} 返回 {@code false} 适用于任何输入
     */
    public static <T, U, V> TriPredicate<T, U, V> alwaysFalseTri() {
        return (TriPredicate<T, U, V>) alwaysFalseTri;
    }

    /**
     * 返回一个返回布尔值的 {@code BiPredicate} {@code true} 当自动化类型为内部时，适用于任何输入。
     *
     * @since 10.3.3
     */
    public static <T> BiPredicate<T, @NotNull AutomationType> internalOnly() {
        return (BiPredicate<T, @NotNull AutomationType>) internalOnly;
    }

    /**
     * 返回一个返回布尔值的 {@code BiPredicate} {@code true} 当自动化类型不是外部类型时，对于任何输入。
     *
     * @since 10.3.3
     */
    public static <T> BiPredicate<T, @NotNull AutomationType> notExternal() {
        return (BiPredicate<T, @NotNull AutomationType>) notExternal;
    }

    /**
     * 返回一个返回布尔值的 {@code BiPredicate} {@code true} 当自动化类型为手动时，适用于任何输入。
     *
     * @since 10.7.0
     */
    public static <T> BiPredicate<T, @NotNull AutomationType> manualOnly() {
        return (BiPredicate<T, @NotNull AutomationType>) manualOnly;
    }
}

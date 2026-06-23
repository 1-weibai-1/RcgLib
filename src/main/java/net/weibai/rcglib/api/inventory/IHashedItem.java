package net.weibai.rcglib.api.inventory;

import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 表示用于比较的"{@code Item Type}" {@link ItemStack ItemStack} 没有大小。
 *
 * @since 10.3.6
 */
@MethodsReturnNonnullByDefault
public interface IHashedItem {

    /**
     * 获取支撑此物品类型的内部 {@link ItemStack}。<strong>IMPORTANT</strong>的是不要修改返回的值。
     *
     * @return 获取支持此物品类型的内部 {@link ItemStack}。
     *
     * @apiNote 请勿修改返回值。此功能仅在出于性能原因需要使用堆栈且不需要进行修改的情况下才会暴露。
     */
    ItemStack getInternalStack();

    /**
     * 使用给定的数量创建此类型的可变 {@link ItemStack}。
     *
     * @param size 要创建的堆栈大小。
     *
     * @return 这种类型的新 {@link ItemStack}。
     */
    ItemStack createStack(int size);

    /**
     * 帮助获取此物品类型所代表的{@link Item}。
     *
     * @return 此物品类型所代表的 {@link Item}。
     */
    default Item getItem() {
        return getInternalStack().getItem();
    }

    /**
     * 辅助工具，用于获取此物品类型所代表的 {@link Item} 的持有者。
     *
     * @return 该项目类型所代表的{@link Item}的持有者。
     * @since 10.7.11
     */
    default Holder<Item> getItemHolder() {
        return getInternalStack().getItemHolder();
    }

    /**
     * 获取此物品类型所代表的{@link Item}的最大堆叠数量的辅助方法。
     *
     * @return 此物品类型所代表的{@link Item}的最大堆叠数量。
     */
    default int getMaxStackSize() {
        return getInternalStack().getMaxStackSize();
    }
}
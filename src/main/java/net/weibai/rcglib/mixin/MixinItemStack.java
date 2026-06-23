package net.weibai.rcglib.mixin;

import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.neoforge.common.MutableDataComponentHolder;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import net.weibai.rcglib.init.RcgLibDataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(ItemStack.class)
public abstract class MixinItemStack implements DataComponentHolder, IItemStackExtension, MutableDataComponentHolder {
    /**
     * @author ???explosive
     * @reason ??rewrite
     */
    @Overwrite
    private static DataResult<ItemStack> validateStrict(ItemStack stack) {
        DataResult<Unit> dataresult = validateComponents(stack.getComponents());
        if (dataresult.isError()) {
            return dataresult.map((p_340777_) -> stack);
        } else {
            if (stack.getCount() > stack.getMaxStackSize()) {
                return DataResult.error(() -> {
                    int count = stack.getCount();
                    return "Item stack with stack size of " + count + " was larger than maximum: " + stack.getMaxStackSize();
                });
            }

            Integer eat = stack.get(RcgLibDataComponents.EAT);
            Integer maxEat = stack.get(RcgLibDataComponents.MAX_EAT);

            if (eat != null && maxEat != null && eat > maxEat) {
                return DataResult.error(() -> {
                    return "Repeated consumption of items, number of repetitions " + eat + " was larger than maximum: " + maxEat;
                });
            }

            return DataResult.success(stack);
        }
    }


    /**
     * @author ???explosive
     * @reason ??rewrite
     */
    @Overwrite
    public static DataResult<Unit> validateComponents(DataComponentMap components) {
        if ((components.has(DataComponents.MAX_DAMAGE) || components.has(RcgLibDataComponents.MAX_EAT.get())) && (Integer)components.getOrDefault(DataComponents.MAX_STACK_SIZE, 1) > 1) {
            return DataResult.error(() -> "Items cannot be both (perishable or consumable) and stackable at the same time.");
        } else {
            ItemContainerContents itemcontainercontents = (ItemContainerContents)components.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);

            for(ItemStack itemstack : itemcontainercontents.nonEmptyItems()) {
                int i = itemstack.getCount();
                int j = itemstack.getMaxStackSize();
                if (i > j) {
                    return DataResult.error(() -> "Item stack with count of " + i + " was larger than maximum: " + j);
                }
                int i1 = itemstack.get(RcgLibDataComponents.EAT);
                int j1 = itemstack.get(RcgLibDataComponents.MAX_EAT);
                if (i1 > j1) {
                    return DataResult.error(() -> "Item stack with eat count of " + i1 + " was larger than maximum eat: " + j1);
                }
            }

            return DataResult.success(Unit.INSTANCE);
        }
    }


}

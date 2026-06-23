package net.weibai.rcglib.utils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weibai.rcglib.init.RcgLibDataComponents;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class ItemStackUtil {
    public static void hurtAndBreak(ItemStack stack, int eatAmount, LivingEntity entity, EquipmentSlot slot) {
        Level var5 = entity.level();
        if (var5 instanceof ServerLevel serverlevel) {
            hurtAndBreak(stack, eatAmount, serverlevel, (LivingEntity)entity, (item) -> entity.onEquippedItemBroken(item, slot));
        }

    }
    public static void hurtAndBreak(ItemStack stack, int eatAmount, ServerLevel level, @Nullable LivingEntity livingEntity, Consumer<Item> onBreak) {
        if (stack.has(RcgLibDataComponents.MAX_EAT) && !stack.has(DataComponents.UNBREAKABLE) && stack.has(RcgLibDataComponents.EAT)) {
            int i = getEat(stack) + eatAmount;
            setEat(stack, i);
            if (i >= getMaxEat(stack)) {
                Item item = stack.getItem();
                stack.shrink(1);
                onBreak.accept(item);
            }
        }
    }
    public static boolean isEat(ItemStack stack) {
        return getEat(stack) > 0;
    }

    public static void setEat(ItemStack stack, int damage) {
        stack.set(RcgLibDataComponents.EAT, Mth.clamp(damage, 0, getMaxEat(stack)));
    }
    public static int getEat(ItemStack stack) {
        return Mth.clamp((Integer)stack.getOrDefault(RcgLibDataComponents.EAT, 0), 0, getMaxEat(stack));
    }

    public static int getMaxEat(ItemStack stack) {
        return (Integer)stack.getOrDefault(RcgLibDataComponents.MAX_EAT, 0);
    }
}

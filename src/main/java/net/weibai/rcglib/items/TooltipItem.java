package net.weibai.rcglib.items;

import lombok.Getter;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class TooltipItem extends Item {
    @Getter
    private final Component[] TIPS;
    public TooltipItem(Properties properties, Component... tips) {
        super(properties);
        this.TIPS = tips;
    }
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        List<Component> tips = List.of(this.TIPS);
        tooltipComponents.addAll(tips);
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}

package net.weibai.rcglib.event.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.weibai.rcglib.blocks.itemblock.ItemBlock;
import net.weibai.rcglib.blocks.itemblock.ItemBlockEntity;
import net.weibai.rcglib.init.RcgLibBlocks;
import net.weibai.rcglib.init.RcgLibKeyMappings;
import net.weibai.rcglib.network.NetWorkUtils;
import net.weibai.rcglib.network.to_server.PacketPlaceItem;
import net.weibai.rcglib.network.to_server.PacketPlaceItemBlock;

public class RcgLibInputEvent {
    public RcgLibInputEvent() {}
    @SubscribeEvent
    public void onKeyInput(InputEvent.Key event) {
        if (RcgLibKeyMappings.PLACE_ITEM_KEY.consumeClick()) {
            Player player = Minecraft.getInstance().player;
            if (player == null) return;

            ItemStack mainHandItem = player.getMainHandItem();
            if (mainHandItem.isEmpty()) return;

            BlockHitResult hitResult = (BlockHitResult) player.pick(player.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE), 0f, false);
            NetWorkUtils.sendToServer(new PacketPlaceItemBlock(hitResult,0));
            if(ItemBlock.useOn((ItemBlock) RcgLibBlocks.ITEM_BLOCK.get(), new UseOnContext(player, InteractionHand.MAIN_HAND, hitResult)).consumesAction()){

                NetWorkUtils.sendToServer(new PacketPlaceItem(hitResult.getBlockPos(), player.getMainHandItem()));
                BlockEntity blockEntity = player.level().getBlockEntity(hitResult.getBlockPos());

                if (blockEntity instanceof ItemBlockEntity itemBlockEntity) {
//                        itemBlockEntity.setItem(0, player.getMainHandItem().copy());
//                        itemBlockEntity.setChanged();

                    if (!player.getAbilities().instabuild) {
                        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                    }

                }
            }
        }
    }
}
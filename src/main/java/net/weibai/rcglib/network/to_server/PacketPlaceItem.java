package net.weibai.rcglib.network.to_server;


import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.blocks.itemblock.ItemBlockEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record PacketPlaceItem(BlockPos pos, ItemStack itemStack) implements CustomPacketPayload {
    public static final Type<PacketPlaceItem> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RcgLibMod.MODID, "place_item"));
//    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlaceItem> STREAM_CODEC = StreamCodec.composite(
//            BlockPos.STREAM_CODEC,
//            PacketPlaceItem::pos,
//            validatedStreamCodec(ItemStack.STREAM_CODEC),
//            PacketPlaceItem::itemStack,
//            PacketPlaceItem::new
//    );


    public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlaceItem> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public void encode(RegistryFriendlyByteBuf buf, PacketPlaceItem packet) {
            buf.writeBlockPos(packet.pos);
            Tag tag = packet.itemStack.saveOptional(buf.registryAccess());
            buf.writeNbt(tag);
        }

        @Override
        public PacketPlaceItem decode(RegistryFriendlyByteBuf buf) {
            BlockPos pos = buf.readBlockPos();
            CompoundTag tag = buf.readNbt();
            ItemStack stack = ItemStack.parseOptional(buf.registryAccess(), tag);
            return new PacketPlaceItem(pos, stack);
        }
    };

    @Override
    public @NotNull Type<PacketPlaceItem> type() {
        return TYPE;
    }

    public static void handle(PacketPlaceItem payload, IPayloadContext context) {
        ServerPlayer player = (ServerPlayer) Objects.requireNonNull(context.player());

        context.enqueueWork(() -> {

            BlockEntity blockEntity = player.level().getBlockEntity(payload.pos);

            if (blockEntity instanceof ItemBlockEntity itemBlockEntity) {

                ItemStack stack = payload.itemStack.copy();
//                stack.remove(DataComponents.ENCHANTMENTS);
                // 执行物品操作
                itemBlockEntity.setItem(0, stack);
                itemBlockEntity.setChanged(); // 标记数据变更

                // 消耗物品
                if (!player.getAbilities().instabuild) {
                    player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
                }

            }

        });
    }

}

package net.weibai.rcglib.network.to_server;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.blocks.itemblock.ItemBlock;
import net.weibai.rcglib.init.RcgLibBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public record PacketPlaceItemBlock(BlockHitResult hit, int id) implements CustomPacketPayload {
    public static final Type<PacketPlaceItemBlock> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(RcgLibMod.MODID, "place_item_block"));
    public static final StreamCodec<FriendlyByteBuf, BlockHitResult> BLOCK_HIT_RESULT = StreamCodec.of(FriendlyByteBuf::writeBlockHitResult, FriendlyByteBuf::readBlockHitResult);
    public static final StreamCodec<FriendlyByteBuf, Integer> INTEGER_STREAM_CODEC = StreamCodec.of(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);

    public static final StreamCodec<FriendlyByteBuf, PacketPlaceItemBlock> STREAM_CODEC = StreamCodec.composite(
            BLOCK_HIT_RESULT,
            PacketPlaceItemBlock::hit,
            INTEGER_STREAM_CODEC,
            PacketPlaceItemBlock::id,
            PacketPlaceItemBlock::new
    );

    @Override
    public @NotNull Type<PacketPlaceItemBlock> type() {
        return TYPE;
    }

    public static void handle(PacketPlaceItemBlock payload, IPayloadContext context) {
        ServerPlayer player = (ServerPlayer) Objects.requireNonNull(context.player());


        ItemStack mainHandItem = player.getMainHandItem();
        if (mainHandItem.isEmpty()) return;
        BlockHitResult hitResult = payload.hit();

        ItemBlock.useOn((ItemBlock) RcgLibBlocks.ITEM_BLOCK.get(), new UseOnContext(player, InteractionHand.MAIN_HAND, hitResult));
    }
}

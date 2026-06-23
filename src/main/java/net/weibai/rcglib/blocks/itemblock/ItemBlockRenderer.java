package net.weibai.rcglib.blocks.itemblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;


@OnlyIn(Dist.CLIENT)
public class ItemBlockRenderer implements BlockEntityRenderer<ItemBlockEntity> {
    private final ItemRenderer itemRenderer;

    public ItemBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(ItemBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemStack itemStack = entity.items.getStackInSlot(0);

        // 根据方块朝向调整旋转
        BlockState state = entity.getBlockState();
        Direction facing = state.getValue(ItemBlock.FACING);

        poseStack.pushPose();
        // 将物品定位到方块中心
        switch (facing.getOpposite()) {
            case DOWN -> poseStack.translate(0.5, 0, 0.5);
            case UP -> poseStack.translate(0.5, 1, 0.5);
            case NORTH -> poseStack.translate(0.5, 0.5, 0);
            case SOUTH -> poseStack.translate(0.5, 0.5, 1);
            case WEST -> poseStack.translate(0, 0.5, 0.5);
            case EAST -> poseStack.translate(1, 0.5, 0.5);
        }

        float additionalDegrees = entity.rotation * 45f;
        switch (facing) {
            case NORTH -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(0));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
            case EAST -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(270));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
            case WEST -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(90));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
            case SOUTH -> {
                poseStack.mulPose(Axis.YP.rotationDegrees(180));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
            case UP -> {
                poseStack.mulPose(Axis.XP.rotationDegrees(90));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
            case DOWN -> {
                poseStack.mulPose(Axis.XN.rotationDegrees(90));
                poseStack.mulPose(Axis.ZP.rotationDegrees(additionalDegrees));
            }
        }



        // 调整物品大小
        poseStack.scale(0.6F, 0.6F, 0.6F);

        // 渲染物品
        itemRenderer.renderStatic(itemStack, ItemDisplayContext.FIXED,
                packedLight, packedOverlay, poseStack, buffer, entity.getLevel(), 0);

        poseStack.popPose();
    }
}

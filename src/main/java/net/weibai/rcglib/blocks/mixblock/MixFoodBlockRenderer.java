package net.weibai.rcglib.blocks.mixblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec2;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;


@OnlyIn(Dist.CLIENT)
public class MixFoodBlockRenderer implements BlockEntityRenderer<MixFoodBlockEntity> {
    private final ItemRenderer itemRenderer;
    public static final float ADD_SIZE = 0.25f;
    public static final Vec2[][] VEC2S = {
            new Vec2[]{},
            new Vec2[]{new Vec2(0.5f, 0.5f)},
            new Vec2[]{new Vec2(0.5f - ADD_SIZE, 0.5f), new Vec2(0.5f + ADD_SIZE, 0.5f)},
            new Vec2[]{new Vec2(0.5f - ADD_SIZE, 0.5f - ADD_SIZE), new Vec2(0.5f + ADD_SIZE, 0.5f - ADD_SIZE), new Vec2(0.5f, 0.5f + ADD_SIZE)},
            new Vec2[]{new Vec2(0.5f - ADD_SIZE, 0.5f - ADD_SIZE), new Vec2(0.5f + ADD_SIZE, 0.5f - ADD_SIZE),new Vec2(0.5f - ADD_SIZE, 0.5f + ADD_SIZE), new Vec2(0.5f + ADD_SIZE, 0.5f + ADD_SIZE)}
    };
    public MixFoodBlockRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(MixFoodBlockEntity entity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {

        Direction direction = entity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite();
        int count = entity.items.getSlots();
        if (count <= 0 || count >= VEC2S.length) {
            return;
        }
        Vec2[] positions = VEC2S[count];

        for (int i = 0; i < entity.items.getSlots(); i++) {
            if (i >= positions.length) {
                break;
            }
            ItemStack stack = entity.items.getStackInSlot(i);
            Vec2 position = positions[i];
            renderItem(stack, entity, direction, position, poseStack, buffer, packedLight, packedOverlay);
        }
    }

    private void renderItem(ItemStack stack, MixFoodBlockEntity entity, Direction direction, Vec2 position, PoseStack poseStack, MultiBufferSource pBuffer, int pPackedLight, int pPackedOverlay) {
        boolean isBlock = stack.getItem() instanceof BlockItem;
        int posLong = (int) entity.getBlockPos().asLong();
        float rotation = -direction.toYRot();
        poseStack.pushPose();
        Vec2 transformedPosition = transformPositionByDirection(position, direction);
        poseStack.translate(transformedPosition.x, 0.125, transformedPosition.y);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation - 15));
        poseStack.mulPose(Axis.XP.rotationDegrees(0));
        poseStack.scale(0.5f, 0.5f, 0.5f);
        if (entity.getLevel() != null) {
            itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED,
                    pPackedLight, pPackedOverlay, poseStack, pBuffer, entity.getLevel(), 0);
        }
        poseStack.popPose();
    }

    private Vec2 transformPositionByDirection(Vec2 position, Direction direction) {
        float x = position.x;
        float y = position.y;
        return switch (direction) {
            case NORTH -> new Vec2(x, y);
            case SOUTH -> new Vec2(1 - x, 1 - y);
            case EAST -> new Vec2(y, 1 - x);
            case WEST -> new Vec2(1 - y, x);
            default -> position;
        };
    }

}

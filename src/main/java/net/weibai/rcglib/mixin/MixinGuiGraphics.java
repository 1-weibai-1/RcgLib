package net.weibai.rcglib.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.IGuiGraphicsExtension;
import net.weibai.rcglib.init.RcgLibDataComponents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OnlyIn(Dist.CLIENT)
@Mixin(GuiGraphics.class)
public abstract class MixinGuiGraphics implements IGuiGraphicsExtension {
    protected MixinGuiGraphics(PoseStack pose) {
        this.pose = pose;
    }

    @Shadow
    public abstract void fill(RenderType renderType, int minX, int minY, int maxX, int maxY, int color);
    @Mutable
    @Final
    @Shadow
    private final PoseStack pose;
    @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
    public void renderItemDecorations(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        if (!stack.isEmpty()) {
            this.pose.pushPose();
            int currentEat = stack.getOrDefault(RcgLibDataComponents.EAT, 0);
            int maxEat = stack.getOrDefault(RcgLibDataComponents.MAX_EAT, 1);

            if (currentEat >0) {
                int l = Math.round(13.0F - (float) currentEat * 13.0F / (float) maxEat);
                int i = 0x5FCCFF;
                int j = x + 2;
                int k = y + 13;
                this.fill(RenderType.guiOverlay(), j, k, j + 13, k + 2, -16777216);
                this.fill(RenderType.guiOverlay(), j, k, j + l, k + 1, i | -16777216);
            }
            this.pose.popPose();
        }
    }
}

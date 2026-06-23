package net.weibai.rcglib.utils;

import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.resources.ResourceLocation;

public class WidgetSpritesUtil {
    public static WidgetSprites create(String modid, String enabled, String disabled){
        return new WidgetSprites(ResourceLocation.fromNamespaceAndPath(modid, enabled), ResourceLocation.fromNamespaceAndPath(modid, disabled));
    }
}

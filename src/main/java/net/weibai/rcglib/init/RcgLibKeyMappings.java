package net.weibai.rcglib.init;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.utils.UtilTranslatable;
import org.apache.commons.lang3.ArrayUtils;
import org.lwjgl.glfw.GLFW;

public class RcgLibKeyMappings {
    /**主类*/
    public static final String MAIN_MOD = UtilTranslatable.setCategory(RcgLibMod.MODID,"main");
    public static final KeyMapping PLACE_ITEM_KEY = create(
            "place_item",
            MAIN_MOD,
            GLFW.GLFW_KEY_V
    );
    //    public static final KeyMapping PLACE_SOIL_BURNING_BLOCK_KEY = create(
//            "place_soil_burning_block",
//            KeyConflictContext.UNIVERSAL,
//            KeyModifier.SHIFT,
//            InputConstants.Type.KEYSYM,
//            MAIN_MOD,
//            GLFW.GLFW_KEY_V
//    );
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        registerKeyBinding(PLACE_ITEM_KEY);
//        registerKeyBinding(PLACE_SOIL_BURNING_BLOCK_KEY);

    }
    private static KeyMapping create(String name, KeyConflictContext context, KeyModifier modifier, InputConstants.Type type, String category, int key){
        return new KeyMapping(UtilTranslatable.setKeyMapping(RcgLibMod.MODID,name), context, modifier, type, key, category);
    }

    private static KeyMapping create(String name, String category, int key){
        return new KeyMapping(UtilTranslatable.setKeyMapping(RcgLibMod.MODID,name), key, category);
    }
    private static KeyMapping create(String name, String category, InputConstants.Type type, int key){
        return new KeyMapping(UtilTranslatable.setKeyMapping(RcgLibMod.MODID,name), type, key, category);
    }
    public static synchronized void registerKeyBinding(KeyMapping key) {
        Minecraft.getInstance().options.keyMappings = ArrayUtils.add(Minecraft.getInstance().options.keyMappings, key);
    }
}

package net.weibai.rcglib.event.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.weibai.rcglib.blocks.itemblock.ItemBlockRenderer;
import net.weibai.rcglib.blocks.mixblock.MixFoodBlockRenderer;
import net.weibai.rcglib.init.RcgLibBlockEntityTypes;
import net.weibai.rcglib.init.RcgLibKeyMappings;

@OnlyIn(Dist.CLIENT)
public class ClientEvent {
    private ClientEvent(){}
    public static void init(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(RcgLibKeyMappings::onClientSetup);
        NeoForge.EVENT_BUS.register(new RcgLibInputEvent());
     }
    public static void preInitClient() {
        BlockEntityRenderers.register(RcgLibBlockEntityTypes.ITEM_BLOCK_ENTITY.get(), ItemBlockRenderer::new);
        BlockEntityRenderers.register(RcgLibBlockEntityTypes.MIX_BLOCK_ENTITY.get(), MixFoodBlockRenderer::new);


    }
}

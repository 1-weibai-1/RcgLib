package net.weibai.rcglib;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.HandlerThread;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.weibai.rcglib.event.client.ClientEvent;
import net.weibai.rcglib.init.RcgLibBlockEntityTypes;
import net.weibai.rcglib.init.RcgLibBlocks;
import net.weibai.rcglib.init.RcgLibDataComponents;
import net.weibai.rcglib.network.to_server.PacketPlaceItem;
import net.weibai.rcglib.network.to_server.PacketPlaceItemBlock;
import org.slf4j.Logger;

@Mod(RcgLibMod.MODID)
@EventBusSubscriber
public class RcgLibMod {
    public static final String MODID = "rcg_lib";
    public static final Logger logger = LogUtils.getLogger();
    public RcgLibMod(IEventBus modEventBus, ModContainer modContainer) {
        RcgLibDataComponents.REGISTER.register(modEventBus);
        RcgLibBlocks.REGISTER.register(modEventBus);
        RcgLibBlockEntityTypes.REGISTER.register(modEventBus);
        if (FMLEnvironment.dist.isClient()) {
            modEventBus.addListener(this::clientSetup);
            ClientEvent.init(modEventBus, modContainer);
        }
    }
    public static ResourceLocation rl(String name){
        return ResourceLocation.fromNamespaceAndPath(MODID, name);
    }
    @OnlyIn(Dist.CLIENT)
    public void clientSetup(FMLClientSetupEvent event) {
        ClientEvent.preInitClient();
    }
    @SubscribeEvent
    public static void registerPayload(final RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(MODID)
                .executesOn(HandlerThread.NETWORK);

        registrar.playToServer(
                PacketPlaceItemBlock.TYPE,
                PacketPlaceItemBlock.STREAM_CODEC,
                PacketPlaceItemBlock::handle
        );
        registrar.playToServer(
                PacketPlaceItem.TYPE,
                PacketPlaceItem.STREAM_CODEC,
                PacketPlaceItem::handle
        );
    }
}

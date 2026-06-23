package net.weibai.rcglib.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.blocks.itemblock.ItemBlockEntity;
import net.weibai.rcglib.blocks.mixblock.MixFoodBlockEntity;

import java.util.function.Supplier;

public class RcgLibBlockEntityTypes {
    public static final DeferredRegister<BlockEntityType<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, RcgLibMod.MODID);
    public static final Supplier<BlockEntityType<MixFoodBlockEntity>> MIX_BLOCK_ENTITY = REGISTER.register(
            "mix_block_entity",
            () -> BlockEntityType.Builder.of(
                    MixFoodBlockEntity::new,
                    RcgLibBlocks.MIX_BLOCK.get()
            ).build(null));
    public static final Supplier<BlockEntityType<ItemBlockEntity>> ITEM_BLOCK_ENTITY = REGISTER.register(
            "item_block_entity",
            () -> BlockEntityType.Builder.of(ItemBlockEntity::new, RcgLibBlocks.ITEM_BLOCK.get()).build(null));
}

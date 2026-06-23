package net.weibai.rcglib.init;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.weibai.rcglib.RcgLibMod;
import net.weibai.rcglib.blocks.itemblock.ItemBlock;
import net.weibai.rcglib.blocks.mixblock.MixFoodBlock;

public class RcgLibBlocks {
    public static final DeferredRegister.Blocks REGISTER = DeferredRegister.createBlocks(RcgLibMod.MODID);
    public static final DeferredBlock<Block> MIX_BLOCK = REGISTER.register("mix_block", ()->new MixFoodBlock(BlockBehaviour.Properties.of().strength(0.5F, 0.5F).sound(SoundType.WOOL).noOcclusion().isRedstoneConductor((bs, br, bp) -> false)));
    public static final DeferredBlock<Block> ITEM_BLOCK = REGISTER.register("item_block", ()->new ItemBlock(BlockBehaviour.Properties.of()));
}

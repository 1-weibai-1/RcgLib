package net.weibai.rcglib.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.weibai.rcglib.api.block.IPileBlock;
import net.weibai.rcglib.api.item.IPileBlockItem;
import net.weibai.rcglib.blocks.AbstractPileBlock;
import net.weibai.rcglib.blocks.BreadBlock;
import net.weibai.rcglib.blocks.mixblock.MixFoodBlockEntity;
import net.weibai.rcglib.init.RcgLibBlocks;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class BreadItem extends BlockItem implements IPileBlockItem {
    protected BreadItem(Block block, Properties properties) {
        super(block, properties);

    }
    @Override
    public @NotNull InteractionResult useOn(UseOnContext pContext) {
        Player player = pContext.getPlayer();
        assert player != null;
        if (player.isShiftKeyDown()) {
            BlockPos pos = pContext.getClickedPos();
            BlockState state = pContext.getLevel().getBlockState(pos);
            if(!state.is(this.getBlock())){//这个方块不是手中物品
                BlockPos facePos = pContext.getClickedPos().relative(pContext.getClickedFace());
                BlockState faceState = pContext.getLevel().getBlockState(facePos);
                if(faceState.is(this.getBlock())){//我要放置的位置是手中物品
                    return this.placeBread(pContext.getLevel(), facePos, player, pContext.getHand(), pContext.getItemInHand());
                }else {//我要放置的位置不是手中物品
                    if(faceState.getBlock() instanceof IPileBlock){//我要放置的位置是堆叠方块
                        fillMixBlock(pContext.getLevel(), facePos, player, pContext.getHand(), this.getBlock());
                    }else if(faceState.is(RcgLibBlocks.MIX_BLOCK)) {
                        fillMixBlock(pContext.getLevel(), facePos, player, pContext.getHand(), this.getBlock());
                    }else {//我要放置的位置不是堆叠方块
                        if(state.getBlock() instanceof IPileBlock){//我要放置的位置是堆叠方块
                            fillMixBlock(pContext.getLevel(), pos, player, pContext.getHand(), this.getBlock());
                        }else if(state.is(RcgLibBlocks.MIX_BLOCK)) {
                            fillMixBlock(pContext.getLevel(), pos, player, pContext.getHand(), this.getBlock());
                        }else {
                            return this.place(new BlockPlaceContext(pContext));
                        }
                    }
                }
            }

            if(state.is(this.getBlock())) {//这个方块是手中物品
                return this.placeBread(pContext.getLevel(), pos, player, pContext.getHand(), pContext.getItemInHand());
            }
        }
        return super.use(pContext.getLevel(), pContext.getPlayer(), pContext.getHand()).getResult();
    }
    public InteractionResult fillMixBlock(Level level, BlockPos pos, Player  player, InteractionHand hand, Block blockItemBlock){
        if(level.getBlockState(pos).getBlock() instanceof IPileBlock pIPileBlock){
            int pileCount = level.getBlockState(pos).getValue(pIPileBlock.getPileCountProperty());
            if(level.setBlock(pos, RcgLibBlocks.MIX_BLOCK.get().defaultBlockState().setValue(AbstractPileBlock.FACING, level.getBlockState(pos).getValue(AbstractPileBlock.FACING)), 3)){
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity instanceof MixFoodBlockEntity mixFoodBlockEntity) {
                    for (int i = 0; i < pileCount; i++) {
                        mixFoodBlockEntity.addItem(new ItemStack(pIPileBlock.asItem()));
                        mixFoodBlockEntity.updateBlock();
                    }
                    mixFoodBlockEntity.addItem(new ItemStack(blockItemBlock));
                    mixFoodBlockEntity.updateBlock();
                    if (blockItemBlock instanceof AbstractPileBlock pblockItemBlock && pblockItemBlock.getPlaceSound() != null) {
                        level.playSound(null, pos, pblockItemBlock.getPlaceSound(), SoundSource.BLOCKS);
                    }
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        if(level.getBlockState(pos).is(RcgLibBlocks.MIX_BLOCK)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof MixFoodBlockEntity mixFoodBlockEntity) {
                boolean flag = mixFoodBlockEntity.addItem(new ItemStack(blockItemBlock));
                if (flag){
                    if (!player.getAbilities().instabuild) {
                        player.getItemInHand(hand).shrink(1);
                    }
                    if (blockItemBlock instanceof AbstractPileBlock pblockItemBlock && pblockItemBlock.getPlaceSound() != null) {
                        level.playSound(null, pos, pblockItemBlock.getPlaceSound(), SoundSource.BLOCKS);
                    }
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(level, player, hand).getResult();
    }

    public InteractionResult placeBread(Level level, BlockPos pos, Player  player, InteractionHand hand, ItemStack stack) {
        if(level.getBlockState(pos).is(this.getBlock())) {
            int value = level.getBlockState(pos).getValue(BreadBlock.PILE_4);
            if (level.getBlockState(pos).getBlock() instanceof BreadBlock block && value < block.getMaxPile()) {
                level.setBlock(pos, level.getBlockState(pos).setValue(BreadBlock.PILE_4, value + 1), 3);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                if (block.getPlaceSound() != null) {
                    level.playSound(null, pos, block.getPlaceSound(), SoundSource.BLOCKS);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return super.use(level, player, hand).getResult();
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level pLevel, Player pPlayer, @NotNull InteractionHand pUsedHand) {
        ItemStack itemstack = pPlayer.getItemInHand(pUsedHand);
        FoodProperties foodproperties = itemstack.getFoodProperties(pPlayer);
        if (Boolean.TRUE.equals(itemstack.get(this.perfectComponent()))){
            pPlayer.startUsingItem(pUsedHand);
            return InteractionResultHolder.consume(itemstack);
        }
        if (foodproperties != null && pPlayer.canEat(foodproperties.canAlwaysEat())) {
            pPlayer.startUsingItem(pUsedHand);
            return InteractionResultHolder.consume(itemstack);
        }
        return super.use(pLevel, pPlayer, pUsedHand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (Boolean.TRUE.equals(stack.get(this.perfectComponent()))){
            tooltipComponents.add(Component.translatable("tooltips.rcglib.perfect").withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);

    }

    @Override
    public @NotNull String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }
    public abstract DataComponentType<Boolean> perfectComponent();

    @Override
    public Block asBlock() {
        return getBlock();
    }
}
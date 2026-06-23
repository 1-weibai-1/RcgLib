package net.weibai.rcglib.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.weibai.rcglib.api.block.IPileBlock;
import net.weibai.rcglib.api.item.IPileBlockItem;
import net.weibai.rcglib.blocks.AbstractPileBlock;
import net.weibai.rcglib.blocks.BlockStateProperties;
import net.weibai.rcglib.blocks.mixblock.MixFoodBlockEntity;
import net.weibai.rcglib.init.RcgLibBlocks;
import net.weibai.rcglib.init.RcgLibDataComponents;
import net.weibai.rcglib.utils.ItemStackUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public abstract class FoodWeaponItem extends BlockItem implements IPileBlockItem {
    protected FoodWeaponItem(Block block, int max_eat, Rarity rarity, ItemAttributeModifiers itemAttributeModifiers, FoodProperties foodProperties) {
        super(block, new Properties()
                .component(RcgLibDataComponents.MAX_EAT, max_eat)
                .component(DataComponents.MAX_STACK_SIZE, 1)
                .component(RcgLibDataComponents.EAT, 0)
                .food(foodProperties)
                .attributes(itemAttributeModifiers)
                .rarity(rarity)
        );
    }
    protected FoodWeaponItem(Block block, int max_eat, Rarity rarity, FoodProperties foodProperties) {
        super(block, new Properties()
                .component(RcgLibDataComponents.MAX_EAT, max_eat)
                .component(DataComponents.MAX_STACK_SIZE, 1)
                .component(RcgLibDataComponents.EAT, 0)
                .food(foodProperties)
                .rarity(rarity)
        );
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
                    int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                    if(pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                        return this.placeBlock(pContext.getLevel(), facePos, player, pContext.getHand(), pContext.getItemInHand());
                    }
                }else {//我要放置的位置不是手中物品
                    if(faceState.getBlock() instanceof IPileBlock){//我要放置的位置是堆叠方块
                        int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                        if(pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                            fillMixBlock(pContext.getLevel(), facePos, player, pContext.getHand(), this.getBlock());
                        }
                    }else if(faceState.is(RcgLibBlocks.MIX_BLOCK)) {
                        int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                        if(pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                            fillMixBlock(pContext.getLevel(), facePos, player, pContext.getHand(), this.getBlock());
                        }
                    }else {//我要放置的位置不是堆叠方块


                        if(state.getBlock() instanceof IPileBlock){//我要放置的位置是堆叠方块
                            int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                            if (pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                                fillMixBlock(pContext.getLevel(), pos, player, pContext.getHand(), this.getBlock());
                            }
                        }else if(state.is(RcgLibBlocks.MIX_BLOCK)) {
                            int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                            if (pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                                fillMixBlock(pContext.getLevel(), pos, player, pContext.getHand(), this.getBlock());
                            }
                        }else {
                            int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                            if (pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                                return this.place(new BlockPlaceContext(pContext));
                            }
                        }
                    }
                }
            }

            if(state.is(this.getBlock())) {//这个方块是手中物品
                int currentEat = pContext.getItemInHand().getOrDefault(RcgLibDataComponents.EAT, 0);
                if(pContext.getItemInHand().has(RcgLibDataComponents.MAX_EAT) && pContext.getItemInHand().has(RcgLibDataComponents.EAT) && currentEat == 0) {
                    return this.placeBlock(pContext.getLevel(), pos, player, pContext.getHand(), pContext.getItemInHand());
                }
            }
        }
        return super.use(pContext.getLevel(), pContext.getPlayer(), pContext.getHand()).getResult();
    }

    public InteractionResult placeBlock(Level level, BlockPos pos, Player  player, InteractionHand hand, ItemStack stack) {
        int currentEat = stack.getOrDefault(RcgLibDataComponents.EAT, 0);
        if(stack.has(RcgLibDataComponents.MAX_EAT) && stack.has(RcgLibDataComponents.EAT) && currentEat == 0){
            if (level.getBlockState(pos).is(this.getBlock())) {
                int value = level.getBlockState(pos).getValue(BlockStateProperties.PILE_4);
                if (level.getBlockState(pos).getBlock() instanceof AbstractPileBlock block && value < block.getMaxPile()) {
                    level.setBlock(pos, level.getBlockState(pos).setValue(BlockStateProperties.PILE_4, value + 1), 3);
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    if (block.getPlaceSound() != null) {
                        level.playSound(null, pos, block.getPlaceSound(), SoundSource.BLOCKS);
                    }
                    return InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
        }
        return super.use(level, player, hand).getResult();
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
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        FoodProperties foodproperties = stack.getFoodProperties(livingEntity);
        return foodproperties != null ? eat(livingEntity, level, stack, foodproperties) : stack;
    }
    public ItemStack eat(LivingEntity livingEntity, Level level, ItemStack food, FoodProperties foodProperties) {
        if (livingEntity instanceof Player player && !player.getAbilities().instabuild) {
            level.playSound((Player)null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), livingEntity.getEatingSound(food), SoundSource.NEUTRAL, 1.0F, 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.4F);
            addEatEffect(livingEntity, foodProperties);
            player.getFoodData().eat(foodProperties.nutrition(), foodProperties.saturation());
            int i = ItemStackUtil.getEat(food) + 1;
            ItemStackUtil.setEat(food, i);
            if (i >= ItemStackUtil.getMaxEat(food)) {
                food.shrink(1);
            }
            livingEntity.gameEvent(GameEvent.EAT);
        }
        return food;
    }

    private void addEatEffect(LivingEntity livingEntity, FoodProperties foodProperties) {
        if (!livingEntity.level().isClientSide()) {
            for(FoodProperties.PossibleEffect foodproperties$possibleeffect : foodProperties.effects()) {
                if (RandomSource.create().nextFloat() < foodproperties$possibleeffect.probability()) {
                    livingEntity.addEffect(foodproperties$possibleeffect.effect());
                }
            }
        }

    }
    @Override
    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entity, LivingEntity sourceentity) {
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker instanceof Player player && !player.getAbilities().instabuild) {
            ItemStackUtil.hurtAndBreak(stack, 2, attacker, EquipmentSlot.MAINHAND);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if(stack.has(RcgLibDataComponents.MAX_EAT) || stack.has(RcgLibDataComponents.EAT)){
            tooltipComponents.add(Component.translatable("tooltips.rcglib.repeat_eat", ItemStackUtil.getEat(stack), ItemStackUtil.getMaxEat(stack)).withStyle(ChatFormatting.BLUE));
        }
        if(ItemStackUtil.isEat(stack)){
            tooltipComponents.add(Component.translatable("tooltips.rcglib.eat", ItemStackUtil.getMaxEat(stack) - ItemStackUtil.getEat(stack), ItemStackUtil.getMaxEat(stack)).withStyle(ChatFormatting.WHITE));
        }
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

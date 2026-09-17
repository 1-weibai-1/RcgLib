package net.weibai.rcglib.blocks.itemblock;

import com.mojang.serialization.MapCodec;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.weibai.rcglib.init.RcgLibBlockEntityTypes;
import net.weibai.rcglib.network.NetWorkUtils;
import net.weibai.rcglib.network.to_server.PacketPlaceItem;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final MapCodec<ItemBlock> CODEC = simpleCodec(ItemBlock::new);
    protected static final VoxelShape CEILING_AABB = Block.box(5.0D, 14.0D, 5.0D, 11.0D, 16.0D, 11.0D);
    protected static final VoxelShape FLOOR_AABB = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 2.0D, 11.0D);
    protected static final VoxelShape NORTH_AABB = Block.box(5.0, 5.0, 14.0, 11.0, 11.0, 16.0);
    protected static final VoxelShape SOUTH_AABB = Block.box(5.0, 5.0, 0.0, 11.0, 11.0, 2.0);
    protected static final VoxelShape WEST_AABB = Block.box(14.0, 5.0, 5.0, 16.0, 11.0, 11.0);
    protected static final VoxelShape EAST_AABB = Block.box(0.0, 5.0, 5.0, 2.0, 11.0, 11.0);
    public static final DirectionProperty FACING = DirectionalBlock.FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public ItemBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP));
    }
    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level worldIn, BlockPos pos, Player player, BlockHitResult hit) {
        InteractionResult interactionresult = InteractionResult.PASS;

        ItemBlockEntity itemBlockEntity = (ItemBlockEntity) worldIn.getBlockEntity(pos);
        assert itemBlockEntity != null;
        itemBlockEntity.rotation++;
            if (itemBlockEntity.rotation >= 8) {
                itemBlockEntity.rotation = 0;
                itemBlockEntity.updateBlock();
            }
            itemBlockEntity.updateBlock();
        return interactionresult;
    }

    public static InteractionResult useOn(ItemBlock block, UseOnContext context) {
        return block.place(new BlockPlaceContext(context));
    }
    public InteractionResult place(BlockPlaceContext context) {
        if (!this.isEnabled(context.getLevel().enabledFeatures())) {
            return InteractionResult.FAIL;
        } else if (!context.canPlace()) {
            return InteractionResult.FAIL;
        } else {
            BlockState blockstate = this.getPlacementState(context);
            if (blockstate == null) {
                return InteractionResult.FAIL;
            } else if (!this.placeBlock(context, blockstate)) {
                return InteractionResult.FAIL;
            } else {
                BlockPos blockpos = context.getClickedPos();
                Level level = context.getLevel();
                Player player = context.getPlayer();
                ItemStack itemstack = context.getItemInHand();
                BlockState blockstate1 = level.getBlockState(blockpos);
                if (blockstate1.is(blockstate.getBlock())) {
                    blockstate1 = this.updateBlockStateFromTag(blockpos, level, itemstack, blockstate1);
                    this.updateCustomBlockEntityTag(blockpos, level, player, itemstack);
                    updateBlockEntityComponents(level, blockpos, player, itemstack);
                    blockstate1.getBlock().setPlacedBy(level, blockpos, blockstate1, player, itemstack);
                    if (player instanceof ServerPlayer serverPlayer) {
                        CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, blockpos, itemstack);
                    }
                }

                SoundType soundtype = blockstate1.getSoundType(level, blockpos, context.getPlayer());
                level.playSound(
                        player,
                        blockpos,
                        this.getPlaceSound(blockstate1, level, blockpos, context.getPlayer()),
                        SoundSource.BLOCKS,
                        (soundtype.getVolume() + 1.0F) / 2.0F,
                        soundtype.getPitch() * 0.8F
                );
                level.gameEvent(GameEvent.BLOCK_PLACE, blockpos, GameEvent.Context.of(player, blockstate1));
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
    }
    private static void updateBlockEntityComponents(Level level, BlockPos poa, @Nullable Player player, ItemStack stack) {
        ItemBlockEntity blockentity = (ItemBlockEntity)level.getBlockEntity(poa);
        assert player != null;
        if (blockentity != null) {
            // 只有客户端需要把主手物品同步给服务端；服务端已直接操作方块实体，不能再 sendToServer（会导致专用服务器崩溃）
            if (level.isClientSide) {
                NetWorkUtils.sendToServer(new PacketPlaceItem(poa, player.getMainHandItem().copy()));
            }
//            blockentity.applyComponentsFromItemStack(stack);
//            blockentity.setChanged();
        }
    }
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack) {
        assert player != null;
        if (level.isClientSide) {
            NetWorkUtils.sendToServer(new PacketPlaceItem(pos, player.getMainHandItem().copy()));
        }
        return updateCustomBlockEntityTag(level, player, pos, stack);
    }
    public boolean updateCustomBlockEntityTag(Level level, @Nullable Player player, BlockPos pos, ItemStack stack) {
        MinecraftServer minecraftserver = level.getServer();
        if (minecraftserver == null) {
            return false;
        } else {
            CustomData customdata = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
            if (!customdata.isEmpty()) {
                ItemBlockEntity blockentity = (ItemBlockEntity)level.getBlockEntity(pos);
                if (blockentity != null) {
                    if (player != null && (level.isClientSide || !blockentity.onlyOpCanSetNbt() || player.canUseGameMasterBlocks())) {
                        if (level.isClientSide) {
                            NetWorkUtils.sendToServer(new PacketPlaceItem(pos, player.getMainHandItem().copy()));
                        }
                        blockentity.setItem(0, player.getMainHandItem().copy());
                        return customdata.loadInto(blockentity, level.registryAccess());
                    }

                    return false;
                }
            }
            return false;
        }
    }
    private BlockState updateBlockStateFromTag(BlockPos pos, Level level, ItemStack stack, BlockState state) {
        BlockItemStateProperties blockitemstateproperties = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
        if (blockitemstateproperties.isEmpty()) {
            return state;
        } else {
            BlockState blockstate = blockitemstateproperties.apply(state);
            if (blockstate != state) {
                level.setBlock(pos, blockstate, 2);
            }

            return blockstate;
        }
    }
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState blockstate = this.getStateForPlacement(context);
        return blockstate != null && this.canPlace(context, blockstate) ? blockstate : null;
    }
    protected boolean canPlace(@NotNull BlockPlaceContext context, @NotNull BlockState state) {
        Player player = context.getPlayer();
        CollisionContext collisioncontext = player == null ? CollisionContext.empty() : CollisionContext.of(player);
        return (state.canSurvive(context.getLevel(), context.getClickedPos()))
                && context.getLevel().isUnobstructed(state, context.getClickedPos(), collisioncontext);
    }
    protected boolean placeBlock(@NotNull BlockPlaceContext context, BlockState state) {
        return context.getLevel().setBlock(context.getClickedPos(), state, 11);
    }
    protected SoundEvent getPlaceSound(@NotNull BlockState state, Level world, BlockPos pos, Player entity) {
        return state.getSoundType(world, pos, entity).getPlaceSound();
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }
    @Override
    public @NotNull BlockState updateShape(BlockState stateIn, @NotNull Direction facing, @NotNull BlockState facingState, LevelAccessor worldIn, BlockPos currentPos, BlockPos facingPos) {
        if (stateIn.getValue(WATERLOGGED)) {
            worldIn.scheduleTick(currentPos, Fluids.WATER, Fluids.WATER.getTickDelay(worldIn));
        }
        if (!stateIn.canSurvive(worldIn, currentPos)) {
            if (!(worldIn instanceof Level level) || !level.isClientSide) {
                worldIn.scheduleTick(currentPos, this, 1); // 延迟1tick执行
            }
        }
        return super.updateShape(stateIn, facing, facingState, worldIn, currentPos, facingPos);
    }
    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            if (!level.isClientSide) {
                level.destroyBlock(pos, true); // true表示会触发掉落
            }
        }
    }
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)){
            case EAST -> EAST_AABB;
            case WEST -> WEST_AABB;
            case SOUTH -> SOUTH_AABB;
            case NORTH -> NORTH_AABB;
            case DOWN -> CEILING_AABB;
            case UP -> FLOOR_AABB;
        };
    }


    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        BlockState supportState = level.getBlockState(supportPos);

        return super.canSurvive(state, level, pos)
                && supportState.isFaceSturdy(level, supportPos, facing);
    }


    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction direction = context.getClickedFace();
        FluidState fluidstate = context.getLevel().getFluidState(context.getClickedPos());
        return this.defaultBlockState().setValue(FACING, direction).setValue(WATERLOGGED, fluidstate.getType() == Fluids.WATER);
    }
    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    @Override
    public float getShadeBrightness(BlockState state, BlockGetter worldIn, BlockPos pos) {
        return 1.0F;
    }
    @Override
    public void onRemove(BlockState state, Level worldIn, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            BlockEntity tileentity = worldIn.getBlockEntity(pos);
            if (tileentity instanceof ItemBlockEntity itemBlockEntity) {
                if (!worldIn.isClientSide && !worldIn.restoringBlockSnapshots) {
                    itemBlockEntity.dropItemStack();
                }
                worldIn.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, worldIn, pos, newState, isMoving);
        }
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, WATERLOGGED);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return RcgLibBlockEntityTypes.ITEM_BLOCK_ENTITY.get().create(pos, state);
    }
    @Override
    public boolean addLandingEffects(BlockState state1, ServerLevel worldserver, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
        return true;
    }
    @Override
    public boolean addRunningEffects(BlockState state, Level world, BlockPos pos, Entity entity) {
        return true;
    }
}

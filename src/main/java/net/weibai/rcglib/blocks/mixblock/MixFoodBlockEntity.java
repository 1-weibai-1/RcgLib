package net.weibai.rcglib.blocks.mixblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.weibai.rcglib.init.RcgLibBlockEntityTypes;

public class MixFoodBlockEntity extends BlockEntity {
    public final ItemStackHandler items = new ItemStackHandler(4){
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            return 1;
        }
    };

    public MixFoodBlockEntity(BlockPos pos, BlockState blockState) {
        super(RcgLibBlockEntityTypes.MIX_BLOCK_ENTITY.get(), pos, blockState);
    }
    public void dropItemStack() {
        SimpleContainer inventory = new SimpleContainer(items.getSlots());
        for (int i = 0; i < items.getSlots(); i++) {
            inventory.setItem(i, items.getStackInSlot(i));
        }
        if (this.level != null) {
            Containers.dropContents(this.level, this.worldPosition, inventory);
        }
    }

    public void setItem(int slot, ItemStack stack) {
        this.items.setStackInSlot(slot, stack.copy());
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }
    public boolean addItem(ItemStack stack){
        for (int i = 0; i <  this.items.getSlots(); i++) {
            ItemStack stackInSlot =  this.items.getStackInSlot(i);
            if (stackInSlot.isEmpty()){
                this.items.setStackInSlot(i,stack);
                updateBlock();
                return true;
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            items.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Inventory", items.serializeNBT(registries));
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        this.loadAdditional(pkt.getTag(), lookupProvider);
    }


    public void updateBlock() {
        Level world = this.getLevel();
        BlockPos pos = this.getBlockPos();
        BlockState state ;
        if (world != null) {
            state = world.getBlockState(pos);
            world.sendBlockUpdated(pos, state, state, 3);
        }
        this.setChanged();
    }

}

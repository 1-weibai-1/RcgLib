package net.weibai.rcglib.blocks.itemblock;

import lombok.Getter;
import lombok.Setter;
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

@Getter
@Setter
public class ItemBlockEntity extends BlockEntity{
    public final ItemStackHandler items = new ItemStackHandler(1);
    public int rotation = 0;

    public ItemBlockEntity(BlockPos pos, BlockState blockState) {
        super(RcgLibBlockEntityTypes.ITEM_BLOCK_ENTITY.get(), pos, blockState);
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
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", items.serializeNBT(registries));
        tag.putInt("Rotation", rotation);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            items.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        if(tag.contains("Rotation")){
            rotation = tag.getInt("Rotation");
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("Inventory", items.serializeNBT(registries));
        tag.putInt("Rotation", rotation);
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

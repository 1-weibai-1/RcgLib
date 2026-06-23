package net.weibai.rcglib.api.block;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public interface IPileBlock {
    Item asItem();
    Block asBlock();
    IntegerProperty getPileCountProperty();
}

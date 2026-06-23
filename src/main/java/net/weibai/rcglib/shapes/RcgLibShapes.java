package net.weibai.rcglib.shapes;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class RcgLibShapes {
    public static VoxelShape box(double x1, double y1, double z1, double width, double height, double depth) {
        return Block.box(x1, y1, z1, x1+width, y1+height, z1+depth);
    }
    public static VoxelShape rotateBox(double x, double y, double z, double width, double height, double depth, Direction facing) {
        return switch (facing) {
            case NORTH -> box(x, y, z, width, height, depth);
            case EAST -> box(16 - z - depth, y, x, depth, height, width);
            case SOUTH -> box(16 - x - width, y, 16 - z - depth, width, height, depth);
            case WEST -> box(z, y, 16 - x - width, depth, height, width);
            default -> box(x, y, z, width, height, depth);
        };
    }
    public static VoxelShape axleBox(double x1, double y1, double z1, double dia){
        double radius = dia/2;
        double x = x1 - radius;
        double y = y1 - radius;
        double z = z1 - radius;
        return Block.box(x, y, z, x+dia, y+dia, z+dia);
    }
}
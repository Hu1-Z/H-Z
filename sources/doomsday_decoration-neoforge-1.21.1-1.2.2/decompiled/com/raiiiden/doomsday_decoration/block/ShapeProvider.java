package com.raiiiden.doomsday_decoration.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;

@FunctionalInterface
public interface ShapeProvider {
   VoxelShape get(Direction var1);
}

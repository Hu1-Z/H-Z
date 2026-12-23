package com.concorddeco.block;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class BuildingShapes {
   private BuildingShapes() {
   }

   static Map<Direction, VoxelShape> byFacing(AABB... north) {
      Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

      for (Direction facing : Plane.HORIZONTAL) {
         VoxelShape shape = Shapes.empty();

         for (AABB box : north) {
            AABB turned = box;
            int turns = (facing.get2DDataValue() + 2) % 4;

            for (int i = 0; i < turns; i++) {
               turned = new AABB(16.0 - turned.maxZ, turned.minY, turned.minX, 16.0 - turned.minZ, turned.maxY, turned.maxX);
            }

            shape = Shapes.joinUnoptimized(
               shape,
               Shapes.box(turned.minX / 16.0, turned.minY / 16.0, turned.minZ / 16.0, turned.maxX / 16.0, turned.maxY / 16.0, turned.maxZ / 16.0),
               BooleanOp.OR
            );
         }

         shapes.put(facing, shape.optimize());
      }

      return shapes;
   }
}

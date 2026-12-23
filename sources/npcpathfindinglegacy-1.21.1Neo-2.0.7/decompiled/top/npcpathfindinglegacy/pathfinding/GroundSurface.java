package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class GroundSurface {
   private GroundSurface() {
   }

   public static double snowHeight(Level level, BlockPos pos) {
      if (!level.hasChunkAt(pos)) {
         return -1.0;
      }

      BlockState state = level.getBlockState(pos);
      if (!state.is(Blocks.SNOW)) {
         return -1.0;
      }

      VoxelShape shape = state.getCollisionShape(level, pos);
      return shape.isEmpty() ? 0.0 : shape.max(Axis.Y);
   }

   public static double bodyY(Level level, BlockPos pos) {
      return pos.getY() + Math.max(0.0, snowHeight(level, pos));
   }

   public static Vec3 center(Level level, BlockPos pos) {
      return new Vec3(pos.getX() + 0.5, bodyY(level, pos), pos.getZ() + 0.5);
   }
}

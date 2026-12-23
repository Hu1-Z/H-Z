package tailorworks.betterbloodoverlay_1_20_1;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

final class SurfaceGeometry {
   private SurfaceGeometry() {
   }

   static boolean isOnSolidFace(BlockGetter level, BlockPos pos, Vec3 hit, Direction face) {
      BlockState state = level.getBlockState(pos);
      VoxelShape shape = state.getShape(level, pos);
      if (shape.isEmpty()) {
         return false;
      }

      double rx = hit.x - pos.getX() - face.getStepX() * 0.02;
      double ry = hit.y - pos.getY() - face.getStepY() * 0.02;
      double rz = hit.z - pos.getZ() - face.getStepZ() * 0.02;
      AABB probe = new AABB(rx - 0.03, ry - 0.03, rz - 0.03, rx + 0.03, ry + 0.03, rz + 0.03);
      return Shapes.joinIsNotEmpty(shape, Shapes.create(probe), BooleanOp.AND);
   }
}

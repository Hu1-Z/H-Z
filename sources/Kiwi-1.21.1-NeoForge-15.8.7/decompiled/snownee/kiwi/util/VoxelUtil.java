package snownee.kiwi.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.UnaryOperator;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import snownee.kiwi.Kiwi;

public final class VoxelUtil {
   private static final Vec3 fromOrigin = new Vec3(-0.5, -0.5, -0.5);

   public static void print(double x1, double y1, double z1, double x2, double y2, double z2) {
      Kiwi.LOGGER
         .info(
            "box({}, {}, {}, {}, {}, {}),",
            new Object[]{Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2)}
         );
   }

   public static void printSimplified(String name, VoxelShape shape) {
      Kiwi.LOGGER.info("Simplified: {}", name);

      for (AABB box : shape.optimize().toAabbs()) {
         print(box.minX * 16.0, box.minY * 16.0, box.minZ * 16.0, box.maxX * 16.0, box.maxY * 16.0, box.maxZ * 16.0);
      }
   }

   public static AABB rotate(AABB box, Direction side) {
      return switch (side) {
         case DOWN -> box;
         case UP -> new AABB(box.minX, -box.minY, -box.minZ, box.maxX, -box.maxY, -box.maxZ);
         case NORTH -> new AABB(box.minX, -box.minZ, box.minY, box.maxX, -box.maxZ, box.maxY);
         case SOUTH -> new AABB(-box.minX, -box.minZ, -box.minY, -box.maxX, -box.maxZ, -box.maxY);
         case WEST -> new AABB(box.minY, -box.minZ, -box.minX, box.maxY, -box.maxZ, -box.maxX);
         case EAST -> new AABB(-box.minY, -box.minZ, box.minX, -box.maxY, -box.maxZ, box.maxX);
         default -> throw new MatchException(null, null);
      };
   }

   public static AABB rotate(AABB box, Rotation rotation) {
      return switch (rotation) {
         case NONE -> box;
         case CLOCKWISE_90 -> new AABB(-box.minZ, box.minY, box.minX, -box.maxZ, box.maxY, box.maxX);
         case CLOCKWISE_180 -> new AABB(-box.minX, box.minY, -box.minZ, -box.maxX, box.maxY, -box.maxZ);
         case COUNTERCLOCKWISE_90 -> new AABB(box.minZ, box.minY, -box.minX, box.maxZ, box.maxY, -box.maxX);
         default -> throw new MatchException(null, null);
      };
   }

   public static AABB rotateHorizontal(AABB box, Direction side) {
      return switch (side) {
         case NORTH -> rotate(box, Rotation.NONE);
         case SOUTH -> rotate(box, Rotation.CLOCKWISE_180);
         case WEST -> rotate(box, Rotation.COUNTERCLOCKWISE_90);
         case EAST -> rotate(box, Rotation.CLOCKWISE_90);
         default -> box;
      };
   }

   public static VoxelShape rotate(VoxelShape shape, Direction side) {
      return rotate(shape, side, VoxelUtil::rotate);
   }

   public static VoxelShape rotate(VoxelShape shape, Rotation rotation) {
      return rotate(shape, rotation, VoxelUtil::rotate);
   }

   public static VoxelShape rotateHorizontal(VoxelShape shape, Direction side) {
      return rotate(shape, side, VoxelUtil::rotateHorizontal);
   }

   public static VoxelShape rotate(VoxelShape shape, UnaryOperator<AABB> rotateFunction) {
      List<VoxelShape> rotatedPieces = new ArrayList<>();

      for (AABB sourceBoundingBox : shape.toAabbs()) {
         rotatedPieces.add(
            Shapes.create(
               rotateFunction.apply(sourceBoundingBox.move(fromOrigin.x, fromOrigin.y, fromOrigin.z)).move(-fromOrigin.x, -fromOrigin.z, -fromOrigin.z)
            )
         );
      }

      return combine(rotatedPieces);
   }

   public static <DATA> VoxelShape rotate(VoxelShape shape, DATA data, BiFunction<AABB, DATA, AABB> rotateFunction) {
      List<VoxelShape> rotatedPieces = new ArrayList<>();

      for (AABB sourceBoundingBox : shape.toAabbs()) {
         rotatedPieces.add(
            Shapes.create(
               rotateFunction.apply(sourceBoundingBox.move(fromOrigin.x, fromOrigin.y, fromOrigin.z), data).move(-fromOrigin.x, -fromOrigin.z, -fromOrigin.z)
            )
         );
      }

      return combine(rotatedPieces);
   }

   public static VoxelShape combine(VoxelShape... shapes) {
      return batchCombine(Shapes.empty(), BooleanOp.OR, true, shapes);
   }

   public static VoxelShape combine(Collection<VoxelShape> shapes) {
      return batchCombine(Shapes.empty(), BooleanOp.OR, true, shapes);
   }

   public static VoxelShape exclude(VoxelShape... shapes) {
      return batchCombine(Shapes.block(), BooleanOp.ONLY_FIRST, true, shapes);
   }

   public static VoxelShape batchCombine(VoxelShape initial, BooleanOp function, boolean simplify, Collection<VoxelShape> shapes) {
      VoxelShape combinedShape = initial;

      for (VoxelShape shape : shapes) {
         combinedShape = Shapes.joinUnoptimized(combinedShape, shape, function);
      }

      return simplify ? combinedShape.optimize() : combinedShape;
   }

   public static VoxelShape batchCombine(VoxelShape initial, BooleanOp function, boolean simplify, VoxelShape... shapes) {
      VoxelShape combinedShape = initial;

      for (VoxelShape shape : shapes) {
         combinedShape = Shapes.joinUnoptimized(combinedShape, shape, function);
      }

      return simplify ? combinedShape.optimize() : combinedShape;
   }

   public static void setShape(VoxelShape shape, VoxelShape[] dest, boolean verticalAxis) {
      setShape(shape, dest, verticalAxis, false);
   }

   public static void setShape(VoxelShape shape, VoxelShape[] dest, boolean verticalAxis, boolean invert) {
      for (Direction side : verticalAxis ? KUtil.DIRECTIONS : Plane.HORIZONTAL) {
         dest[verticalAxis ? side.ordinal() : side.ordinal() - 2] = verticalAxis
            ? rotate(shape, invert ? side.getOpposite() : side)
            : rotateHorizontal(shape, side);
      }
   }

   public static void setShape(VoxelShape shape, VoxelShape[] dest) {
      setShape(shape, dest, false, false);
   }

   public static boolean isIsotropicHorizontally(VoxelShape shape) {
      if (!shape.isEmpty() && shape != Shapes.block()) {
         VoxelShape rotated = rotateHorizontal(shape, Direction.EAST);
         return !Shapes.joinIsNotEmpty(shape, rotated, BooleanOp.ONLY_FIRST);
      } else {
         return true;
      }
   }
}

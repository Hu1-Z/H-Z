package fi.dy.masa.malilib.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class PositionUtils {
   public static final Direction[] ALL_DIRECTIONS = new Direction[]{
      Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST
   };
   public static final Direction[] HORIZONTAL_DIRECTIONS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
   public static final Direction[] VERTICAL_DIRECTIONS = new Direction[]{Direction.DOWN, Direction.UP};

   public static Vec3 modifyValue(PositionUtils.CoordinateType type, Vec3 valueIn, double amount) {
      switch (type) {
         case X:
            return new Vec3(valueIn.x + amount, valueIn.y, valueIn.z);
         case Y:
            return new Vec3(valueIn.x, valueIn.y + amount, valueIn.z);
         case Z:
            return new Vec3(valueIn.x, valueIn.y, valueIn.z + amount);
         default:
            return valueIn;
      }
   }

   public static BlockPos modifyValue(PositionUtils.CoordinateType type, BlockPos valueIn, int amount) {
      switch (type) {
         case X:
            return BlockPos.containing(valueIn.getX() + amount, valueIn.getY(), valueIn.getZ());
         case Y:
            return BlockPos.containing(valueIn.getX(), valueIn.getY() + amount, valueIn.getZ());
         case Z:
            return BlockPos.containing(valueIn.getX(), valueIn.getY(), valueIn.getZ() + amount);
         default:
            return valueIn;
      }
   }

   public static Vec3 setValue(PositionUtils.CoordinateType type, Vec3 valueIn, double newValue) {
      switch (type) {
         case X:
            return new Vec3(newValue, valueIn.y, valueIn.z);
         case Y:
            return new Vec3(valueIn.x, newValue, valueIn.z);
         case Z:
            return new Vec3(valueIn.x, valueIn.y, newValue);
         default:
            return valueIn;
      }
   }

   public static BlockPos setValue(PositionUtils.CoordinateType type, BlockPos valueIn, int newValue) {
      switch (type) {
         case X:
            return BlockPos.containing(newValue, valueIn.getY(), valueIn.getZ());
         case Y:
            return BlockPos.containing(valueIn.getX(), newValue, valueIn.getZ());
         case Z:
            return BlockPos.containing(valueIn.getX(), valueIn.getY(), newValue);
         default:
            return valueIn;
      }
   }

   public static BlockPos getEntityBlockPos(Entity entity) {
      return BlockPos.containing(Math.floor(entity.getX()), Math.floor(entity.getY()), Math.floor(entity.getZ()));
   }

   public static Direction getClosestLookingDirection(Entity entity) {
      return getClosestLookingDirection(entity, 60.0F);
   }

   public static Direction getClosestLookingDirection(Entity entity, float verticalThreshold) {
      if (entity.getXRot() >= verticalThreshold) {
         return Direction.DOWN;
      } else {
         return entity.getYRot() <= -verticalThreshold ? Direction.UP : entity.getDirection();
      }
   }

   public static BlockPos getPositionInfrontOfEntity(Entity entity) {
      return getPositionInfrontOfEntity(entity, 60.0F);
   }

   public static BlockPos getPositionInfrontOfEntity(Entity entity, float verticalThreshold) {
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      double w = entity.getBbWidth();
      BlockPos pos = BlockPos.containing(x, y, z);
      if (entity.getXRot() >= verticalThreshold) {
         return pos.below(1);
      }

      if (entity.getXRot() <= -verticalThreshold) {
         return BlockPos.containing(x, Math.ceil(entity.getBoundingBox().maxY), z);
      }

      y = Math.floor(y + entity.getEyeHeight());
      switch (entity.getDirection()) {
         case EAST:
            return BlockPos.containing((int)Math.ceil(x + w / 2.0), (int)y, (int)Math.floor(z));
         case WEST:
            return BlockPos.containing((int)Math.floor(x - w / 2.0) - 1, (int)y, (int)Math.floor(z));
         case SOUTH:
            return BlockPos.containing((int)Math.floor(x), (int)y, (int)Math.ceil(z + w / 2.0));
         case NORTH:
            return BlockPos.containing((int)Math.floor(x), (int)y, (int)Math.floor(z - w / 2.0) - 1);
         default:
            return pos;
      }
   }

   public static Vec3 getHitVecCenter(BlockPos basePos, Direction facing) {
      int x = basePos.getX();
      int y = basePos.getY();
      int z = basePos.getZ();
      switch (facing) {
         case EAST:
            return new Vec3(x + 1, y + 0.5, z + 1);
         case WEST:
            return new Vec3(x, y + 0.5, z);
         case SOUTH:
            return new Vec3(x + 0.5, y + 0.5, z + 1);
         case NORTH:
            return new Vec3(x + 0.5, y + 0.5, z);
         case UP:
            return new Vec3(x + 0.5, y + 1, z + 0.5);
         case DOWN:
            return new Vec3(x + 0.5, y, z + 0.5);
         default:
            return new Vec3(x, y, z);
      }
   }

   public static PositionUtils.HitPart getHitPart(Direction originalSide, Direction playerFacingH, BlockPos pos, Vec3 hitVec) {
      Vec3 positions = getHitPartPositions(originalSide, playerFacingH, pos, hitVec);
      double posH = positions.x;
      double posV = positions.y;
      double offH = Math.abs(posH - 0.5);
      double offV = Math.abs(posV - 0.5);
      if (!(offH > 0.25) && !(offV > 0.25)) {
         return PositionUtils.HitPart.CENTER;
      } else if (offH > offV) {
         return posH < 0.5 ? PositionUtils.HitPart.LEFT : PositionUtils.HitPart.RIGHT;
      } else {
         return posV < 0.5 ? PositionUtils.HitPart.BOTTOM : PositionUtils.HitPart.TOP;
      }
   }

   private static Vec3 getHitPartPositions(Direction originalSide, Direction playerFacingH, BlockPos pos, Vec3 hitVec) {
      double x = hitVec.x - pos.getX();
      double y = hitVec.y - pos.getY();
      double z = hitVec.z - pos.getZ();
      double posH = 0.0;
      double posV = 0.0;
      switch (originalSide) {
         case EAST:
         case WEST:
            posH = originalSide.getAxisDirection() == AxisDirection.NEGATIVE ? z : 1.0 - z;
            posV = y;
            break;
         case SOUTH:
         case NORTH:
            posH = originalSide.getAxisDirection() == AxisDirection.POSITIVE ? x : 1.0 - x;
            posV = y;
            break;
         case UP:
         case DOWN:
            switch (playerFacingH) {
               case EAST:
                  posH = z;
                  posV = x;
                  break;
               case WEST:
                  posH = 1.0 - z;
                  posV = 1.0 - x;
                  break;
               case SOUTH:
                  posH = 1.0 - x;
                  posV = z;
                  break;
               case NORTH:
                  posH = x;
                  posV = 1.0 - z;
            }

            if (originalSide == Direction.DOWN) {
               posV = 1.0 - posV;
            }
      }

      return new Vec3(posH, posV, 0.0);
   }

   public static Direction getTargetedDirection(Direction side, Direction playerFacingH, BlockPos pos, Vec3 hitVec) {
      Vec3 positions = getHitPartPositions(side, playerFacingH, pos, hitVec);
      double posH = positions.x;
      double posV = positions.y;
      double offH = Math.abs(posH - 0.5);
      double offV = Math.abs(posV - 0.5);
      if (!(offH > 0.25) && !(offV > 0.25)) {
         return side;
      }

      if (side.getAxis() == Axis.Y) {
         if (offH > offV) {
            return posH < 0.5 ? playerFacingH.getCounterClockWise() : playerFacingH.getClockWise();
         } else if (side == Direction.DOWN) {
            return posV > 0.5 ? playerFacingH.getOpposite() : playerFacingH;
         } else {
            return posV < 0.5 ? playerFacingH.getOpposite() : playerFacingH;
         }
      } else if (offH > offV) {
         return posH < 0.5 ? side.getClockWise() : side.getCounterClockWise();
      } else {
         return posV < 0.5 ? Direction.DOWN : Direction.UP;
      }
   }

   public enum CoordinateType {
      X,
      Y,
      Z;
   }

   public enum HitPart {
      CENTER,
      LEFT,
      RIGHT,
      BOTTOM,
      TOP;
   }
}

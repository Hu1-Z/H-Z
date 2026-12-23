package com.yuushya.entity;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ChairEntityUtils {
   public static boolean isLivingEntitySittingOnPos(LevelAccessor world, BlockPos pos) {
      return isLivingEntitySittingOnPos(world, pos.getX(), pos.getY(), pos.getZ());
   }

   public static boolean isLivingEntitySittingOnPos(LevelAccessor world, double posX, double posY, double posZ) {
      List<ChairEntity> list = world.getEntitiesOfClass(
         ChairEntity.class, new AABB(posX + 0.0625, posY, posZ + 0.0625, posX + 0.9375, posY + 1.5, posZ + 0.9375)
      );
      return list.size() != 0;
   }

   @Nullable
   public static ChairEntity sitToChair(LivingEntity entity, Vec3 pos, boolean sendMessage) {
      return sitToChair(entity, pos.x(), pos.y(), pos.z(), sendMessage);
   }

   public static ChairEntity sitToChair(LivingEntity entity, double x, double y, double z, boolean sendMessage) {
      if (!entity.isAlive()) {
         return null;
      }

      if (isLivingEntitySittingOnPos(entity.level(), x, y, z)) {
         if (sendMessage && entity instanceof Player) {
         }

         return null;
      } else {
         ChairEntity chair = new ChairEntity(entity.level(), x, y, z);
         entity.level().addFreshEntity(chair);
         if (entity.isPassenger()) {
            entity.stopRiding();
         }

         entity.startRiding(chair);
         return chair;
      }
   }

   public static ChairEntity sitToChair(LivingEntity entity) {
      return sitToChair(entity, entity.position(), true);
   }

   public static boolean isValidityLocation(LevelAccessor world, Vec3 pos, Pose passengersPose) {
      return isValidityLocation(world, new BlockPos((int)Math.floor(pos.x()), (int)Math.floor(pos.y() - 0.03), (int)Math.floor(pos.z())), passengersPose);
   }

   public static boolean isValidityLocation(LevelAccessor world, BlockPos pos, Pose passengersPose) {
      return !(world.getBlockState(pos).getBlock() instanceof AirBlock) && (passengersPose.equals(Pose.STANDING) || passengersPose.equals(Pose.CROUCHING));
   }

   public static boolean isValidityLocation(LivingEntity entity) {
      return entity.onGround() && isValidityLocation(entity.level(), entity.position(), entity.getPose());
   }

   public static InteractionResult use(Vec3 sitPos, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!level.isClientSide) {
         Direction facing = state.hasProperty(BlockStateProperties.FACING)
            ? (Direction)state.getValue(BlockStateProperties.FACING)
            : (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH);
         ChairEntityUtils.RotatePos.RotateAngle ra = ChairEntityUtils.RotatePos.RotateAngle.get(facing.get2DDataValue() - Direction.NORTH.get2DDataValue() & 3);
         double[] rotate = ChairEntityUtils.RotatePos.rotate(sitPos.z(), sitPos.x(), 0.5, ra);
         if (!isLivingEntitySittingOnPos(level, pos)) {
            sitToChair(player, pos.getX() + rotate[0], pos.getY() + sitPos.y(), pos.getZ() + rotate[1], false);
            return InteractionResult.SUCCESS;
         } else {
            return InteractionResult.FAIL;
         }
      } else {
         return InteractionResult.PASS;
      }
   }

   public static class RotatePos {
      public static double[] rotate(double x, double z, double center, ChairEntityUtils.RotatePos.RotateAngle rotate) {
         double[] ret = new double[2];
         double lx = x - center;
         double lz = z - center;
         switch (rotate) {
            case R0:
               ret[0] = lx;
               ret[1] = lz;
               break;
            case R90:
               ret[0] = -lz;
               ret[1] = lx;
               break;
            case R180:
               ret[0] = -lx;
               ret[1] = -lz;
               break;
            case R270:
               ret[0] = lz;
               ret[1] = -lx;
         }

         ret[0] += center;
         ret[1] += center;
         return ret;
      }

      public static float[] rotate(float x, float z, float center, ChairEntityUtils.RotatePos.RotateAngle rotate) {
         float[] ret = new float[2];
         float lx = x - center;
         float lz = z - center;
         switch (rotate) {
            case R0:
               ret[0] = lx;
               ret[1] = lz;
               break;
            case R90:
               ret[0] = -lz;
               ret[1] = lx;
               break;
            case R180:
               ret[0] = -lx;
               ret[1] = -lz;
               break;
            case R270:
               ret[0] = lz;
               ret[1] = -lx;
         }

         ret[0] += center;
         ret[1] += center;
         return ret;
      }

      public static int[] rotate(int x, int z, int center, ChairEntityUtils.RotatePos.RotateAngle rotate) {
         int[] ret = new int[2];
         int lx = x - center;
         int lz = z - center;
         switch (rotate) {
            case R0:
               ret[0] = lx;
               ret[1] = lz;
               break;
            case R90:
               ret[0] = -lz;
               ret[1] = lx;
               break;
            case R180:
               ret[0] = -lx;
               ret[1] = -lz;
               break;
            case R270:
               ret[0] = lz;
               ret[1] = -lx;
         }

         ret[0] += center;
         ret[1] += center;
         return ret;
      }

      public enum RotateAngle {
         R0(0),
         R90(1),
         R180(2),
         R270(3);

         public final int id;

         RotateAngle(int id) {
            this.id = id;
         }

         public static ChairEntityUtils.RotatePos.RotateAngle get(int id) {
            return switch (id) {
               case 1 -> R90;
               case 2 -> R180;
               case 3 -> R270;
               default -> R0;
            };
         }
      }
   }
}

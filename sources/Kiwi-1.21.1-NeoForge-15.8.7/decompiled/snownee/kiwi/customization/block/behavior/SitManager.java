package snownee.kiwi.customization.block.behavior;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Leashable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.LeadItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import snownee.kiwi.customization.CustomFeatureTags;
import snownee.kiwi.customization.block.KBlockSettings;
import snownee.kiwi.customization.block.KBlockUtils;
import snownee.kiwi.customization.block.component.KBlockComponent;
import snownee.kiwi.mixin.customization.sit.EntityAccess;

public class SitManager {
   public static final Component ENTITY_NAME = Component.literal("Seat from Kiwi");

   public static void tick(BlockDisplay display) {
      if (display.tickCount >= 7) {
         if (!display.isVehicle()) {
            display.discard();
         }

         BlockPos pos = BlockPos.containing(display.getX(), display.getY(), display.getZ());
         BlockState blockState = display.level().getBlockState(pos);
         if (!blockState.is(display.getBlockState().getBlock())) {
            display.discard();
         }
      }
   }

   public static boolean sit(Player player, BlockHitResult hitResult) {
      if (!KSitCommonConfig.requireEmptyHand || player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty()) {
         if (!KSitCommonConfig.allowClickBlockBottomToSit && hitResult.getDirection() == Direction.DOWN) {
            return false;
         }

         if (player.isSecondaryUseActive()) {
            return false;
         }

         Level level = player.level();
         BlockPos pos = hitResult.getBlockPos();
         BlockState blockState = level.getBlockState(pos);
         if (!blockState.is(CustomFeatureTags.SITTABLE)) {
            return false;
         }

         Block block = blockState.getBlock();
         if (block instanceof BedBlock) {
            if ((Boolean)blockState.getValue(BedBlock.OCCUPIED) || !BedBlock.canSetSpawn(level)) {
               return false;
            }

            Direction direction = (Direction)blockState.getValue(BedBlock.FACING);
            if (player instanceof ServerPlayer serverPlayer && serverPlayer.bedInRange(pos, direction)) {
               return false;
            }
         } else if (player.getEyePosition().distanceToSqr(hitResult.getLocation())
            > Mth.square(player.getAttributeValue(Attributes.BLOCK_INTERACTION_RANGE) * KSitCommonConfig.sitActionReachDistanceRatio)) {
            return false;
         }

         if (!player.getMainHandItem().isEmpty() && player.getMainHandItem().is(block.asItem())) {
            return false;
         }

         if (!KSitCommonConfig.sitOnStairs && block instanceof StairBlock) {
            return false;
         }

         if (!KSitCommonConfig.sitOnSlab && block instanceof SlabBlock) {
            return false;
         }

         if (!KSitCommonConfig.sitOnCarpet && block instanceof CarpetBlock) {
            return false;
         }

         if (!KSitCommonConfig.sitOnBed && block instanceof BedBlock) {
            return false;
         }

         if (!level.getEntities(EntityType.BLOCK_DISPLAY, new AABB(pos).expandTowards(0.0, 1.0, 0.0), SitManager::isSeatEntity).isEmpty()) {
            return false;
         }

         if (!level.isClientSide) {
            VoxelShape shape = blockState.getShape(level, pos, CollisionContext.of(player));
            Vec3 seatPos = null;
            Direction facing = guessBlockFacing(blockState, player);
            if (!shape.isEmpty()) {
               AABB bounds = shape.bounds();
               double x = (bounds.minX + bounds.maxX) / 2.0;
               double y = bounds.maxX + 0.1;
               double z = (bounds.minZ + bounds.maxZ) / 2.0;
               if (facing != null) {
                  x += facing.getStepX() * 0.1;
                  z += facing.getStepZ() * 0.1;
               }

               Vec3 traceStart = new Vec3(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
               Vec3 traceEnd = traceStart.add(0.0, -2.0, 0.0);
               BlockHitResult hit = shape.clip(traceStart, traceEnd, pos);
               if (hit != null && hit.getType() == Type.BLOCK) {
                  seatPos = hit.getLocation();
               }
            }

            if (seatPos == null) {
               seatPos = Vec3.atCenterOf(pos);
            }

            double clampedY = Mth.clamp(seatPos.y, pos.getY(), pos.getY() + 0.999);
            seatPos = new Vec3(seatPos.x, clampedY, seatPos.z);
            AABB safeAabb = player.getDimensions(Pose.SITTING).makeBoundingBox(seatPos);
            safeAabb = new AABB(safeAabb.minX, safeAabb.minY + safeAabb.getYsize() * 0.5, safeAabb.minZ, safeAabb.maxX, safeAabb.maxY, safeAabb.maxZ);
            if (!level.noCollision(safeAabb)) {
               return false;
            }

            BlockDisplay display = new BlockDisplay(EntityType.BLOCK_DISPLAY, level);
            display.setCustomName(ENTITY_NAME);
            display.setBlockState(blockState);
            if (facing == null) {
               display.setYRot(player.getYRot());
            } else {
               float yRot = facing.toYRot();
               display.setYRot(yRot);
               display.setNoGravity(true);
            }

            display.setPos(seatPos);
            Entity rider = player;
            if (KSitCommonConfig.makeLeashedMobSit) {
               List<Leashable> list = LeadItem.leashableInArea(level, player.blockPosition(), leashablex -> leashablex.getLeashHolder() == player);
               double dist = Double.MAX_VALUE;

               for (Leashable leashable : list) {
                  if (leashable instanceof Mob mob && !mob.isNoAi() && ((EntityAccess)mob).callCanRide(display)) {
                     double d = mob.distanceToSqr(player);
                     if (rider == player || d < dist) {
                        rider = mob;
                        dist = d;
                     }
                  }
               }
            }

            if (level.addFreshEntity(display)) {
               rider.setYRot(display.getYRot());
               rider.startRiding(display, true);
               if (rider != player) {
                  ((Leashable)rider).dropLeash(true, true);
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Nullable
   public static Direction guessBlockFacing(BlockState blockState, @Nullable Player player) {
      if (blockState.is(BlockTags.BEDS)) {
         return null;
      }

      KBlockSettings settings = KBlockSettings.of(blockState.getBlock());
      if (settings != null) {
         for (KBlockComponent component : settings.components.values()) {
            Direction facing = component.getHorizontalFacing(blockState);
            if (facing != null) {
               return facing;
            }
         }
      }

      boolean oppose = false;

      try {
         String shape = KBlockUtils.getValueString(blockState, "shape");
         if (!"straight".equals(shape)) {
            return null;
         }

         oppose = blockState.getBlock() instanceof StairBlock;
      } catch (Throwable var6) {
      }

      if (blockState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
         Direction direction = (Direction)blockState.getValue(BlockStateProperties.HORIZONTAL_FACING);
         return oppose ? direction.getOpposite() : direction;
      }

      if (player != null && blockState.hasProperty(BlockStateProperties.HORIZONTAL_AXIS)) {
         Axis axis = (Axis)blockState.getValue(BlockStateProperties.HORIZONTAL_AXIS);
         Direction direction = player.getDirection();
         if (axis.test(direction)) {
            return direction;
         }
      }

      return null;
   }

   public static boolean isSeatEntity(@Nullable Entity entity) {
      if (entity != null && entity.getType() == EntityType.BLOCK_DISPLAY) {
         Component customName = entity.getCustomName();
         return customName != null && Objects.equals(customName.getString(), ENTITY_NAME.getString());
      } else {
         return false;
      }
   }

   public static void clampRotation(Player player, Entity seat) {
      if (seat.isNoGravity()) {
         float seatRot = Mth.wrapDegrees(seat.getYRot());
         float f = Mth.wrapDegrees(player.getYRot() - seatRot);
         float f1 = Mth.clamp(f, -105.0F, 105.0F);
         player.yRotO += f1 - f;
         player.setYRot(player.getYRot() + f1 - f);
         player.setYHeadRot(player.getYRot());
         player.setYBodyRot(seatRot);
         f = Mth.wrapDegrees(player.getXRot());
         f1 = Math.max(f, -45.0F);
         player.setXRot(f1);
      }
   }

   public static Vec3 dismount(Entity display, LivingEntity passenger) {
      Direction direction;
      if (display.isNoGravity()) {
         direction = display.getDirection();
      } else {
         direction = passenger.getDirection();
      }

      BlockPos pos = BlockPos.containing(display.getX(), display.getY(), display.getZ());
      Optional<Vec3> vec3 = BedBlock.findStandUpPosition(passenger.getType(), passenger.level(), pos, direction, passenger.getYRot());
      return vec3.orElseGet(() -> Vec3.atBottomCenterOf(pos.above()));
   }
}

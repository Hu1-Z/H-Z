package com.cookiecraftmods.mdm.block;

import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class SeatBlock {
   private static final String SEAT_TAG = "mdm:seat";
   private static final double DEFAULT_SEAT_HEIGHT = 0.625;
   private static final double RIDER_HEIGHT_CORRECTION = 2.3125;
   private static final Map<ResourceLocation, Double> SEAT_HEIGHTS = new HashMap<>();
   private static final TagKey<Block> SITTABLE_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("mdm", "sittable"));

   private SeatBlock() {
   }

   public static void setSeatHeight(DeferredBlock<Block> block, double seatHeight) {
      SEAT_HEIGHTS.put(block.getId(), seatHeight);
   }

   public static void setSeatHeightPixels(DeferredBlock<Block> block, double seatHeightPixels) {
      setSeatHeight(block, seatHeightPixels / 16.0);
   }

   public static InteractionResult use(BlockState state, Level level, BlockPos pos, Player player) {
      if (state.is(SITTABLE_BLOCKS) && !player.isShiftKeyDown() && !player.isPassenger()) {
         if (!level.isClientSide) {
            Vec3 offset = PrecisePlacement.offset(level, pos);
            List<ArmorStand> seats = level.getEntitiesOfClass(ArmorStand.class, new AABB(pos).move(offset), SeatBlock::isSeat);
            ArmorStand seat = seats.stream().filter(candidate -> candidate.getPassengers().isEmpty()).findFirst().orElse(null);
            if (seat == null && seats.isEmpty()) {
               seat = new ArmorStand(level, pos.getX() + 0.5 + offset.x, getSeatY(state, pos) + offset.y, pos.getZ() + 0.5 + offset.z);
               seat.setNoGravity(true);
               seat.setInvulnerable(true);
               seat.setInvisible(true);
               seat.addTag("mdm:seat");
               level.addFreshEntity(seat);
            }

            if (seat != null) {
               seat.setPos(pos.getX() + 0.5 + offset.x, getSeatY(state, pos) + offset.y, pos.getZ() + 0.5 + offset.z);
               if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
                  seat.setYRot(((Direction)state.getValue(HorizontalDirectionalBlock.FACING)).toYRot());
               }

               player.startRiding(seat);
            }
         }

         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   private static double getSeatY(BlockState state, BlockPos pos) {
      return pos.getY() + SEAT_HEIGHTS.getOrDefault(BuiltInRegistries.BLOCK.getKey(state.getBlock()), 0.625) - 2.3125;
   }

   private static boolean isSeat(ArmorStand entity) {
      return entity.getTags().contains("mdm:seat");
   }

   public static void removeEmptySeats(ServerLevel level) {
      List<ArmorStand> emptySeats = new ArrayList<>();

      for (Entity entity : level.getAllEntities()) {
         if (entity instanceof ArmorStand seat && isSeat(seat) && !seat.isVehicle()) {
            emptySeats.add(seat);
         }
      }

      emptySeats.forEach(Entity::discard);
   }

   public static void removeSeats(Level level, BlockPos pos) {
      for (Entity entity : level.getEntitiesOfClass(
         Entity.class, new AABB(pos).move(PrecisePlacement.offset(level, pos)), candidate -> candidate.getTags().contains("mdm:seat")
      )) {
         entity.ejectPassengers();
         entity.discard();
      }
   }
}

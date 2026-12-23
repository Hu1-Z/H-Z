package net.mehvahdjukaar.supplementaries.common.misc.block_movement;

import net.mehvahdjukaar.moonlight.api.block.IDirectionalStickyBlock;
import net.mehvahdjukaar.supplementaries.SuppPlatformStuff;
import net.mehvahdjukaar.supplementaries.configs.CommonConfigs;
import net.mehvahdjukaar.supplementaries.integration.CompatHandler;
import net.mehvahdjukaar.supplementaries.integration.QuarkCompat;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class BlockMovementHelper {
   public static boolean isBEMovementIsHandledByUs() {
      return CommonConfigs.Tweaks.PUSH_BLOCK_ENTITIES.get() && !isBEMovementHandledByQuark();
   }

   public static boolean isBEMovementHandledByQuark() {
      return CompatHandler.QUARK && QuarkCompat.isMovingTileEntitiesEnabled();
   }

   public static int getPerPistonPushLimit() {
      return CompatHandler.QUARK ? QuarkCompat.getPistonPushLimit() : 12;
   }

   public static boolean isMovementBlacklisted(BlockState state) {
      return state.is(ModTags.RELOCATION_NOT_SUPPORTED) ? true : state.hasBlockEntity() && CompatHandler.QUARK && QuarkCompat.blacklistsBlockMovement(state);
   }

   public static boolean isSticky(BlockState state) {
      return state.getBlock() instanceof IDirectionalStickyBlock s ? s.isEverSticky(state) : SuppPlatformStuff.isSticky(state);
   }

   public static boolean canStickToEachOther(BlockState first, BlockState second, Direction firstToSecond) {
      boolean directional = false;
      if (first.getBlock() instanceof IDirectionalStickyBlock s) {
         if (!s.canStickTo(first, firstToSecond, second)) {
            return false;
         }

         directional = true;
      }

      if (second.getBlock() instanceof IDirectionalStickyBlock s) {
         if (!s.canStickTo(second, firstToSecond.getOpposite(), first)) {
            return false;
         }

         directional = true;
      }

      return directional || SuppPlatformStuff.canStickToEachOther(first, second);
   }

   public static boolean isPushableByOurMovers(
      BlockState state, Level level, BlockPos pos, Direction movementDirection, boolean allowDestroy, Direction moverFacing
   ) {
      return !isMovementBlacklisted(state) && PistonBaseBlock.isPushable(state, level, pos, movementDirection, allowDestroy, moverFacing);
   }

   @Nullable
   public static CompoundTag captureAndDetachBlockEntity(Level level, BlockPos pos) {
      BlockEntity be = level.getBlockEntity(pos);
      if (be == null) {
         return null;
      }

      CompoundTag nbt = be.saveWithFullMetadata(level.registryAccess());
      level.removeBlockEntity(pos);
      return nbt;
   }

   public static void restoreBlockEntity(Level level, BlockPos pos, BlockState placedState, CompoundTag nbt) {
      if (placedState.hasBlockEntity() && placedState.getBlock() instanceof EntityBlock entityBlock) {
         BlockEntity restored = entityBlock.newBlockEntity(pos, placedState);
         if (restored != null && matchesCapturedType(restored, nbt)) {
            restored.loadWithComponents(nbt, level.registryAccess());
            level.setBlockEntity(restored);
         }
      }
   }

   public static void dropCarriedContents(Level level, BlockPos pos, BlockState movedState, CompoundTag nbt) {
      if (movedState.getBlock() instanceof EntityBlock entityBlock) {
         BlockEntity be = entityBlock.newBlockEntity(pos, movedState);
         if (be != null && matchesCapturedType(be, nbt)) {
            be.loadWithComponents(nbt, level.registryAccess());
            if (be instanceof Container container) {
               Containers.dropContents(level, pos, container);
            }
         }
      }
   }

   public static boolean matchesCapturedType(BlockEntity be, CompoundTag nbt) {
      String id = nbt.getString("id");
      if (id.isEmpty()) {
         return true;
      }

      ResourceLocation type = ResourceLocation.tryParse(id);
      return type != null && be.getType() == BuiltInRegistries.BLOCK_ENTITY_TYPE.get(type);
   }
}

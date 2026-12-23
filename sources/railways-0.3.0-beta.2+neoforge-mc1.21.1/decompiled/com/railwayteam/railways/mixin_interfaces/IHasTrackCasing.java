package com.railwayteam.railways.mixin_interfaces;

import com.simibubi.create.content.trains.track.TrackBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface IHasTrackCasing {
   @Nullable
   Block getTrackCasing();

   void setTrackCasing(@Nullable Block var1);

   default boolean isAlternate() {
      return false;
   }

   default void setAlternate(boolean alternate) {
   }

   @Nullable
   static Block getTrackCasing(Level world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof IHasTrackCasing te ? te.getTrackCasing() : null;
   }

   static void setTrackCasing(Level world, BlockPos pos, @Nullable Block trackCasing) {
      BlockState state = world.getBlockState(pos);
      if (state.hasProperty(TrackBlock.HAS_BE)) {
         world.setBlockAndUpdate(pos, (BlockState)state.setValue(TrackBlock.HAS_BE, true));
      }

      if (world.getBlockEntity(pos) instanceof IHasTrackCasing te) {
         te.setTrackCasing(trackCasing);
      }
   }

   static boolean isAlternate(Level world, BlockPos pos) {
      return world.getBlockEntity(pos) instanceof IHasTrackCasing te ? te.isAlternate() : false;
   }

   static boolean setAlternateModel(Level world, BlockPos pos, boolean useAlternateModel) {
      if (world.getBlockEntity(pos) instanceof IHasTrackCasing te) {
         te.setAlternate(useAlternateModel);
         return true;
      } else {
         return false;
      }
   }
}

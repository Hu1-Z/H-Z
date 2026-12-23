package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.GenericCrossingBlock;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.GenericCrossingBlockEntity;
import com.railwayteam.railways.content.custom_tracks.generic_crossing.TrackShapeLookup;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.ITrackBlock;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackPlacement;
import com.simibubi.create.content.trains.track.TrackShape;
import com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrackPlacement.class)
public class MixinTrackPlacement {
   @ModifyExpressionValue(method = "tryConnect", at = {@At(value = "CONSTANT", args = "doubleValue=7"), @At(value = "CONSTANT", args = "doubleValue=3.25")})
   private static double modifiedCurvesForGauges(double value, Level level, Player player, BlockPos pos2, BlockState state2, ItemStack stack) {
      if (TrackMaterial.fromItem(stack.getItem()).trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
         return value * 2.0;
      } else {
         return TrackMaterial.fromItem(stack.getItem()).trackType != CRTrackMaterials.CRTrackType.NARROW_GAUGE
               && TrackMaterial.fromItem(stack.getItem()).trackType != CRTrackMaterials.CRTrackType.UNIVERSAL
            ? value
            : value * 0.5;
      }
   }

   @Inject(
      method = "placeTracks",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/track/ITrackBlock;overlay(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"
      )
   )
   private static void placeGenericCrossing0(
      Level level,
      PlacementInfo info,
      BlockState state1,
      BlockState state2,
      BlockPos targetPos1,
      BlockPos targetPos2,
      boolean simulate,
      CallbackInfoReturnable<PlacementInfo> cir,
      @Share("oldToPlace") LocalRef<BlockState> oldToPlace,
      @Local(name = "toPlace") BlockState toPlace
   ) {
      oldToPlace.set(toPlace);
   }

   @Inject(
      method = "placeTracks",
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lcom/simibubi/create/content/trains/track/ITrackBlock;overlay(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;",
         shift = Shift.AFTER
      )
   )
   private static void placeGenericCrossing(
      Level level,
      PlacementInfo info,
      BlockState state1,
      BlockState state2,
      BlockPos targetPos1,
      BlockPos targetPos2,
      boolean simulate,
      CallbackInfoReturnable<PlacementInfo> cir,
      @Local(name = "stateAtPos") BlockState stateAtPos,
      @Local(name = "toPlace") LocalRef<BlockState> toPlace,
      @Share("oldToPlace") LocalRef<BlockState> oldToPlace,
      @Share("crossingData") LocalRef<TrackShapeLookup.@Nullable GenericCrossingData> crossingData
   ) {
      crossingData.set(null);
      BlockState place = (BlockState)oldToPlace.get();
      if (stateAtPos == toPlace.get()
         && stateAtPos.hasProperty(TrackBlock.SHAPE)
         && place.hasProperty(TrackBlock.SHAPE)
         && stateAtPos.getBlock() instanceof ITrackBlock exisingTrack
         && place.getBlock() instanceof ITrackBlock overlayTrack) {
         TrackShape existingShape = (TrackShape)stateAtPos.getValue(TrackBlock.SHAPE);
         TrackShape overlayShape = (TrackShape)place.getValue(TrackBlock.SHAPE);
         Pair<TrackShape, Boolean> merged = TrackShapeLookup.getMerged(existingShape, overlayShape);
         if (merged != null) {
            crossingData.set(new TrackShapeLookup.GenericCrossingData(merged, exisingTrack.getMaterial(), overlayTrack.getMaterial()));
            toPlace.set((BlockState)CRBlocks.GENERIC_CROSSING.getDefaultState().setValue(GenericCrossingBlock.SHAPE, (TrackShape)merged.getFirst()));
         }
      }
   }

   @Inject(
      method = "placeTracks",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
         shift = Shift.AFTER
      )
   )
   private static void maybePlaceCrossing(
      Level level,
      PlacementInfo info,
      BlockState state1,
      BlockState state2,
      BlockPos targetPos1,
      BlockPos targetPos2,
      boolean simulate,
      CallbackInfoReturnable<PlacementInfo> cir,
      @Local(name = "offsetPos") BlockPos offsetPos,
      @Share("crossingData") LocalRef<TrackShapeLookup.GenericCrossingData> crossingDataRef
   ) {
      TrackShapeLookup.GenericCrossingData crossingData = (TrackShapeLookup.GenericCrossingData)crossingDataRef.get();
      if (crossingData != null && level.getBlockEntity(offsetPos) instanceof GenericCrossingBlockEntity genericCrossingBE) {
         genericCrossingBE.initFrom(crossingData);
      }

      crossingDataRef.set(null);
   }
}

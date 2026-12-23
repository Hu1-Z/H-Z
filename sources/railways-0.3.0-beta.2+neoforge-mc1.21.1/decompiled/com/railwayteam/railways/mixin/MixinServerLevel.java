package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IHasTrackCasing;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackBlock;
import com.simibubi.create.content.trains.track.TrackBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ServerLevel.class)
public class MixinServerLevel {
   @WrapOperation(
      method = "tickChunk(Lnet/minecraft/world/level/chunk/LevelChunk;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;getHeightmapPos(Lnet/minecraft/world/level/levelgen/Heightmap$Types;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/BlockPos;"
      ),
      slice = @Slice(
         from = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=iceandsnow"),
         to = @At(value = "INVOKE_STRING", target = "Lnet/minecraft/util/profiling/ProfilerFiller;popPush(Ljava/lang/String;)V", args = "ldc=tickBlocks")
      )
   )
   private BlockPos lowerHeightForTracks(ServerLevel instance, Types types, BlockPos pos, Operation<BlockPos> original) {
      BlockPos topPos = (BlockPos)original.call(new Object[]{instance, types, pos});
      if (instance.getBlockState(topPos).isAir()) {
         BlockPos below = topPos.below();
         if (instance.getBlockState(below).getBlock() instanceof TrackBlock) {
            return below;
         }
      }

      return topPos;
   }

   @WrapOperation(
      method = "tickChunk(Lnet/minecraft/world/level/chunk/LevelChunk;I)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
      ),
      slice = @Slice(
         from = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;shouldSnow(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z"
         ),
         to = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/biome/Biome;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"
         )
      )
   )
   private boolean snowInTracks(ServerLevel instance, BlockPos pos, BlockState state, Operation<Boolean> original) {
      if (!(instance.getBlockState(pos).getBlock() instanceof TrackBlock)) {
         return instance.setBlockAndUpdate(pos, state);
      }

      if (instance.getBlockEntity(pos) instanceof TrackBlockEntity be && instance.random.nextInt(2) == 0) {
         for (BezierConnection bc : be.getConnections().values()) {
            IHasTrackCasing hasCasing = (IHasTrackCasing)bc;
            if (hasCasing.getTrackCasing() == null) {
               hasCasing.setTrackCasing(Blocks.SNOW);
               hasCasing.setAlternate(false);
               break;
            }
         }
      }

      Block existingCasing = IHasTrackCasing.getTrackCasing(instance, pos);
      if (existingCasing == null) {
         IHasTrackCasing.setTrackCasing(instance, pos, Blocks.SNOW);
         IHasTrackCasing.setAlternateModel(instance, pos, true);
         if (instance.getBlockEntity(pos) instanceof TrackBlockEntity be) {
            be.notifyUpdate();
         }

         return true;
      } else if (existingCasing == Blocks.SNOW
         && instance.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT) >= 3
         && IHasTrackCasing.isAlternate(instance, pos)
         && instance.random.nextInt(4) == 0) {
         IHasTrackCasing.setAlternateModel(instance, pos, false);
         if (instance.getBlockEntity(pos) instanceof TrackBlockEntity be) {
            be.notifyUpdate();
         }

         return true;
      } else {
         return false;
      }
   }
}

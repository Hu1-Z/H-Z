package com.ordana.immersive_weathering.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpreadingSnowyDirtBlock.class)
public class GrassBlockMixin {
   @WrapOperation(
      method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 0)
   )
   protected boolean mayPlaceOn(BlockState instance, Block block, Operation<Boolean> operation, @Share("newSoil") LocalRef<BlockState> newSoil) {
      boolean or = (Boolean)operation.call(new Object[]{instance, block});
      if (!or) {
         Optional<BlockState> soil = WeatheringHelper.getGrassySoil(instance);
         if (soil.isPresent()) {
            newSoil.set(soil.get());
            or = true;
         }
      } else {
         newSoil.set(null);
      }

      return or;
   }

   @WrapOperation(
      method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
         ordinal = 1
      )
   )
   protected boolean mayPlaceOn(
      ServerLevel instance, BlockPos pos, BlockState state, Operation<Boolean> operation, @Share("newSoil") LocalRef<BlockState> newSoil
   ) {
      BlockState soil = (BlockState)newSoil.get();
      if (soil != null) {
         if (state.hasProperty(SnowyDirtBlock.SNOWY) && (Boolean)state.getValue(SnowyDirtBlock.SNOWY)) {
            soil = (BlockState)soil.setValue(SnowyDirtBlock.SNOWY, true);
         }

         return (Boolean)operation.call(new Object[]{instance, pos, soil});
      } else {
         return (Boolean)operation.call(new Object[]{instance, pos, state});
      }
   }
}

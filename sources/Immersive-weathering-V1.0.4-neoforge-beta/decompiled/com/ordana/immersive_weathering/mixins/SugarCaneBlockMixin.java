package com.ordana.immersive_weathering.mixins;

import com.ordana.immersive_weathering.blocks.soil_types.EarthenClayFarmlandBlock;
import com.ordana.immersive_weathering.reg.ModBlocks;
import com.ordana.immersive_weathering.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SugarCaneBlock.class)
public abstract class SugarCaneBlockMixin {
   @Inject(
      method = "canSurvive(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Z",
      at = @At("HEAD"),
      cancellable = true
   )
   public void canPlaceAt(BlockState state, LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      BlockState below = level.getBlockState(pos.below());
      if ((!below.is(ModBlocks.EARTHEN_CLAY_FARMLAND.get()) || (Integer)below.getValue(EarthenClayFarmlandBlock.MOISTURE) <= 0)
         && (!below.is(ModBlocks.EARTHEN_CLAY.get()) || !(Boolean)below.getValue(BlockStateProperties.WATERLOGGED))) {
         if (below.is(ModTags.IW_SOIL_PLACEABLE)) {
            BlockPos belowPos = pos.below();

            for (Direction direction : Plane.HORIZONTAL) {
               if (level.getFluidState(belowPos.relative(direction)).is(FluidTags.WATER)) {
                  cir.setReturnValue(true);
                  return;
               }
            }
         }
      } else {
         cir.setReturnValue(true);
      }
   }
}

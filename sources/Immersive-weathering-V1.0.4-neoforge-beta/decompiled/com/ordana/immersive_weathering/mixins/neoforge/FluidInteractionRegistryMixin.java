package com.ordana.immersive_weathering.mixins.neoforge;

import com.mojang.datafixers.util.Pair;
import com.ordana.immersive_weathering.data.fluid_generators.FluidGeneratorsHandler;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FluidInteractionRegistry.class)
public class FluidInteractionRegistryMixin {
   @Inject(method = "canInteract", at = @At("HEAD"), cancellable = true, remap = false)
   private static void immersiveWeatheringDataFluidInteraction(Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
      BlockState state = level.getBlockState(pos);
      if (state.getBlock() instanceof LiquidBlock) {
         FlowingFluid f = (FlowingFluid)state.getFluidState().getType();
         boolean lava = state.getFluidState().is(FluidTags.LAVA);
         Optional<Pair<BlockPos, SoundEvent>> successPos = FluidGeneratorsHandler.applyGenerators(
            f, FluidGeneratorsHandler.POSSIBLE_FLOW_DIRECTIONS, pos, level
         );
         if (successPos.isPresent()) {
            if (lava) {
               level.levelEvent(1501, pos, 0);
            }

            cir.setReturnValue(false);
         }
      }
   }
}

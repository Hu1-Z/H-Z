package com.ordana.immersive_weathering.mixins;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import com.ordana.immersive_weathering.IWPlatformStuff;
import com.ordana.immersive_weathering.data.fluid_generators.FluidGeneratorsHandler;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LiquidBlock.class)
public abstract class LiquidBlockMixin extends Block implements BucketPickup {
   @Shadow
   @Final
   public static ImmutableList<Direction> POSSIBLE_FLOW_DIRECTIONS;
   @Shadow
   @Final
   protected FlowingFluid fluid;

   @Shadow
   protected abstract void fizz(LevelAccessor var1, BlockPos var2);

   @Shadow
   public abstract FluidState getFluidState(BlockState var1);

   protected LiquidBlockMixin(Properties settings, FlowingFluid fluid) {
      super(settings);
   }

   @Inject(
      method = "shouldSpreadLiquid(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z",
      at = @At("HEAD"),
      cancellable = true
   )
   private void shouldSpreadLiquid(Level level, BlockPos pos, BlockState state, CallbackInfoReturnable<Boolean> cir) {
      FlowingFluid f = this.getOwnFluid();
      Optional<Pair<BlockPos, SoundEvent>> successPos = FluidGeneratorsHandler.applyGenerators(f, POSSIBLE_FLOW_DIRECTIONS, pos, level);
      if (successPos.isPresent()) {
         if (f.is(FluidTags.LAVA)) {
            this.fizz(level, (BlockPos)successPos.get().getFirst());
         }

         cir.setReturnValue(false);
      }
   }

   @Unique
   public FlowingFluid getOwnFluid() {
      FlowingFluid f = IWPlatformStuff.getFlowingFluid((LiquidBlock)this);
      return f == null ? this.fluid : f;
   }
}

package com.copycatsplus.copycats.mixin.copycat.fluid_pipe;

import com.copycatsplus.copycats.CCBlocks;
import com.copycatsplus.copycats.content.copycat.fluid_pipe.CopycatGlassFluidPipeBlock;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.fluids.pipes.GlassFluidPipeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = FluidPipeBlock.class, priority = 1100)
public class FluidPipeBlockMixin {
   @WrapOperation(
      method = "onWrenched(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"
      )
   )
   private boolean onWrenched(Level instance, BlockPos pos, BlockState state, Operation<Boolean> original) {
      return state.is((Block)AllBlocks.GLASS_FLUID_PIPE.get()) && instance.getBlockState(pos).is((Block)CCBlocks.COPYCAT_FLUID_PIPE.get())
         ? (Boolean)original.call(
            new Object[]{
               instance,
               pos,
               ((BlockState)CCBlocks.COPYCAT_GLASS_FLUID_PIPE
                     .getDefaultState()
                     .setValue(CopycatGlassFluidPipeBlock.AXIS, (Axis)state.getValue(GlassFluidPipeBlock.AXIS)))
                  .setValue(BlockStateProperties.WATERLOGGED, (Boolean)state.getValue(BlockStateProperties.WATERLOGGED))
            }
         )
         : (Boolean)original.call(new Object[]{instance, pos, state});
   }
}

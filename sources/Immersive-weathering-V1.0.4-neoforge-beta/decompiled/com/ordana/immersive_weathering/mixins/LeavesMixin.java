package com.ordana.immersive_weathering.mixins;

import com.ordana.immersive_weathering.data.block_growths.growths.builtin.LeavesGrowth;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LeavesBlock.class)
public abstract class LeavesMixin extends Block implements BonemealableBlock {
   protected LeavesMixin(Properties settings) {
      super(settings);
   }

   @Inject(
      method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
      at = @At(value = "INVOKE", shift = Shift.AFTER, target = "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z")
   )
   public void onRemoved(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource random, CallbackInfo ci) {
      LeavesGrowth.decayLeavesPile(blockState, serverLevel, blockPos, random);
   }

   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      int i = 0;

      for (Direction direction : Direction.values()) {
         BlockPos targetPos = pos.relative(direction);
         BlockState targetBlock = level.getBlockState(targetPos);
         if (WeatheringHelper.getAzaleaGrowth(targetBlock).isPresent()) {
            i++;
         }
      }

      return i > 0;
   }

   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return state.is(Blocks.FLOWERING_AZALEA_LEAVES);
   }

   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      for (Direction direction : Direction.values()) {
         if (random.nextFloat() > 0.5F) {
            BlockPos targetPos = pos.relative(direction);
            BlockState targetBlock = level.getBlockState(targetPos);
            WeatheringHelper.getAzaleaGrowth(targetBlock).ifPresent(s -> level.setBlockAndUpdate(targetPos, s));
         }
      }
   }
}

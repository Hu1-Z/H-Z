package net.luckystudio.cozyhome.block.custom.clocks;

import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.util.interfaces.ClockBlock;
import net.luckystudio.cozyhome.util.ModSoundEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ClockFunctionalityHandler {
   public static void handleHandRotations(Level world, BlockPos pos, BlockState state, ClockBlock blockEntity) {
      boolean isNether = world.dimension() == Level.NETHER;
      if (isNether && !isNetherClock(state)) {
         RandomSource random = world.getRandom();
         if (blockEntity.getTicks() % 20 == 0) {
            blockEntity.setCurrentHourHandAngle(random.nextFloat() * 10.0F - 5.0F);
         }

         blockEntity.setLastHourHandAngle(blockEntity.getCurrentHourHandAngle());
         blockEntity.setCurrentHourHandAngle(wrapAngle(blockEntity.getCurrentHourHandAngle() + blockEntity.getCurrentHourHandAngle()));
         blockEntity.setLastMinuteHandAngle(blockEntity.getCurrentMinuteHandAngle());
         float targetMinuteHandAngle = wrapAngle(blockEntity.getCurrentHourHandAngle() * 12.0F);
         blockEntity.setCurrentMinuteHandAngle(lerpWrappedAngle(blockEntity.getCurrentMinuteHandAngle(), targetMinuteHandAngle));
      } else {
         long worldTime = blockEntity.getLevel().getDayTime() % 24000L;
         float hour = (float)worldTime / 1000.0F % 12.0F;
         float minute = (float)(worldTime % 1000L) / 16.6667F;
         blockEntity.setLastHourHandAngle(blockEntity.getCurrentHourHandAngle());
         blockEntity.setCurrentHourHandAngle(wrapAngle(hour * 30.0F + 180.0F));
         blockEntity.setLastMinuteHandAngle(blockEntity.getCurrentMinuteHandAngle());
         blockEntity.setCurrentMinuteHandAngle(wrapAngle(minute * 6.0F));
      }
   }

   private static boolean isNetherClock(BlockState state) {
      return state.is(ModBlocks.CRIMSON_GRANDFATHER_CLOCK)
         || state.is(ModBlocks.WARPED_GRANDFATHER_CLOCK)
         || state.is(ModBlocks.CRIMSON_WALL_CLOCK)
         || state.is(ModBlocks.WARPED_WALL_CLOCK);
   }

   private static float wrapAngle(float angle) {
      return (angle % 360.0F + 360.0F) % 360.0F;
   }

   private static float lerpWrappedAngle(float from, float to) {
      float diff = wrapAngle(to - from);
      if (diff > 180.0F) {
         diff -= 360.0F;
      }

      if (diff < -180.0F) {
         diff += 360.0F;
      }

      float interpolated = from + diff * 0.2F;
      return wrapAngle(interpolated);
   }

   public static void handleGrandfatherClock(Level world, BlockPos pos, BlockState state, ClockBlock blockEntity, float pendulumAmplitude) {
      long worldTime = blockEntity.getLevel().getDayTime() % 24000L;
      if (worldTime == 18000L && world.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)) {
         world.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockStateProperties.TRIGGERED, true));
         if (state.getBlock() == ModBlocks.OMINOUS_GRANDFATHER_CLOCK) {
            world.playSound(null, pos, SoundEvents.VAULT_ACTIVATE, SoundSource.BLOCKS, 0.25F, 1.0F);
         }

         world.playSound(null, pos, ModSoundEvents.GRANDFATHER_CLOCK_MIDNIGHT, SoundSource.BLOCKS, 1.0F, 1.0F);
      }

      if (worldTime == 18360L) {
         world.setBlockAndUpdate(pos, (BlockState)state.setValue(BlockStateProperties.TRIGGERED, false));
         if (state.getBlock() == ModBlocks.OMINOUS_GRANDFATHER_CLOCK) {
            world.playSound(null, pos, SoundEvents.VAULT_DEACTIVATE, SoundSource.BLOCKS, 1.0F, 1.0F);
         }
      }

      float pendulumCycleDuration = 40.0F;
      blockEntity.setLastPendulumAngle(blockEntity.getCurrentPendulumAngle());
      float pendulumAngle = (float)(Math.sin(blockEntity.getTicks() % pendulumCycleDuration / pendulumCycleDuration * Math.PI * 2.0) * pendulumAmplitude);
      blockEntity.setCurrentPendulumAngle(pendulumAngle);
      if (blockEntity.getLastPendulumAngle() > 0.0F && blockEntity.getCurrentPendulumAngle() <= 0.0F
         || blockEntity.getLastPendulumAngle() < 0.0F && blockEntity.getCurrentPendulumAngle() >= 0.0F) {
         world.playSound(null, pos, ModSoundEvents.GRANDFATHER_CLOCK_TICK, SoundSource.BLOCKS, 0.25F, 1.0F);
      }
   }
}

package net.mehvahdjukaar.supplementaries.common.block.blocks;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class WeatheringSconceBlock extends SconceBlock implements WeatheringCopper {
   private final WeatherState weatherState;

   public <T extends ParticleType<?>> WeatheringSconceBlock(WeatherState weatherState, Properties properties, int lightLevel, Supplier<T> particleData) {
      super(properties, lightLevel, particleData);
      this.weatherState = weatherState;
   }

   protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      this.changeOverTime(state, level, pos, random);
   }

   protected boolean isRandomlyTicking(BlockState state) {
      return WeatheringCopper.getNext(state.getBlock()).isPresent();
   }

   public WeatherState getAge() {
      return this.weatherState;
   }
}

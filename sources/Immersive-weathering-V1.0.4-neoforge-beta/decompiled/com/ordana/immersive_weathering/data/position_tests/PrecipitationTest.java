package com.ordana.immersive_weathering.data.position_tests;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;

record PrecipitationTest(Precipitation precipitation) implements IPositionRuleTest {
   public static final String NAME = "precipitation_test";

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      for (Direction d : Direction.values()) {
         if (d != Direction.DOWN) {
            switch (this.precipitation) {
               case NONE:
                  if (level.isRainingAt(pos.relative(d))) {
                     return false;
                  }
                  break;
               case SNOW:
                  if (level.isRainingAt(pos.relative(d)) && ((Biome)biome.get().value()).coldEnoughToSnow(pos.relative(d))) {
                     return true;
                  }
                  break;
               case RAIN:
                  if (level.isRainingAt(pos.relative(d)) && ((Biome)biome.get().value()).warmEnoughToRain(pos.relative(d))) {
                     return true;
                  }
            }
         }
      }

      return this.precipitation == Precipitation.NONE;
   }

   @Override
   public IPositionRuleTest.Type<?> getType() {
      return null;
   }
}

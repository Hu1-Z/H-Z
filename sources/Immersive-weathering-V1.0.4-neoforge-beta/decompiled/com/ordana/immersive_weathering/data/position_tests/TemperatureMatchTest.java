package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.mixins.accessors.BiomeAccessor;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record TemperatureMatchTest(float max, float min, boolean useLocalPos) implements IPositionRuleTest {
   public static final String NAME = "temperature_range";
   private static final MapCodec<TemperatureMatchTest> C = RecordCodecBuilder.mapCodec(
         instance -> instance.group(
               Codec.FLOAT.fieldOf("min").forGetter(g -> g.min),
               Codec.FLOAT.fieldOf("max").forGetter(g -> g.max),
               StrOpt.of(Codec.BOOL, "use_local_pos", true).forGetter(TemperatureMatchTest::useLocalPos)
            )
            .apply(instance, TemperatureMatchTest::new)
      )
      .validate(
         t -> t.max < t.min ? DataResult.error(() -> "Max must be at least min, min_inclusive: " + t.min + ", max_inclusive: " + t.max) : DataResult.success(t)
      );
   static final IPositionRuleTest.Type<TemperatureMatchTest> TYPE = new IPositionRuleTest.Type<>(C, "temperature_range");

   @Override
   public IPositionRuleTest.Type<TemperatureMatchTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      float temp;
      if (level.dimensionType().ultraWarm()) {
         temp = 3.0F;
      } else if (this.useLocalPos) {
         temp = ((BiomeAccessor)biome.get().value()).invokeGetTemperature(pos);
      } else {
         temp = ((Biome)biome.get().value()).getBaseTemperature();
      }

      return temp >= this.min && temp <= this.max;
   }
}

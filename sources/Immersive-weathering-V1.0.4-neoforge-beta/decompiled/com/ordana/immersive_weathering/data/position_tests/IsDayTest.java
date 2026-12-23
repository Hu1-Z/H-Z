package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record IsDayTest(boolean day) implements IPositionRuleTest {
   public static final String NAME = "day_test";
   public static final MapCodec<IsDayTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.BOOL.fieldOf("day").forGetter(IsDayTest::day)).apply(instance, IsDayTest::new)
   );
   static final IPositionRuleTest.Type<IsDayTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "day_test");

   @Override
   public IPositionRuleTest.Type<IsDayTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      return level.isDay() == this.day;
   }
}

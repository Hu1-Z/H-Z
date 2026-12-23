package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;

public record HeightTest(HeightProvider height, int tolerance) implements IPositionRuleTest {
   public static final String NAME = "height_test";
   public static final MapCodec<HeightTest> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(HeightProvider.CODEC.fieldOf("distribution").forGetter(HeightTest::height), Codec.INT.fieldOf("tolerance").forGetter(HeightTest::tolerance))
         .apply(i, HeightTest::new)
   );
   static final IPositionRuleTest.Type<HeightTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "height_test");

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      int sampledY = this.height.sample(level.random, new DummyWorldGenerationContext(level));
      return Math.abs(sampledY - pos.getY()) <= this.tolerance;
   }

   @Override
   public IPositionRuleTest.Type<?> getType() {
      return TYPE;
   }
}

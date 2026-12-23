package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public record PosRandomTest(int rarity) implements IPositionRuleTest {
   public static final String NAME = "pos_random";
   public static final MapCodec<PosRandomTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(Codec.intRange(0, 10000).fieldOf("rarity").forGetter(PosRandomTest::rarity)).apply(instance, PosRandomTest::new)
   );
   static final IPositionRuleTest.Type<PosRandomTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "pos_random");

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      Random posRandom = new Random(Mth.getSeed(pos));
      return posRandom.nextInt(this.rarity) == 0;
   }

   @Override
   public IPositionRuleTest.Type<?> getType() {
      return TYPE;
   }
}

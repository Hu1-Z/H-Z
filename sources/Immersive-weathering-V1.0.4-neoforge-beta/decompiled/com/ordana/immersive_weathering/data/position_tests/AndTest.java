package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record AndTest(List<IPositionRuleTest> predicates) implements IPositionRuleTest {
   public static final String NAME = "and";
   public static final MapCodec<AndTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(IPositionRuleTest.CODEC.listOf().fieldOf("predicates").forGetter(AndTest::predicates)).apply(instance, AndTest::new)
   );
   static final IPositionRuleTest.Type<AndTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "and");

   @Override
   public IPositionRuleTest.Type<AndTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      for (IPositionRuleTest p : this.predicates) {
         if (!p.test(biome, pos, level)) {
            return false;
         }
      }

      return true;
   }
}

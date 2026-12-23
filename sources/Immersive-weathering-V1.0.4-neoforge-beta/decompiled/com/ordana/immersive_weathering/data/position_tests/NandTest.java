package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record NandTest(List<IPositionRuleTest> predicates) implements IPositionRuleTest {
   public static final String NAME = "nand";
   public static final MapCodec<NandTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(IPositionRuleTest.CODEC.listOf().fieldOf("predicates").forGetter(NandTest::predicates)).apply(instance, NandTest::new)
   );
   static final IPositionRuleTest.Type<NandTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "nand");

   @Override
   public IPositionRuleTest.Type<NandTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      for (IPositionRuleTest p : this.predicates) {
         if (!p.test(biome, pos, level)) {
            return true;
         }
      }

      return false;
   }
}

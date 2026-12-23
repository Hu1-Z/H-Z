package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

record BlockTest(Vec3i offset, RuleTest predicate) implements IPositionRuleTest {
   public static final String NAME = "block_test";
   public static final MapCodec<BlockTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            StrOpt.of(Vec3i.offsetCodec(16), "offset", Vec3i.ZERO).forGetter(BlockTest::offset),
            RuleTest.CODEC.fieldOf("predicate").forGetter(BlockTest::predicate)
         )
         .apply(instance, BlockTest::new)
   );
   static final IPositionRuleTest.Type<BlockTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "block_test");

   @Override
   public IPositionRuleTest.Type<BlockTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      return this.predicate.test(level.getBlockState(pos.offset(this.offset)), RandomSource.create(Mth.getSeed(pos)));
   }
}

package com.ordana.immersive_weathering.data.position_tests;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.block_growths.Operator;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

record LightTest(int targetLight, Operator operator, Optional<Vec3i> offset) implements IPositionRuleTest {
   public static final String NAME = "light_test";
   public static final MapCodec<LightTest> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.intRange(0, 15).fieldOf("light").forGetter(LightTest::targetLight),
            Operator.CODEC.fieldOf("operator").forGetter(LightTest::operator),
            StrOpt.of(Vec3i.offsetCodec(16), "offset").forGetter(LightTest::offset)
         )
         .apply(instance, LightTest::new)
   );
   static final IPositionRuleTest.Type<LightTest> TYPE = new IPositionRuleTest.Type<>(CODEC, "light_test");

   @Override
   public IPositionRuleTest.Type<LightTest> getType() {
      return TYPE;
   }

   @Override
   public boolean test(Supplier<Holder<Biome>> biome, BlockPos pos, Level level) {
      return this.offset
         .<Boolean>map(off -> this.operator.apply(level.getLightEmission(pos.offset(off)), this.targetLight))
         .orElseGet(() -> Arrays.stream(Direction.values()).anyMatch(d -> this.operator.apply(level.getLightEmission(pos), this.targetLight)));
   }
}

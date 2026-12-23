package com.ordana.immersive_weathering.data.block_growths.area_condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.block_growths.growths.ConfigurableBlockGrowth;
import com.ordana.immersive_weathering.util.StrOpt;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

record AreaCheck(
   int rX,
   int rY,
   int rZ,
   int requiredAmount,
   Optional<Integer> yOffset,
   Optional<RuleTest> mustHavePredicate,
   Optional<RuleTest> mustNotHavePredicate,
   Optional<HolderSet<Block>> extraIncluded
) implements AreaCondition {
   public static final String NAME = "generate_if_not_too_many";
   public static final MapCodec<AreaCheck> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            Codec.INT.fieldOf("radiusX").forGetter(AreaCheck::rX),
            Codec.INT.fieldOf("radiusY").forGetter(AreaCheck::rY),
            Codec.INT.fieldOf("radiusZ").forGetter(AreaCheck::rZ),
            Codec.INT.fieldOf("requiredAmount").forGetter(AreaCheck::requiredAmount),
            StrOpt.of(Codec.INT, "yOffset").forGetter(AreaCheck::yOffset),
            StrOpt.of(RuleTest.CODEC, "must_have").forGetter(AreaCheck::mustHavePredicate),
            StrOpt.of(RuleTest.CODEC, "must_not_have").forGetter(AreaCheck::mustNotHavePredicate),
            StrOpt.of(RegistryCodecs.homogeneousList(Registries.BLOCK), "includes").forGetter(AreaCheck::extraIncluded)
         )
         .apply(instance, AreaCheck::new)
   );
   static final AreaCondition.AreaConditionType<AreaCheck> TYPE = new AreaCondition.AreaConditionType<>(CODEC, "generate_if_not_too_many");

   @Override
   public AreaCondition.AreaConditionType<AreaCheck> getType() {
      return TYPE;
   }

   @Override
   public boolean test(BlockPos pos, Level level, ConfigurableBlockGrowth config) {
      if (this.yOffset.isPresent()) {
         pos = pos.above(this.yOffset.get());
      }

      int count = 0;
      RandomSource random = RandomSource.create(Mth.getSeed(pos));
      boolean hasRequirement = this.mustHavePredicate.isEmpty();

      for (BlockPos p : WeatheringHelper.grabBlocksAroundRandomly(pos, this.rX, this.rY, this.rZ)) {
         BlockState state = level.getBlockState(p);
         if (config.getPossibleBlocks().contains(state.getBlock()) || this.extraIncluded.isPresent() && state.is(this.extraIncluded.get())) {
            count++;
         }

         if (!hasRequirement && this.mustHavePredicate.get().test(state, random)) {
            hasRequirement = true;
            if (this.requiredAmount == -1) {
               break;
            }
         } else if (this.mustNotHavePredicate.isPresent() && this.mustNotHavePredicate.get().test(state, random)) {
            return false;
         }

         if (count >= this.requiredAmount) {
            return false;
         }
      }

      return hasRequirement;
   }

   @Override
   public int getMaxRange() {
      return Math.max(this.rX, Math.max(this.rY, this.rZ));
   }
}

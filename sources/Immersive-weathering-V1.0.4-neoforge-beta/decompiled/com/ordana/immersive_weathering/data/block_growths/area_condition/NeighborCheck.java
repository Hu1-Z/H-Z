package com.ordana.immersive_weathering.data.block_growths.area_condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.block_growths.growths.ConfigurableBlockGrowth;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

record NeighborCheck(RuleTest mustHavePredicate, RuleTest mustNotHavePredicate, Integer requiredAmount, List<Direction> directions) implements AreaCondition {
   public static final String NAME = "neighbor_based_generation";
   public static final MapCodec<NeighborCheck> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            RuleTest.CODEC.fieldOf("must_have").forGetter(NeighborCheck::mustHavePredicate),
            StrOpt.of(RuleTest.CODEC, "must_not_have", AlwaysTrueTest.INSTANCE).forGetter(NeighborCheck::mustNotHavePredicate),
            StrOpt.of(Codec.INT, "required_amount", 1).forGetter(NeighborCheck::requiredAmount),
            StrOpt.of(Direction.CODEC.listOf(), "directions", List.of(Direction.values())).forGetter(NeighborCheck::directions)
         )
         .apply(instance, NeighborCheck::new)
   );
   static final AreaCondition.AreaConditionType<NeighborCheck> TYPE = new AreaCondition.AreaConditionType<>(CODEC, "neighbor_based_generation");

   @Override
   public AreaCondition.AreaConditionType<NeighborCheck> getType() {
      return TYPE;
   }

   @Override
   public boolean test(BlockPos pos, Level level, ConfigurableBlockGrowth config) {
      int count = 0;
      RandomSource random = RandomSource.create(Mth.getSeed(pos));

      for (Direction dir : Util.toShuffledList(this.directions.stream(), random)) {
         BlockPos p = pos.relative(dir);
         BlockState state = level.getBlockState(p);
         if (this.mustHavePredicate.test(state, random)) {
            count++;
         } else if (this.mustNotHavePredicate != AlwaysTrueTest.INSTANCE && this.mustNotHavePredicate.test(state, random)) {
            return false;
         }

         if (count >= this.requiredAmount) {
            return true;
         }
      }

      return false;
   }

   @Override
   public int getMaxRange() {
      return 1;
   }
}

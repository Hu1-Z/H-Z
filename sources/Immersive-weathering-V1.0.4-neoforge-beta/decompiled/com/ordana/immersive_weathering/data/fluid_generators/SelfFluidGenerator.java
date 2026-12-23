package com.ordana.immersive_weathering.data.fluid_generators;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.position_tests.IPositionRuleTest;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.material.Fluid;

public class SelfFluidGenerator implements IFluidGenerator {
   public static final MapCodec<SelfFluidGenerator> CODEC = RecordCodecBuilder.mapCodec(
      instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(SelfFluidGenerator::getFluid),
            StrOpt.of(IFluidGenerator.FluidType.CODEC, "fluid_type", IFluidGenerator.FluidType.BOTH).forGetter(SelfFluidGenerator::getFluidType),
            BlockState.CODEC.fieldOf("generate").forGetter(SelfFluidGenerator::getGrowth),
            SelfFluidGenerator.AdjacentBlocks.CODEC.fieldOf("adjacent_blocks").forGetter(SelfFluidGenerator::getAdjacentBlocksCondition),
            StrOpt.of(IPositionRuleTest.CODEC, "additional_target_check").forGetter(SelfFluidGenerator::getPositionTests),
            StrOpt.of(Codec.INT, "priority", 0).forGetter(SelfFluidGenerator::getPriority)
         )
         .apply(instance, SelfFluidGenerator::new)
   );
   public static final IFluidGenerator.Type<SelfFluidGenerator> TYPE = new IFluidGenerator.Type<>(CODEC, "target_self");
   private final Fluid fluid;
   private final IFluidGenerator.FluidType fluidType;
   private final BlockState growth;
   private final Optional<IPositionRuleTest> positionTests;
   private final int priority;
   private final SelfFluidGenerator.AdjacentBlocks adjacentBlocksCondition;

   public SelfFluidGenerator(
      Fluid fluid,
      IFluidGenerator.FluidType fluidType,
      BlockState growth,
      SelfFluidGenerator.AdjacentBlocks adjacentBlocks,
      Optional<IPositionRuleTest> positionRuleTests,
      int priority
   ) {
      this.fluid = fluid;
      this.fluidType = fluidType;
      this.growth = growth;
      this.adjacentBlocksCondition = adjacentBlocks;
      this.positionTests = positionRuleTests;
      this.priority = priority;
   }

   @Override
   public IFluidGenerator.FluidType getFluidType() {
      return this.fluidType;
   }

   @Override
   public IFluidGenerator.Type<?> getType() {
      return TYPE;
   }

   @Override
   public Fluid getFluid() {
      return this.fluid;
   }

   public BlockState getGrowth() {
      return this.growth;
   }

   public Optional<IPositionRuleTest> getPositionTests() {
      return this.positionTests;
   }

   @Override
   public int getPriority() {
      return this.priority;
   }

   public SelfFluidGenerator.AdjacentBlocks getAdjacentBlocksCondition() {
      return this.adjacentBlocksCondition;
   }

   @Override
   public Optional<BlockPos> tryGenerating(List<Direction> possibleFlowDir, BlockPos pos, Level level, Map<Direction, BlockState> neighborCache) {
      if (!this.adjacentBlocksCondition.isMet(possibleFlowDir, pos, level, neighborCache, this.positionTests)) {
         return Optional.empty();
      } else if (pos != null) {
         level.setBlockAndUpdate(pos, this.growth);
         return Optional.of(pos);
      } else {
         return Optional.empty();
      }
   }

   public static class AdjacentBlocks {
      public static final Codec<SelfFluidGenerator.AdjacentBlocks> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                  StrOpt.of(RuleTest.CODEC.listOf(), "sides", List.of()).forGetter(a -> a.sidesBlocks),
                  StrOpt.of(RuleTest.CODEC.listOf(), "any", List.of()).forGetter(a -> a.anyBlocks),
                  StrOpt.of(RuleTest.CODEC, "up").forGetter(a -> Optional.ofNullable(a.upBlock)),
                  StrOpt.of(RuleTest.CODEC, "down").forGetter(a -> Optional.ofNullable(a.downBlock))
               )
               .apply(instance, SelfFluidGenerator.AdjacentBlocks::new)
         )
         .comapFlatMap(
            arg -> arg.sidesBlocks.isEmpty() && arg.anyBlocks.isEmpty() && arg.upBlock == null && arg.downBlock == null
               ? DataResult.error(() -> "Adjacent Blocks must contain at least one predicate")
               : DataResult.success(arg),
            Function.identity()
         );
      private final List<RuleTest> anyBlocks;
      private final List<RuleTest> sidesBlocks;
      private final RuleTest upBlock;
      private final RuleTest downBlock;

      public AdjacentBlocks(List<RuleTest> sidesBlocks, List<RuleTest> anyBlocks, Optional<RuleTest> upBlock, Optional<RuleTest> downBlock) {
         this.sidesBlocks = sidesBlocks;
         this.anyBlocks = anyBlocks;
         this.upBlock = upBlock.orElse(null);
         this.downBlock = downBlock.orElse(null);
      }

      public boolean isMet(
         List<Direction> possibleFlowDir, BlockPos pos, Level level, Map<Direction, BlockState> neighborCache, Optional<IPositionRuleTest> extraCheck
      ) {
         Supplier<Holder<Biome>> b = Suppliers.memoize(() -> level.getBiome(pos));

         for (RuleTest r : this.anyBlocks) {
            boolean atLeastOnceSuccess = false;

            for (Direction d : Direction.values()) {
               BlockPos side = pos.relative(d);
               BlockState state = neighborCache.computeIfAbsent(d, p -> level.getBlockState(side));
               if (r.test(state, level.random) && (!extraCheck.isPresent() || extraCheck.get().test(b, side, level))) {
                  atLeastOnceSuccess = true;
                  break;
               }
            }

            if (!atLeastOnceSuccess) {
               return false;
            }
         }

         for (RuleTest r : this.sidesBlocks) {
            boolean atLeastOnceSuccess = false;

            for (Direction d : possibleFlowDir) {
               if (d.getAxis().isHorizontal()) {
                  BlockPos side = pos.relative(d);
                  BlockState state = neighborCache.computeIfAbsent(d, p -> level.getBlockState(side));
                  if (r.test(state, level.random) && (!extraCheck.isPresent() || extraCheck.get().test(b, side, level))) {
                     atLeastOnceSuccess = true;
                     break;
                  }
               }
            }

            if (!atLeastOnceSuccess) {
               return false;
            }
         }

         return this.upBlock != null && this.testFails(this.upBlock, pos, level, neighborCache, extraCheck, b, Direction.UP)
            ? false
            : this.downBlock == null || !this.testFails(this.downBlock, pos, level, neighborCache, extraCheck, b, Direction.DOWN);
      }

      private boolean testFails(
         RuleTest test,
         BlockPos pos,
         Level level,
         Map<Direction, BlockState> neighborCache,
         Optional<IPositionRuleTest> extraCheck,
         Supplier<Holder<Biome>> biome,
         Direction dir
      ) {
         BlockPos target = pos.relative(dir);
         BlockState state = neighborCache.computeIfAbsent(dir, p -> level.getBlockState(target));
         return !test.test(state, level.random) ? true : extraCheck.isPresent() && !extraCheck.get().test(biome, target, level);
      }
   }
}

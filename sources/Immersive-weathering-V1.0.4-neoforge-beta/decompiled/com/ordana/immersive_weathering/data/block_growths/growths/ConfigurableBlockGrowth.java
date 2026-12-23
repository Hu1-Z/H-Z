package com.ordana.immersive_weathering.data.block_growths.growths;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ordana.immersive_weathering.data.block_growths.BlockPair;
import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.data.block_growths.area_condition.AreaCondition;
import com.ordana.immersive_weathering.data.position_tests.IPositionRuleTest;
import com.ordana.immersive_weathering.mixins.accessors.RandomBlockMatchTestAccessor;
import com.ordana.immersive_weathering.util.StrOpt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.SimpleWeightedRandomList.Builder;
import net.minecraft.util.random.WeightedEntry.Wrapper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import org.jetbrains.annotations.Nullable;

public class ConfigurableBlockGrowth implements IBlockGrowth {
   public static final ConfigurableBlockGrowth EMPTY = new ConfigurableBlockGrowth(
      List.of(),
      1.0F,
      AlwaysTrueTest.INSTANCE,
      AreaCondition.EMPTY,
      List.of(),
      Optional.of(HolderSet.direct(new Holder[]{Holder.direct(Blocks.AIR)})),
      List.of(),
      false,
      false
   );
   public static final Codec<ConfigurableBlockGrowth> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            StrOpt.of(TickSource.CODEC.listOf(), "tick_sources", List.of(TickSource.BLOCK_TICK)).forGetter(ConfigurableBlockGrowth::getTickSources),
            Codec.FLOAT.fieldOf("growth_chance").forGetter(ConfigurableBlockGrowth::getGrowthChance),
            RuleTest.CODEC.fieldOf("replacing_target").forGetter(ConfigurableBlockGrowth::getTargetPredicate),
            StrOpt.of(AreaCondition.CODEC, "area_condition", AreaCondition.EMPTY).forGetter(ConfigurableBlockGrowth::getAreaCondition),
            ConfigurableBlockGrowth.DirectionalList.CODEC.listOf().fieldOf("growth_for_face").forGetter(ConfigurableBlockGrowth::encodeRandomLists),
            StrOpt.of(RegistryCodecs.homogeneousList(Registries.BLOCK), "owners").forGetter(b -> Optional.ofNullable(b.owners)),
            StrOpt.of(IPositionRuleTest.CODEC.listOf(), "position_predicates", List.of()).forGetter(ConfigurableBlockGrowth::getPositionTests),
            StrOpt.of(Codec.BOOL, "target_self", false).forGetter(ConfigurableBlockGrowth::targetSelf),
            StrOpt.of(Codec.BOOL, "destroy_target", false).forGetter(ConfigurableBlockGrowth::destroyTarget)
         )
         .apply(instance, ConfigurableBlockGrowth::new)
   );
   @Nullable
   private final HolderSet<Block> owners;
   private final List<TickSource> tickSources;
   private final float growthChance;
   private final RuleTest targetPredicate;
   private final SimpleWeightedRandomList<Direction> growthForDirection;
   private final Map<Direction, SimpleWeightedRandomList<BlockPair>> blockGrowths;
   private final Set<Block> possibleBlocks;
   private final List<IPositionRuleTest> positionTests;
   private final boolean targetSelf;
   private final boolean destroyTarget;
   private final int maxRange;
   private final AreaCondition areaCondition;

   public ConfigurableBlockGrowth(
      List<TickSource> sources,
      float growthChance,
      RuleTest targetPredicate,
      AreaCondition areaCheck,
      List<ConfigurableBlockGrowth.DirectionalList> growthForDirection,
      Optional<HolderSet<Block>> owners,
      List<IPositionRuleTest> biomePredicates,
      Boolean targetSelf,
      Boolean destroyTarget
   ) {
      this.tickSources = sources;
      this.growthChance = growthChance;
      this.owners = owners.orElse(null);
      this.positionTests = biomePredicates;
      this.targetPredicate = targetPredicate;
      Builder<Direction> dirBuilder = SimpleWeightedRandomList.builder();
      com.google.common.collect.ImmutableMap.Builder<Direction, SimpleWeightedRandomList<BlockPair>> growthBuilder = new com.google.common.collect.ImmutableMap.Builder();
      com.google.common.collect.ImmutableSet.Builder<Block> blockBuilder = new com.google.common.collect.ImmutableSet.Builder();

      for (ConfigurableBlockGrowth.DirectionalList randomBlockList : growthForDirection) {
         if (randomBlockList.direction.isEmpty()) {
            dirBuilder = SimpleWeightedRandomList.builder();
            growthBuilder = new com.google.common.collect.ImmutableMap.Builder();
            blockBuilder = new com.google.common.collect.ImmutableSet.Builder();
            this.decodeRandomList(Direction.UP, dirBuilder, growthBuilder, blockBuilder, randomBlockList);

            for (Direction d : Direction.values()) {
               if (d != Direction.UP) {
                  growthBuilder.put(d, randomBlockList.randomList);
                  dirBuilder.add(d, 1);
               }
            }
            break;
         }

         this.decodeRandomList(randomBlockList.direction.get(), dirBuilder, growthBuilder, blockBuilder, randomBlockList);
      }

      this.growthForDirection = dirBuilder.build();
      this.blockGrowths = growthBuilder.build();
      this.possibleBlocks = blockBuilder.build();
      this.areaCondition = areaCheck;
      this.maxRange = this.areaCondition.getMaxRange();
      this.targetSelf = targetSelf;
      this.destroyTarget = destroyTarget;
   }

   private void decodeRandomList(
      Direction direction,
      Builder<Direction> dirBuilder,
      com.google.common.collect.ImmutableMap.Builder<Direction, SimpleWeightedRandomList<BlockPair>> growthBuilder,
      com.google.common.collect.ImmutableSet.Builder<Block> blockBuilder,
      ConfigurableBlockGrowth.DirectionalList v
   ) {
      int weight = v.weight.orElse(1);
      dirBuilder.add(direction, weight);
      growthBuilder.put(direction, v.randomList);
      v.randomList.unwrap().stream().<BlockPair>map(Wrapper::data).forEach(o -> {
         BlockState f = (BlockState)o.getFirst();
         if (f != null) {
            blockBuilder.add(f.getBlock());
         }

         BlockState s = (BlockState)o.getFirst();
         if (s != null) {
            blockBuilder.add(s.getBlock());
         }
      });
   }

   public List<ConfigurableBlockGrowth.DirectionalList> encodeRandomLists() {
      List<ConfigurableBlockGrowth.DirectionalList> list = new ArrayList<>();

      for (Wrapper<Direction> e : this.growthForDirection.unwrap()) {
         Optional<Direction> dir;
         Optional<Integer> weight;
         if (this.growthForDirection.unwrap().size() == 1) {
            dir = Optional.empty();
            weight = Optional.empty();
         } else {
            dir = Optional.of((Direction)e.data());
            weight = Optional.of(e.getWeight().asInt());
         }

         list.add(new ConfigurableBlockGrowth.DirectionalList(dir, weight, this.blockGrowths.get(e.data())));
      }

      return list;
   }

   public RuleTest getTargetPredicate() {
      return this.targetPredicate;
   }

   public AreaCondition getAreaCondition() {
      return this.areaCondition;
   }

   public Set<Block> getPossibleBlocks() {
      return this.possibleBlocks;
   }

   public boolean targetSelf() {
      return this.targetSelf;
   }

   public boolean destroyTarget() {
      return this.destroyTarget;
   }

   public List<IPositionRuleTest> getPositionTests() {
      return this.positionTests;
   }

   public List<TickSource> getTickSources() {
      return this.tickSources;
   }

   public boolean isEmpty() {
      return this.possibleBlocks.isEmpty();
   }

   private boolean canGrow(BlockPos pos, Level level, Supplier<Holder<Biome>> biome) {
      if (this.growthChance == 0.0F) {
         return false;
      }

      if (level.random.nextFloat() < this.growthChance) {
         for (IPositionRuleTest positionTest : this.positionTests) {
            if (!positionTest.test(biome, pos, level)) {
               return false;
            }
         }

         return PlatHelper.isAreaLoaded(level, pos, this.maxRange);
      } else {
         return false;
      }
   }

   public float getGrowthChance() {
      return this.growthChance;
   }

   @Nullable
   @Override
   public Iterable<Block> getOwners() {
      return this.owners == null ? null : this.owners.stream().<Block>map(Holder::value).collect(Collectors.toList());
   }

   @Override
   public void tryGrowing(BlockPos pos, BlockState self, ServerLevel level, Supplier<Holder<Biome>> biome) {
      if (this.canGrow(pos, level, biome)) {
         Direction dir = this.growthForDirection.getRandomValue(level.random).orElse(Direction.UP);
         RandomSource seed = RandomSource.create(Mth.getSeed(pos));
         BlockPos targetPos = this.targetSelf ? pos : pos.relative(dir);
         BlockState target = level.getBlockState(targetPos);
         if (this.targetSelf || this.targetPredicate.test(target, seed)) {
            if (this.targetSelf && this.targetPredicate instanceof RandomBlockMatchTestAccessor rbm && seed.nextFloat() >= rbm.getProbability()) {
               return;
            }

            SimpleWeightedRandomList<BlockPair> l = this.blockGrowths.get(dir);
            if (l != null) {
               BlockPair toPlace = (BlockPair)l.getRandomValue(level.random).orElse(null);
               if (toPlace != null && ((BlockState)toPlace.getFirst()).canSurvive(level, targetPos)) {
                  BlockPos targetPos2 = null;
                  BlockState target2 = null;
                  boolean db = toPlace.isDouble();
                  if (db) {
                     targetPos2 = targetPos.relative(dir);
                     target2 = level.getBlockState(targetPos2);
                     seed = RandomSource.create(Mth.getSeed(pos));
                     if (!this.targetPredicate.test(target2, seed)) {
                        return;
                     }
                  }

                  if (this.areaCondition.test(pos, level, this)) {
                     if (this.destroyTarget) {
                        level.destroyBlock(targetPos, true);
                     }

                     level.setBlockAndUpdate(targetPos, this.getStateToPlace((BlockState)toPlace.getFirst(), target, level, targetPos));
                     if (db) {
                        if (this.destroyTarget) {
                           level.destroyBlock(targetPos2, true);
                        }

                        level.setBlockAndUpdate(targetPos2, this.getStateToPlace((BlockState)toPlace.getSecond(), target2, level, pos));
                     }
                  }
               }
            }
         }
      }
   }

   private BlockState getStateToPlace(BlockState toPlace, BlockState target, Level level, BlockPos pos) {
      return toPlace.hasProperty(BlockStateProperties.WATERLOGGED) && target.getFluidState().is(FluidTags.WATER)
         ? (BlockState)toPlace.setValue(BlockStateProperties.WATERLOGGED, true)
         : Block.updateFromNeighbourShapes(toPlace, level, pos);
   }

   public record DirectionalList(Optional<Direction> direction, Optional<Integer> weight, SimpleWeightedRandomList<BlockPair> randomList) {
      public static final Codec<ConfigurableBlockGrowth.DirectionalList> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               StrOpt.of(Direction.CODEC, "direction").forGetter(ConfigurableBlockGrowth.DirectionalList::direction),
               StrOpt.of(Codec.INT, "weight").forGetter(ConfigurableBlockGrowth.DirectionalList::weight),
               SimpleWeightedRandomList.wrappedCodec(BlockPair.CODEC).fieldOf("growth").forGetter(ConfigurableBlockGrowth.DirectionalList::randomList)
            )
            .apply(instance, ConfigurableBlockGrowth.DirectionalList::new)
      );
   }
}

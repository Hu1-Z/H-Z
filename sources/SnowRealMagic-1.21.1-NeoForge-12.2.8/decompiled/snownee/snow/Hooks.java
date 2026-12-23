package snownee.snow;

import com.google.common.collect.Lists;
import com.mojang.serialization.MapDecoder;
import java.util.List;
import java.util.Map.Entry;
import java.util.function.BiPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.jetbrains.annotations.Nullable;
import snownee.snow.block.SRMSnowLayerBlock;
import snownee.snow.block.SnowVariant;
import snownee.snow.block.entity.SnowBlockEntity;
import snownee.snow.convert.BlockConverter;
import snownee.snow.mixin.BlockBehaviourAccess;
import snownee.snow.network.SSnowLandEffectPacket;
import snownee.snow.util.CommonProxy;

public final class Hooks {
   private static final MapDecoder<ResourceLocation> BLOCK_ENTITY_ID = ResourceLocation.CODEC.fieldOf("id");

   private Hooks() {
   }

   public static void placeFeatureExtra(Biome biome, WorldGenLevel level, BlockPos pos, BlockPos belowPos) {
      if (SnowCommonConfig.replaceWorldFeature && SnowCommonConfig.placeSnowOnBlockNaturally && SnowCommonConfig.canPlaceSnowInBlock()) {
         if ((SnowCommonConfig.worldGenSnowAndFreezeEverywhere || !biome.warmEnoughToRain(pos))
            && level.getBrightness(LightLayer.BLOCK, pos) <= SnowCommonConfig.snowSpawnMaxLightLevel) {
            BlockState blockstate = level.getBlockState(pos);
            if (blockstate.isAir()) {
               BlockState belowState = level.getBlockState(belowPos);
               boolean converted = convert(level, belowPos, belowState, 1, 2, true);
               if (!blocksRain(level, belowPos, belowState)) {
                  convertBelow(level, belowPos, 2, true);
               }

               if (converted) {
                  return;
               }
            }

            if (canSnowSurvive(level, pos)) {
               if (convert(level, pos, blockstate, 1, 2, true)) {
                  blockstate = level.getBlockState(belowPos);
                  if (blockstate.hasProperty(BlockStateProperties.SNOWY)) {
                     level.setBlock(belowPos, (BlockState)blockstate.setValue(BlockStateProperties.SNOWY, true), 2);
                  }
               }
            }
         }
      }
   }

   @Deprecated
   public static boolean canSnowSurvive(BlockState blockState, BlockGetter level, BlockPos pos) {
      try {
         return Blocks.SNOW.defaultBlockState().canSurvive((LevelReader)level, pos);
      } catch (Exception e) {
         return false;
      }
   }

   public static boolean canSnowSurvive(LevelReader level, BlockPos pos) {
      return Blocks.SNOW.defaultBlockState().canSurvive(level, pos);
   }

   private static boolean blocksRain(LevelReader level, BlockPos pos, BlockState state) {
      return state.isFaceSturdy(level, pos, Direction.UP) || Block.isFaceFull(state.getCollisionShape(level, pos, CollisionContext.empty()), Direction.DOWN);
   }

   public static void convertBelow(LevelAccessor level, BlockPos pos, int flags, boolean canConvert) {
      MutableBlockPos mutablePos = pos.mutable();

      for (int i = 0; i < 5; i++) {
         mutablePos.move(Direction.DOWN);
         if (level.getBrightness(LightLayer.BLOCK, mutablePos) > SnowCommonConfig.snowSpawnMaxLightLevel) {
            break;
         }

         BlockState state = level.getBlockState(mutablePos);
         convert(level, mutablePos, state, 1, flags, canConvert);
         if (blocksRain(level, mutablePos, state)) {
            break;
         }
      }
   }

   public static boolean shouldSnowIgnoringTemperature(LevelReader level, BlockPos pos) {
      if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
         return false;
      }

      if (level.getBrightness(LightLayer.BLOCK, pos) > SnowCommonConfig.snowSpawnMaxLightLevel) {
         return false;
      }

      BlockState blockState = level.getBlockState(pos);
      return (blockState.isAir() || blockState.is(Blocks.SNOW)) && Blocks.SNOW.defaultBlockState().canSurvive(level, pos);
   }

   public static boolean shouldFreezeIgnoringTemperature(LevelReader level, BlockPos pos) {
      if (pos.getY() < level.getMinBuildHeight() || pos.getY() >= level.getMaxBuildHeight()) {
         return false;
      }

      if (level.getBrightness(LightLayer.BLOCK, pos) > SnowCommonConfig.snowSpawnMaxLightLevel) {
         return false;
      }

      BlockState blockState = level.getBlockState(pos);
      FluidState fluidState = level.getFluidState(pos);
      return fluidState.getType() == Fluids.WATER && blockState.getBlock() instanceof LiquidBlock;
   }

   public static boolean canContainState(BlockState blockState) {
      return CoreModule.CONVERTERS.of(blockState) != null;
   }

   public static boolean convert(LevelAccessor level, BlockPos pos, BlockState blockState, int layers, int flags, boolean canConvert) {
      return convert(level, pos, blockState, layers, flags, canConvert, true);
   }

   public static boolean convert(LevelAccessor level, BlockPos pos, BlockState blockState, int layers, int flags, boolean canConvert, boolean checkSurvive) {
      BlockState newState = getSnowBlockFor(level, pos, blockState, layers, canConvert);
      if (newState == null) {
         return false;
      }

      if (checkSurvive && !newState.canSurvive(level, pos)) {
         return false;
      }

      level.setBlock(pos, newState, flags);
      SRMSnowLayerBlock.setContainedState(level, pos, blockState);
      processFancyOverlay(level, pos, ItemStack.EMPTY);
      return true;
   }

   public static void processFancyOverlay(LevelAccessor level, BlockPos pos, ItemStack itemStack) {
      if (!itemStack.has(DataComponents.BLOCK_ENTITY_DATA) && level.getBlockEntity(pos) instanceof SnowBlockEntity be && !be.options.renderOverlay) {
         if (SnowCommonConfig.fancySnowOnUpperSlab && level.getBlockState(pos.below()).getBlock() instanceof SlabBlock) {
            be.options.renderOverlay = true;
            be.setChanged();
         }
      }
   }

   @Nullable
   public static BlockState getSnowBlockFor(LevelAccessor level, BlockPos pos, BlockState blockState, int layers, boolean canConvert) {
      if (!SnowCommonConfig.restoreOriginalBlocks
         && !blockState.hasBlockEntity()
         && blockState.getFluidState().isEmpty()
         && !blockState.is(CoreModule.NOT_CONTAINABLES)) {
         if (blockState.isAir() || canConvert && SnowCommonConfig.canPlaceSnowInBlock()) {
            BlockConverter converter = CoreModule.CONVERTERS.of(blockState);
            if (converter == null) {
               return null;
            }

            blockState = converter.convert(level, pos, blockState, layers);
            if (blockState.hasProperty(SnowVariant.OPTIONAL_LAYERS)) {
               blockState = (BlockState)blockState.setValue(SnowVariant.OPTIONAL_LAYERS, layers);
               BlockPos posDown = pos.below();
               BlockState stateDown = level.getBlockState(posDown);
               blockState = blockState.updateShape(Direction.DOWN, stateDown, level, pos, posDown);
            } else if (blockState.hasProperty(SnowLayerBlock.LAYERS)) {
               blockState = (BlockState)blockState.setValue(SnowLayerBlock.LAYERS, layers);
            }

            return blockState;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static <T extends Comparable<T>> boolean hasAllProperties(BlockState oldState, BlockState newState) {
      for (Entry<Property<?>, Comparable<?>> entry : newState.getValues().entrySet()) {
         Property<T> property = (Property<T>)entry.getKey();
         if (property != SnowVariant.OPTIONAL_LAYERS && !oldState.hasProperty(property)) {
            return false;
         }
      }

      return true;
   }

   public static <T extends Comparable<T>> BlockState copyProperties(BlockState oldState, BlockState newState) {
      for (Entry<Property<?>, Comparable<?>> entry : oldState.getValues().entrySet()) {
         Property<T> property = (Property<T>)entry.getKey();
         newState = (BlockState)newState.trySetValue(property, (Comparable)property.getValueClass().cast(entry.getValue()));
      }

      return newState;
   }

   public static boolean placeLayersOn(
      Level level, BlockPos pos, int layers, boolean fallingEffect, BlockPlaceContext useContext, boolean playSound, boolean canConvert
   ) {
      layers = Mth.clamp(layers, 1, 8);
      BlockState state = level.getBlockState(pos);
      int originLayers = 0;
      if (state.hasProperty(SnowLayerBlock.LAYERS)) {
         originLayers = (Integer)state.getValue(SnowLayerBlock.LAYERS);
         level.setBlockAndUpdate(pos, (BlockState)state.setValue(SnowLayerBlock.LAYERS, Mth.clamp(originLayers + layers, 1, 8)));
      } else if (state.hasProperty(SnowVariant.OPTIONAL_LAYERS)) {
         originLayers = (Integer)state.getValue(SnowVariant.OPTIONAL_LAYERS);
         if (originLayers == 0 && !canSnowSurvive(level, pos)) {
            return false;
         }

         level.setBlockAndUpdate(pos, (BlockState)state.setValue(SnowVariant.OPTIONAL_LAYERS, Mth.clamp(originLayers + layers, 1, 8)));
      } else {
         if (!state.canSurvive(level, pos) || !canConvert && !state.canBeReplaced(useContext)) {
            return false;
         }

         if (!convert(level, pos, state, layers, 3, canConvert)) {
            return false;
         }
      }

      BlockState newState = level.getBlockState(pos);
      Block.pushEntitiesUp(state, newState, level, pos);
      if (fallingEffect) {
         new SSnowLandEffectPacket(pos, (byte)originLayers, (byte)layers).sendToAround((ServerLevel)level);
      } else if (playSound) {
         SoundType soundtype = ((BlockBehaviourAccess)Blocks.SNOW).callGetSoundType(Blocks.SNOW.defaultBlockState());
         level.playSound(null, pos, soundtype.getPlaceSound(), SoundSource.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
      }

      if (originLayers + layers > 8) {
         pos = pos.above();
         newState = level.getBlockState(pos);
         useContext = BlockPlaceContext.at(useContext, pos, Direction.UP);
         if (canSnowSurvive(level, pos) && newState.canBeReplaced(useContext)) {
            placeLayersOn(level, pos, layers - (8 - originLayers), fallingEffect, useContext, playSound, canConvert);
         }
      }

      return true;
   }

   public static boolean canFallThrough(BlockState state, Level level, BlockPos pos) {
      return state.getBlock() instanceof SnowVariant snow && snow.srm$maxLayers(state, level, pos) == 8 && snow.srm$layers(state, level, pos) < 8
         ? true
         : FallingBlock.isFree(state) && state.getCollisionShape(level, pos).isEmpty();
   }

   public static void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      randomTick(state, level, pos, random, 0.125F);
   }

   public static void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, float chance) {
      if (chance == 1.0F || !(random.nextFloat() > chance)) {
         Holder<Biome> biome = level.getBiome(pos);
         SnowVariant snow = (SnowVariant)state.getBlock();
         int layers = snow.srm$layers(state, level, pos);
         boolean meltByTemperature = false;
         boolean meltByBrightness = false;
         if (!SnowCommonConfig.snowNeverMelt) {
            if (layers != 8) {
               meltByBrightness = CommonProxy.blockLightEnoughToMelt(level, pos);
            } else {
               BlockPos above = pos.above();
               BlockState aboveState = level.getBlockState(above);
               boolean hasSnowLayerAbove = aboveState.getBlock() instanceof SnowVariant s && s.srm$layers(aboveState, level, above) > 0;
               if (hasSnowLayerAbove) {
                  return;
               }

               meltByBrightness = CommonProxy.blockLightEnoughToMelt(level, above);
            }

            meltByTemperature = CommonProxy.shouldMeltByTemperature(level, pos, biome, layers);
         }

         boolean melt = meltByTemperature || meltByBrightness;
         if (melt || !SnowCommonConfig.accumulationWinterOnly || CommonProxy.isWinter(level, pos, biome)) {
            boolean accumulate = false;
            if (layers < SnowCommonConfig.snowAccumulationMaxLayers
               && !meltByBrightness
               && level.isRaining()
               && CommonProxy.coldEnoughToSnow(level, pos, biome)
               && level.getHeightmapPos(Types.MOTION_BLOCKING, pos).getY() <= pos.getY()) {
               accumulate = CommonProxy.snowAccumulationNow(level);
            }

            if (accumulate) {
               if (!level.getBlockState(pos.below()).is(CoreModule.CANNOT_ACCUMULATE_ON)) {
                  accumulate(
                     level,
                     pos,
                     state,
                     (w, p) -> {
                        if (SnowCommonConfig.snowAccumulationMaxLayers < 9 && w.getBlockState(p.below()).getBlock() instanceof SnowLayerBlock) {
                           return false;
                        } else {
                           return SnowCommonConfig.snowSpawnMaxLightLevel < 15
                                 && w.getBrightness(LightLayer.BLOCK, p) > SnowCommonConfig.snowSpawnMaxLightLevel
                              ? false
                              : CommonProxy.coldEnoughToSnow(w, p, w.getBiome(p));
                        }
                     },
                     true
                  );
               }
            } else if (melt) {
               accumulate(level, pos, state, (w, p) -> !(w.getBlockState(p.above()).getBlock() instanceof SnowLayerBlock), false);
            }
         }
      }
   }

   private static void accumulate(
      ServerLevel level, BlockPos centerPos, BlockState centerState, BiPredicate<LevelAccessor, BlockPos> filter, boolean accumulate
   ) {
      if (!SnowCommonConfig.smoothAccumulation) {
         accumulateSingle(level, centerPos, centerState, accumulate);
      } else {
         SnowVariant centerSnowVariant = (SnowVariant)centerState.getBlock();
         int i = centerSnowVariant.srm$layers(centerState, level, centerPos);
         MutableBlockPos pos = centerPos.mutable();

         for (int j = 0; j < 8; j++) {
            int k = j / 2;
            Direction direction = Direction.from2DDataValue(k);
            pos.setWithOffset(centerPos, direction);
            if (j % 2 == 1) {
               pos.move(direction);
            }

            if (level.isLoaded(pos) && filter.test(level, pos)) {
               BlockState state = level.getBlockState(pos);
               BlockPos height = level.getHeightmapPos(Types.MOTION_BLOCKING, pos);
               if ((height.getY() == pos.getY() || height.getY() == pos.getY() + 1 && state.getBlock() instanceof SnowVariant) && canSnowSurvive(level, pos)) {
                  int l;
                  if (state.getBlock() instanceof SnowVariant snowVariant) {
                     l = snowVariant.srm$layers(state, level, pos);
                     if (accumulate) {
                        if (l >= snowVariant.srm$maxLayers(state, level, pos)
                           || level.getBlockState(pos.move(Direction.DOWN)).is(CoreModule.CANNOT_ACCUMULATE_ON)) {
                           continue;
                        }

                        pos.move(Direction.UP);
                     }
                  } else {
                     if (accumulate && !SnowCommonConfig.canPlaceSnowInBlock() && !state.isAir()) {
                        continue;
                     }

                     l = 0;
                  }

                  if (accumulate ? i > l : i < l) {
                     accumulateSingle(level, pos, state, accumulate);
                     return;
                  }
               }
            }
         }

         accumulateSingle(level, centerPos, centerState, accumulate);
      }
   }

   private static void accumulateSingle(ServerLevel level, BlockPos pos, BlockState state, boolean accumulate) {
      if (accumulate) {
         placeLayersOn(
            level,
            pos,
            1,
            false,
            new DirectionalPlaceContext(level, pos, Direction.UP, ItemStack.EMPTY, Direction.DOWN),
            false,
            SnowCommonConfig.placeSnowOnBlockNaturally
         );
      } else {
         SnowVariant snowVariant = (SnowVariant)state.getBlock();
         level.setBlockAndUpdate(pos, snowVariant.srm$decreaseLayer(state, level, pos, false));
      }
   }

   public static boolean isSnowySetting(BlockState blockState) {
      if (!blockState.is(CoreModule.SNOWY_SETTING)) {
         return false;
      } else {
         return blockState.hasProperty(SnowVariant.OPTIONAL_LAYERS) ? (Integer)blockState.getValue(SnowVariant.OPTIONAL_LAYERS) != 0 : true;
      }
   }

   public static boolean canBeReplaced(BlockState blockState, BlockPlaceContext context) {
      boolean opt = false;
      int i;
      if (blockState.hasProperty(SnowVariant.OPTIONAL_LAYERS)) {
         i = (Integer)blockState.getValue(SnowVariant.OPTIONAL_LAYERS);
         opt = true;
      } else {
         if (!blockState.hasProperty(SnowLayerBlock.LAYERS)) {
            throw new IllegalStateException("Invalid block state: " + blockState);
         }

         i = (Integer)blockState.getValue(SnowLayerBlock.LAYERS);
      }

      if (i == 8) {
         return false;
      } else if (!context.getItemInHand().is(Items.SNOW)) {
         return !((SnowVariant)blockState.getBlock()).srm$getRaw(blockState, context.getLevel(), context.getClickedPos()).isAir()
            ? false
            : SnowCommonConfig.snowAlwaysReplaceable || i == 1;
      } else {
         return i == 0
            ? canSnowSurvive(context.getLevel(), context.getClickedPos())
            : opt || context.replacingClickedOnBlock() || context.getClickedFace() == Direction.UP;
      }
   }

   public static BlockState getStateForPlacement(Block block, BlockPlaceContext context, @Nullable BlockState originalState) {
      if (SnowCommonConfig.restoreOriginalBlocks) {
         return originalState;
      }

      Level level = context.getLevel();
      BlockPos pos = context.getClickedPos();
      if (block == Blocks.SNOW) {
         BlockState state = level.getBlockState(pos);
         if (state.hasProperty(SnowLayerBlock.LAYERS)) {
            int i = (Integer)state.getValue(SnowLayerBlock.LAYERS);
            return (BlockState)state.setValue(SnowLayerBlock.LAYERS, Math.min(8, i + 1));
         }

         if (state.hasProperty(SnowVariant.OPTIONAL_LAYERS)) {
            int i = (Integer)state.getValue(SnowVariant.OPTIONAL_LAYERS);
            return (BlockState)state.setValue(SnowVariant.OPTIONAL_LAYERS, Math.min(8, i + 1));
         }

         if (SnowCommonConfig.fancySnowOnUpperSlab) {
            BlockState stateBelow = level.getBlockState(pos.below());
            if (stateBelow.getBlock() instanceof SlabBlock) {
               return CoreModule.SNOW_BLOCK.defaultBlockState();
            }
         }
      }

      CustomData blockEntityData = (CustomData)context.getItemInHand().get(DataComponents.BLOCK_ENTITY_DATA);
      if (originalState != null && blockEntityData != null) {
         ResourceLocation id = (ResourceLocation)blockEntityData.read(BLOCK_ENTITY_ID).result().orElse(null);
         if (originalState.canSurvive(level, pos) && (CoreModule.TILE.key().equals(id) || CoreModule.TEXTURE_TILE.key().equals(id))) {
            return getSnowBlockFor(level, pos, (BlockState)originalState.trySetValue(BlockStateProperties.WATERLOGGED, false), 1, true);
         }
      }

      return originalState;
   }

   public static boolean canPlaceAt(Level level, BlockPos pos) {
      BlockState snowBlock = getSnowBlockFor(level, pos, level.getBlockState(pos), 1, true);
      return snowBlock != null && snowBlock.canSurvive(level, pos);
   }

   public static boolean useSnowWithItem(
      ItemStack itemStack,
      BlockState blockState,
      Level level,
      BlockPos pos,
      Player player,
      InteractionHand interactionHand,
      BlockHitResult hitResult,
      SnowVariant snowVariant
   ) {
      Block block = Block.byItem(itemStack.getItem());
      if (block != Blocks.AIR && snowVariant.srm$getRaw(blockState, level, pos).isAir()) {
         BlockPlaceContext context = new BlockPlaceContext(player, interactionHand, itemStack, hitResult);
         if (!context.replacingClickedOnBlock()) {
            return false;
         }

         BlockState state2 = block.getStateForPlacement(context);
         if (state2 != null && canContainState(state2) && state2.canSurvive(level, pos)) {
            if (!level.isClientSide) {
               int i = (Integer)blockState.getValue(SnowLayerBlock.LAYERS);
               boolean hasOverlay = false;
               if (i != 0 && level.getBlockEntity(pos) instanceof SnowBlockEntity be) {
                  hasOverlay = be.options.renderOverlay;
               }

               level.setBlock(pos, state2, 35);
               block.setPlacedBy(level, pos, state2, player, context.getItemInHand());
               if (placeLayersOn(level, pos, i, false, context, true, true)) {
                  if (!player.isCreative()) {
                     context.getItemInHand().shrink(1);
                  }

                  if (hasOverlay && level.getBlockEntity(pos) instanceof SnowBlockEntity be) {
                     be.options.renderOverlay = true;
                  }
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isFallable(BlockState blockState) {
      return SnowCommonConfig.snowGravity && (blockState.is(Blocks.SNOW) || blockState.is(CoreModule.SNOW_TAG));
   }

   public static void restoreOriginalBlocks(LevelChunk chunk) {
      Level level = chunk.getLevel();
      if (SnowCommonConfig.restoreOriginalBlocks && !level.isClientSide && level.getServer() != null && !chunk.getBlockEntities().isEmpty()) {
         List<BlockEntity> blockEntities = Lists.newArrayList();

         for (BlockEntity be : chunk.getBlockEntities().values()) {
            BlockState blockState = be.getBlockState();
            if (blockState.getBlock() instanceof SnowVariant) {
               blockEntities.add(be);
            }
         }

         if (!blockEntities.isEmpty()) {
            level.getServer().tell(new TickTask(0, () -> {
               for (BlockEntity bex : blockEntities) {
                  Level level1 = bex.getLevel();
                  if (!bex.isRemoved() && level1 != null) {
                     BlockState blockStatex = bex.getBlockState();
                     BlockPos pos = bex.getBlockPos();
                     BlockState raw = ((SnowVariant)blockStatex.getBlock()).srm$getRaw(blockStatex, level1, pos);
                     if (raw.isAir()) {
                        raw = ((SnowVariant)blockStatex.getBlock()).srm$getSnowState(blockStatex, level1, pos);
                     }

                     level1.setBlock(pos, raw, 20);
                     BlockPos below = pos.below();
                     BlockState belowState = level1.getBlockState(below);
                     if (belowState.hasProperty(BlockStateProperties.SNOWY) && (Boolean)belowState.getValue(BlockStateProperties.SNOWY)) {
                        level1.setBlock(below, (BlockState)belowState.setValue(BlockStateProperties.SNOWY, false), 20);
                     }
                  }
               }
            }));
         }
      }
   }
}

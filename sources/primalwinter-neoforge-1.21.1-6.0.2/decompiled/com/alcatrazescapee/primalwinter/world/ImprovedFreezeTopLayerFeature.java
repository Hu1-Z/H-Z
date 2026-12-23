package com.alcatrazescapee.primalwinter.world;

import com.alcatrazescapee.primalwinter.blocks.PrimalWinterBlocks;
import com.alcatrazescapee.primalwinter.platform.XPlatform;
import com.alcatrazescapee.primalwinter.util.PrimalWinterBlockTags;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class ImprovedFreezeTopLayerFeature extends Feature<NoneFeatureConfiguration> {
   public ImprovedFreezeTopLayerFeature(Codec<NoneFeatureConfiguration> codec) {
      super(codec);
   }

   public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
      WorldGenLevel level = context.level();
      BlockPos pos = context.origin();
      MutableBlockPos cursor = new MutableBlockPos();
      int maxY = 0;

      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            int y = level.getHeight(Types.MOTION_BLOCKING, pos.getX() + x, pos.getZ() + z);
            if (maxY < y) {
               maxY = y;
            }
         }
      }

      int[] skyLights = new int[256];
      int[] prevSkyLights = new int[256];
      Arrays.fill(prevSkyLights, 7);

      for (int y = maxY; y >= 0; y--) {
         for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
               cursor.set(pos.getX() + x, y, pos.getZ() + z);
               int index = x + 16 * z;
               int skyLight = prevSkyLights[index];
               BlockState state = level.getBlockState(cursor);
               if (state.isAir()) {
                  skyLights[index] = prevSkyLights[index];
                  this.extendSkyLights(skyLights, x, z);
               }

               if (skyLight > 0) {
                  this.placeSnowAndIce(level, cursor, state, context.random(), skyLight);
               }
            }
         }

         boolean hasSkyLight = false;

         for (int i = 0; i < 256; i++) {
            if (skyLights[i] > 0) {
               hasSkyLight = true;
               break;
            }
         }

         if (!hasSkyLight) {
            break;
         }

         System.arraycopy(skyLights, 0, prevSkyLights, 0, skyLights.length);
         Arrays.fill(skyLights, 0);
      }

      return true;
   }

   private void extendSkyLights(int[] skyLights, int startX, int startZ) {
      List<Vec3i> positions = new ArrayList<>();
      Set<Vec3i> visited = new HashSet<>();
      positions.add(new Vec3i(startX, skyLights[startX + 16 * startZ], startZ));
      visited.add(new Vec3i(startX, 0, startZ));

      while (!positions.isEmpty()) {
         Vec3i position = positions.removeFirst();

         for (Direction direction : Plane.HORIZONTAL) {
            int nextX = position.getX() + direction.getStepX();
            int nextZ = position.getZ() + direction.getStepZ();
            int nextSkyLight = position.getY() - 1;
            if (nextX >= 0 && nextX < 16 && nextZ >= 0 && nextZ < 16 && skyLights[nextX + 16 * nextZ] < nextSkyLight) {
               Vec3i nextVisited = new Vec3i(nextX, 0, nextZ);
               if (!visited.contains(nextVisited)) {
                  skyLights[nextX + 16 * nextZ] = nextSkyLight;
                  positions.add(new Vec3i(nextX, nextSkyLight, nextZ));
                  visited.add(nextVisited);
               }
            }
         }
      }
   }

   private void placeSnowAndIce(WorldGenLevel level, BlockPos pos, BlockState state, RandomSource random, int skyLight) {
      FluidState fluidState = level.getFluidState(pos);
      BlockPos posDown = pos.below();
      BlockState stateDown = level.getBlockState(posDown);
      this.replaceWith(PrimalWinterBlocks.SNOWY_SPECIAL_TERRAIN_BLOCKS, level, posDown, stateDown);
      if (fluidState.getType() != Fluids.WATER || !(state.getBlock() instanceof LiquidBlock) && !this.canBeReplacedWithSnow(state)) {
         if (fluidState.getType() == Fluids.LAVA && state.getBlock() instanceof LiquidBlock) {
            level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 2);
         } else if (Blocks.SNOW.defaultBlockState().canSurvive(level, pos) && this.canBeReplacedWithSnow(state)) {
            BlockPos posUp = pos.above();
            if (state.getBlock() instanceof DoublePlantBlock && level.getBlockState(posUp).getBlock() == state.getBlock()) {
               level.removeBlock(posUp, false);
            }

            int layers;
            if (XPlatform.INSTANCE.config().enableSnowAccumulationDuringWorldgen.getAsBoolean()) {
               layers = Mth.clamp(skyLight - random.nextInt(3) - this.countExposedFaces(level, pos), 1, 7);
            } else {
               layers = 1;
            }

            this.replaceWith(PrimalWinterBlocks.SNOWY_TERRAIN_BLOCKS, level, posDown, stateDown);
            level.setBlock(pos, (BlockState)Blocks.SNOW.defaultBlockState().setValue(BlockStateProperties.LAYERS, layers), 3);
         } else if (this.canBeReplacedUnderneathWithSnowyBlock(state)) {
            this.replaceWith(PrimalWinterBlocks.SNOWY_TERRAIN_BLOCKS, level, posDown, stateDown);
         }
      } else {
         level.setBlock(pos, Blocks.ICE.defaultBlockState(), 2);
         if (!(state.getBlock() instanceof LiquidBlock)) {
            level.scheduleTick(pos, Blocks.ICE, 0);
         }
      }
   }

   private int countExposedFaces(WorldGenLevel level, BlockPos pos) {
      int count = 0;

      for (Direction direction : Plane.HORIZONTAL) {
         BlockPos posAt = pos.relative(direction);
         if (!level.getBlockState(posAt).isFaceSturdy(level, posAt, direction.getOpposite())) {
            count++;
         }
      }

      return count;
   }

   private void replaceWith(Map<Block, Supplier<Block>> blocks, WorldGenLevel level, BlockPos pos, BlockState state) {
      Supplier<Block> replacementSupplier = blocks.get(state.getBlock());
      if (replacementSupplier != null) {
         BlockState replacementState = replacementSupplier.get().defaultBlockState();
         level.setBlock(pos, replacementState, 2);
      }
   }

   private boolean canBeReplacedWithSnow(BlockState state) {
      return state.isAir() || state.is(PrimalWinterBlockTags.REPLACEABLE_WITH_SNOW);
   }

   private boolean canBeReplacedUnderneathWithSnowyBlock(BlockState state) {
      return state.is(PrimalWinterBlockTags.REPLACEABLE_WITH_SNOWY_BLOCK_UNDERNEATH);
   }
}

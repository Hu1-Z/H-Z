package com.duffopuffo.weatherglass.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import org.jetbrains.annotations.Nullable;

public final class RainExposure {
   public static final int REACH = 3;
   public static final int OPEN = 1;
   public static final int REACHED = 2;
   public static final int COLD = 4;
   public static final int RAINY = 8;
   public static final int DUSTY = 16;
   public static final int RED = 32;
   public static RainExposure.MeshBiomes meshBiomes = (view, pos) -> null;
   private static final int WALL = 0;
   private static final int OPEN_LANE = 1;
   private static final int SKY = 2;
   public static final int SKY_SEARCH = 8;

   private RainExposure() {
   }

   public static int check(BlockAndTintGetter view, BlockPos pos, Direction side) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return 0;
      }

      BlockPos front = pos.relative(side);
      if (closes(view, front)) {
         return 0;
      }

      int flags = 1;
      Holder<Biome> biome = meshBiomes.at(view, front);
      if (biome == null) {
         biome = level.getBiome(front);
      }

      Precipitation precipitation = ((Biome)biome.value()).getPrecipitationAt(front);
      if (precipitation == Precipitation.SNOW) {
         flags |= 4;
      } else if (precipitation == Precipitation.RAIN) {
         flags |= 8;
      } else if (biome.is(BiomeTags.IS_BADLANDS)) {
         flags |= 48;
      } else {
         if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling()) {
            return flags;
         }

         flags |= 16;
      }

      MutableBlockPos cell = front.mutable();

      for (int d = 1; d <= 3; d++) {
         if (d > 1) {
            cell.move(side);
         }

         int lane = lane(view, level, cell, false);
         if (lane == 2) {
            return flags | 2;
         }

         if (lane == 0) {
            return flags;
         }
      }

      return flags;
   }

   private static int lane(BlockAndTintGetter view, ClientLevel level, BlockPos cell, boolean glassBlocks) {
      BlockPos above = cell.above();
      boolean low = free(view.getBlockState(cell), glassBlocks);
      boolean high = free(view.getBlockState(above), glassBlocks);
      if (!low && !high) {
         return 0;
      }

      int sky = level.getHeight(Types.MOTION_BLOCKING, cell.getX(), cell.getZ());
      return (!low || cell.getY() < sky) && (!high || above.getY() < sky) ? 1 : 2;
   }

   private static boolean free(BlockState state, boolean glassBlocks) {
      return !blocksRain(state) && (!glassBlocks || !GlassBlocks.is(state));
   }

   public static boolean rainsOnTop(BlockAndTintGetter view, BlockPos pos) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level != null && level.getHeight(Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY() + 1) {
         Holder<Biome> biome = meshBiomes.at(view, pos);
         if (biome == null) {
            biome = level.getBiome(pos);
         }

         return ((Biome)biome.value()).getPrecipitationAt(pos.above()) == Precipitation.RAIN;
      } else {
         return false;
      }
   }

   public static boolean outside(BlockAndTintGetter view, BlockPos pos, Direction side) {
      int here = skyDistance(view, pos, side);
      return here <= 8 && here <= skyDistance(view, pos, side.getOpposite());
   }

   private static int skyDistance(BlockAndTintGetter view, BlockPos pos, Direction side) {
      ClientLevel level = Minecraft.getInstance().level;
      if (level == null) {
         return 9;
      }

      MutableBlockPos cell = pos.mutable();

      for (int d = 1; d <= 8; d++) {
         cell.move(side);
         if (d == 1 && closes(view, cell)) {
            return 9;
         }

         int lane = lane(view, level, cell, true);
         if (lane == 2) {
            return d;
         }

         if (lane == 0) {
            return 9;
         }
      }

      return 9;
   }

   public static int windowEdges(BlockAndTintGetter view, BlockPos pos, Direction side) {
      int mask = 0;
      if (!GlassBlocks.is(view.getBlockState(pos.above()))) {
         mask |= 1;
      }

      if (!GlassBlocks.is(view.getBlockState(pos.below()))) {
         mask |= 2;
      }

      if (!GlassBlocks.is(view.getBlockState(pos.relative(side.getClockWise())))) {
         mask |= 4;
      }

      if (!GlassBlocks.is(view.getBlockState(pos.relative(side.getCounterClockWise())))) {
         mask |= 8;
      }

      return mask;
   }

   private static boolean closes(BlockAndTintGetter view, BlockPos front) {
      BlockState state = view.getBlockState(front);
      return GlassBlocks.is(state) || state.isCollisionShapeFullBlock(view, front);
   }

   private static boolean blocksRain(BlockState state) {
      return Types.MOTION_BLOCKING.isOpaque().test(state);
   }

   @FunctionalInterface
   public interface MeshBiomes {
      @Nullable
      Holder<Biome> at(BlockAndTintGetter var1, BlockPos var2);
   }
}

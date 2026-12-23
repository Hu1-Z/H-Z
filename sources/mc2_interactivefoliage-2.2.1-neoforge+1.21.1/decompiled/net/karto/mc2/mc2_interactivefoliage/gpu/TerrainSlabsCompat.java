package net.karto.mc2.mc2_interactivefoliage.gpu;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;

final class TerrainSlabsCompat {
   private static final String MOD_ID = "terrain_slabs";
   private static final String HELPER = "net.countered.terrainslabs.util.OnTopHelper";
   private static final String VALID_ON_TOP = "terrain_slabs$isStateValidOnTop";
   private static final float SLAB_DROP = -0.5F;
   private static final MethodHandle LOWERS = findRule();

   private TerrainSlabsCompat() {
   }

   private static MethodHandle findRule() {
      if (!ModTemplate.xplat().isModLoaded("terrain_slabs")) {
         return null;
      }

      try {
         Class<?> helper = Class.forName("net.countered.terrainslabs.util.OnTopHelper", false, TerrainSlabsCompat.class.getClassLoader());
         return MethodHandles.publicLookup().findStatic(helper, "terrain_slabs$isStateValidOnTop", MethodType.methodType(boolean.class, BlockState.class));
      } catch (ReflectiveOperationException | LinkageError e) {
         ModTemplate.LOGGER
            .warn("Terrain Slabs is installed, but not a version the GPU renderer knows: plants on its slabs may float while the renderer draws them", e);
         return null;
      }
   }

   static float offsetY(BlockGetter level, BlockPos pos, BlockState state) {
      if (LOWERS == null) {
         return 0.0F;
      }

      boolean upperHalf = state.getBlock() instanceof DoublePlantBlock && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER;
      BlockState ground = level.getBlockState(pos.below(upperHalf ? 2 : 1));
      if (ground.getBlock() instanceof SlabBlock && ground.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
         try {
            return (boolean)LOWERS.invokeExact((BlockState)state) ? -0.5F : 0.0F;
         } catch (Throwable e) {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }
}

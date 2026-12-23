package com.ordana.immersive_weathering.data.block_growths.growths.builtin;

import com.ordana.immersive_weathering.data.block_growths.TickSource;
import com.ordana.immersive_weathering.util.WeatheringHelper;
import java.util.List;
import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.platform.PlatHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class GrassGrowth extends BuiltinBlockGrowth {
   public GrassGrowth(String name, @Nullable HolderSet<Block> owners, List<TickSource> sources, float chance) {
      super(name, owners, sources, chance);
   }

   @Override
   public void tryGrowing(BlockPos pos, BlockState state, ServerLevel level, Supplier<Holder<Biome>> biome) {
      if (level.random.nextFloat() < 0.1F) {
         if (!PlatHelper.isAreaLoaded(level, pos, 1)) {
            return;
         }

         if (WeatheringHelper.hasEnoughBlocksFacingMe(pos, level, b -> b.is(BlockTags.FIRE), 1)) {
            level.setBlockAndUpdate(pos, Blocks.DIRT.defaultBlockState());
         }
      }
   }
}

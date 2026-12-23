package com.ordana.immersive_weathering.data.block_growths.growths;

import com.ordana.immersive_weathering.data.block_growths.TickSource;
import java.util.Collection;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public interface IBlockGrowth {
   @Nullable
   Iterable<? extends Block> getOwners();

   void tryGrowing(BlockPos var1, BlockState var2, ServerLevel var3, Supplier<Holder<Biome>> var4);

   Collection<TickSource> getTickSources();
}

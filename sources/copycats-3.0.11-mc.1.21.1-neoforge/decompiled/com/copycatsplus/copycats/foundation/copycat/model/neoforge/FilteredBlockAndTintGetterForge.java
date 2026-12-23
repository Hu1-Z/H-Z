package com.copycatsplus.copycats.foundation.copycat.model.neoforge;

import com.copycatsplus.copycats.foundation.copycat.model.FilteredBlockAndTintGetter;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;

public class FilteredBlockAndTintGetterForge extends FilteredBlockAndTintGetter {
   public FilteredBlockAndTintGetterForge(BlockAndTintGetter wrapped, Predicate<BlockPos> filter) {
      super(wrapped, filter);
   }
}

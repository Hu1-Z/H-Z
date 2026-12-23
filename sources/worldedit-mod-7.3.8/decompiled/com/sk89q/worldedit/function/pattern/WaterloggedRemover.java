package com.sk89q.worldedit.function.pattern;

import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockTypes;

public class WaterloggedRemover extends AbstractExtentPattern {
   public WaterloggedRemover(Extent extent) {
      super(extent);
   }

   @Override
   public BaseBlock applyBlock(BlockVector3 position) {
      BaseBlock block = this.getExtent().getFullBlock(position);
      Property<Object> prop = (Property<Object>)block.getBlockType().getPropertyMap().getOrDefault("waterlogged", null);
      return prop != null ? block.with(prop, false) : BlockTypes.AIR.getDefaultState().toBaseBlock();
   }
}

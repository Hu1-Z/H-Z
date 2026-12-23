package com.sk89q.worldedit.world.registry;

import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;
import java.util.Map;
import java.util.OptionalInt;
import javax.annotation.Nullable;

public interface BlockRegistry {
   Component getRichName(BlockType blockType);

   @Deprecated
   @Nullable
   default String getName(BlockType blockType) {
      return this.getRichName(blockType).toString();
   }

   @Nullable
   BlockMaterial getMaterial(BlockType blockType);

   Map<String, ? extends Property<?>> getProperties(BlockType blockType);

   OptionalInt getInternalBlockStateId(BlockState state);
}

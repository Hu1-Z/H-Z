package com.sk89q.worldedit.neoforge;

import com.sk89q.worldedit.neoforge.internal.NeoForgeTransmogrifier;
import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.registry.BlockMaterial;
import com.sk89q.worldedit.world.registry.BundledBlockRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.TreeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class NeoForgeBlockRegistry extends BundledBlockRegistry {
   private final Map<BlockState, NeoForgeBlockMaterial> materialMap = new HashMap<>();

   @Override
   public Component getRichName(BlockType blockType) {
      return TranslatableComponent.of(NeoForgeAdapter.adapt(blockType).getDescriptionId());
   }

   @Override
   public BlockMaterial getMaterial(BlockType blockType) {
      Block block = NeoForgeAdapter.adapt(blockType);
      return block == null
         ? super.getMaterial(blockType)
         : this.materialMap.computeIfAbsent(block.defaultBlockState(), s -> new NeoForgeBlockMaterial(s, super.getMaterial(blockType)));
   }

   @Override
   public Map<String, ? extends Property<?>> getProperties(BlockType blockType) {
      Block block = NeoForgeAdapter.adapt(blockType);
      Map<String, Property<?>> map = new TreeMap<>();

      for (net.minecraft.world.level.block.state.properties.Property<?> key : block.defaultBlockState().getProperties()) {
         map.put(key.getName(), NeoForgeTransmogrifier.transmogToWorldEditProperty(key));
      }

      return map;
   }

   @Override
   public OptionalInt getInternalBlockStateId(com.sk89q.worldedit.world.block.BlockState state) {
      BlockState equivalent = NeoForgeAdapter.adapt(state);
      return OptionalInt.of(Block.getId(equivalent));
   }
}

package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.compat.CompatibilityTags;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.data.tag.BlockTagSupplier;
import com.mrcrayfish.furniture.refurbished.data.tag.TagBuilder;
import java.util.function.Function;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class CommonBlockTagsProvider {
   public static void accept(Function<TagKey<Block>, TagBuilder<Block>> builder) {
      Registration.get(Registries.BLOCK).stream().filter(entry -> entry.getId().getNamespace().equals("refurbished_furniture")).forEach(entry -> {
         Block block = (Block)entry.get();
         if (block instanceof BlockTagSupplier provider) {
            provider.getTags().forEach(key -> builder.apply((TagKey<Block>)key).add(block));
         } else {
            throw new IllegalArgumentException("Block doesn't implement BlockTagSupplier: " + entry.getId());
         }
      });
      builder.apply(BlockTags.COMBINATION_STEP_SOUND_BLOCKS)
         .add((Block)ModBlocks.STEPPING_STONES_STONE.get())
         .add((Block)ModBlocks.STEPPING_STONES_GRANITE.get())
         .add((Block)ModBlocks.STEPPING_STONES_DIORITE.get())
         .add((Block)ModBlocks.STEPPING_STONES_ANDESITE.get())
         .add((Block)ModBlocks.STEPPING_STONES_DEEPSLATE.get());
      builder.apply(CompatibilityTags.Blocks.FARMERS_DELIGHT_HEAT_SOURCES).add((Block)ModBlocks.STOVE_LIGHT.get()).add((Block)ModBlocks.STOVE_DARK.get());
      builder.apply(BlockTags.FENCES)
         .add((Block)ModBlocks.LATTICE_FENCE_OAK.get())
         .add((Block)ModBlocks.LATTICE_FENCE_SPRUCE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_BIRCH.get())
         .add((Block)ModBlocks.LATTICE_FENCE_JUNGLE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_ACACIA.get())
         .add((Block)ModBlocks.LATTICE_FENCE_DARK_OAK.get())
         .add((Block)ModBlocks.LATTICE_FENCE_MANGROVE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_CHERRY.get())
         .add((Block)ModBlocks.LATTICE_FENCE_CRIMSON.get())
         .add((Block)ModBlocks.LATTICE_FENCE_WARPED.get());
      builder.apply(BlockTags.FENCE_GATES)
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_OAK.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_SPRUCE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_BIRCH.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_JUNGLE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_ACACIA.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_DARK_OAK.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_MANGROVE.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_CHERRY.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_CRIMSON.get())
         .add((Block)ModBlocks.LATTICE_FENCE_GATE_WARPED.get());
      builder.apply(CompatibilityTags.Blocks.CARRY_ON_BLACKLIST)
         .add((Block)ModBlocks.FRIDGE_LIGHT.get())
         .add((Block)ModBlocks.FRIDGE_DARK.get())
         .add((Block)ModBlocks.FREEZER_LIGHT.get())
         .add((Block)ModBlocks.FREEZER_DARK.get())
         .add((Block)ModBlocks.BATH_OAK.get())
         .add((Block)ModBlocks.BATH_SPRUCE.get())
         .add((Block)ModBlocks.BATH_BIRCH.get())
         .add((Block)ModBlocks.BATH_JUNGLE.get())
         .add((Block)ModBlocks.BATH_ACACIA.get())
         .add((Block)ModBlocks.BATH_DARK_OAK.get())
         .add((Block)ModBlocks.BATH_MANGROVE.get())
         .add((Block)ModBlocks.BATH_CHERRY.get())
         .add((Block)ModBlocks.BATH_CRIMSON.get())
         .add((Block)ModBlocks.BATH_WARPED.get())
         .add((Block)ModBlocks.BATH_WHITE.get())
         .add((Block)ModBlocks.BATH_ORANGE.get())
         .add((Block)ModBlocks.BATH_MAGENTA.get())
         .add((Block)ModBlocks.BATH_LIGHT_BLUE.get())
         .add((Block)ModBlocks.BATH_YELLOW.get())
         .add((Block)ModBlocks.BATH_LIME.get())
         .add((Block)ModBlocks.BATH_PINK.get())
         .add((Block)ModBlocks.BATH_GRAY.get())
         .add((Block)ModBlocks.BATH_LIGHT_GRAY.get())
         .add((Block)ModBlocks.BATH_CYAN.get())
         .add((Block)ModBlocks.BATH_PURPLE.get())
         .add((Block)ModBlocks.BATH_BLUE.get())
         .add((Block)ModBlocks.BATH_BROWN.get())
         .add((Block)ModBlocks.BATH_GREEN.get())
         .add((Block)ModBlocks.BATH_RED.get())
         .add((Block)ModBlocks.BATH_BLACK.get());
   }
}

package com.concorddeco.init;

import javax.annotation.Nullable;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public enum Material {
   STONE(MapColor.STONE, SoundType.STONE, BlockTags.MINEABLE_WITH_PICKAXE),
   WOOD(MapColor.WOOD, SoundType.WOOD, BlockTags.MINEABLE_WITH_AXE),
   METAL(MapColor.METAL, SoundType.METAL, BlockTags.MINEABLE_WITH_PICKAXE),
   CLOTH(MapColor.COLOR_BROWN, SoundType.WOOL, null),
   GLASS(MapColor.NONE, SoundType.GLASS, null);

   private final MapColor mapColor;
   private final SoundType sound;
   @Nullable
   private final TagKey<Block> tool;

   Material(MapColor mapColor, SoundType sound, @Nullable TagKey<Block> tool) {
      this.mapColor = mapColor;
      this.sound = sound;
      this.tool = tool;
   }

   public MapColor mapColor() {
      return this.mapColor;
   }

   public SoundType sound() {
      return this.sound;
   }

   @Nullable
   public TagKey<Block> tool() {
      return this.tool;
   }
}

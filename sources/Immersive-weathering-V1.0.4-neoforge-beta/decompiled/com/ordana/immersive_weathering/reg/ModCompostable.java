package com.ordana.immersive_weathering.reg;

import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.minecraft.world.level.ItemLike;

public class ModCompostable {
   public static void register() {
      ModItems.BARK.values().forEach(b -> RegHelper.registerCompostable(b, 0.8F));
      ModBlocks.LEAF_PILES.values().forEach(b -> RegHelper.registerCompostable(b.asItem(), 0.1F));
      RegHelper.registerCompostable((ItemLike)ModItems.AZALEA_FLOWER_PILE.get(), 0.3F);
      RegHelper.registerCompostable((ItemLike)ModItems.MOSS_CLUMP.get(), 0.5F);
      RegHelper.registerCompostable((ItemLike)ModItems.AZALEA_FLOWERS.get(), 0.5F);
      RegHelper.registerCompostable(ModBlocks.MULCH_BLOCK.get().asItem(), 1.0F);
      RegHelper.registerCompostable((ItemLike)ModItems.FLOWER_CROWN.get(), 0.8F);
      RegHelper.registerCompostable(ModBlocks.WEEDS.get().asItem(), 0.3F);
      RegHelper.registerCompostable(ModBlocks.IVY.get().asItem(), 0.3F);
      RegHelper.registerCompostable(ModBlocks.DUNE_GRASS.get().asItem(), 0.3F);
   }
}

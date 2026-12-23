package com.sk89q.worldedit.fabric;

import com.sk89q.worldedit.world.registry.BiomeRegistry;
import com.sk89q.worldedit.world.registry.BlockCategoryRegistry;
import com.sk89q.worldedit.world.registry.BlockRegistry;
import com.sk89q.worldedit.world.registry.BundledRegistries;
import com.sk89q.worldedit.world.registry.ItemCategoryRegistry;
import com.sk89q.worldedit.world.registry.ItemRegistry;

class FabricRegistries extends BundledRegistries {
   private static final FabricRegistries INSTANCE = new FabricRegistries();
   private final BlockRegistry blockRegistry = new FabricBlockRegistry();
   private final BiomeRegistry biomeRegistry = new FabricBiomeRegistry();
   private final ItemRegistry itemRegistry = new FabricItemRegistry();
   private final BlockCategoryRegistry blockCategoryRegistry = new FabricBlockCategoryRegistry();
   private final ItemCategoryRegistry itemCategoryRegistry = new FabricItemCategoryRegistry();

   @Override
   public BlockRegistry getBlockRegistry() {
      return this.blockRegistry;
   }

   @Override
   public BiomeRegistry getBiomeRegistry() {
      return this.biomeRegistry;
   }

   @Override
   public ItemRegistry getItemRegistry() {
      return this.itemRegistry;
   }

   @Override
   public BlockCategoryRegistry getBlockCategoryRegistry() {
      return this.blockCategoryRegistry;
   }

   @Override
   public ItemCategoryRegistry getItemCategoryRegistry() {
      return this.itemCategoryRegistry;
   }

   public static FabricRegistries getInstance() {
      return INSTANCE;
   }
}

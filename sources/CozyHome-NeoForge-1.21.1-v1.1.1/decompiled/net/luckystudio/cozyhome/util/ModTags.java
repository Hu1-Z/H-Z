package net.luckystudio.cozyhome.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class ModTags {
   public static class Blocks {
      public static final TagKey<Block> DYEABLE = createTag("dyeable");

      private static TagKey<Block> createTag(String name) {
         return TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("cozyhome", name));
      }
   }

   public static class Items {
      private static TagKey<Item> createTag(String name) {
         return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("cozyhome", name));
      }
   }
}

package cc.cassian.mru.util;

import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class CommonUtils {
   public static ResourceLocation id(String namespace, String path) {
      return ResourceLocation.fromNamespaceAndPath(namespace, path);
   }

   public static TagKey<Block> blockTag(String namespace, String path) {
      return TagKey.create(Registries.BLOCK, id(namespace, path));
   }

   public static TagKey<Item> itemTag(String namespace, String path) {
      return TagKey.create(Registries.ITEM, id(namespace, path));
   }

   public static ResourceKey<Block> blockKey(String namespace, String path) {
      return ResourceKey.create(Registries.BLOCK, id(namespace, path));
   }

   public static ResourceKey<Item> itemKey(String namespace, String path) {
      return ResourceKey.create(Registries.ITEM, id(namespace, path));
   }

   public static ResourceLocation parseId(String string) {
      return ResourceLocation.parse(string);
   }

   public static boolean exists(String formatted) {
      return Language.getInstance().has(formatted);
   }
}

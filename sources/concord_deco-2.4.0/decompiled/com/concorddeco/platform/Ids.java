package com.concorddeco.platform;

import net.minecraft.resources.ResourceLocation;

public final class Ids {
   private Ids() {
   }

   public static ResourceLocation of(String namespace, String path) {
      return ResourceLocation.fromNamespaceAndPath(namespace, path);
   }

   public static ResourceLocation parse(String id) {
      return ResourceLocation.parse(id);
   }
}

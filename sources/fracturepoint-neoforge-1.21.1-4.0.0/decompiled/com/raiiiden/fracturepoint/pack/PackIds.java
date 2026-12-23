package com.raiiiden.fracturepoint.pack;

import java.nio.file.Path;
import net.minecraft.resources.ResourceLocation;

public final class PackIds {
   private PackIds() {
   }

   public static String registryPath(String namespace, String id) {
      return namespace.equals("fracturepoint") ? id : namespace + "_" + id;
   }

   public static ResourceLocation reference(String raw, String defaultNamespace) {
      return raw.indexOf(58) >= 0 ? ResourceLocation.parse(raw) : ResourceLocation.fromNamespaceAndPath(defaultNamespace, raw);
   }

   public static ResourceLocation reference(String raw) {
      return reference(raw, "fracturepoint");
   }

   public static Path resolve(Path root, String resourcePath) {
      Path result = root;

      for (String segment : resourcePath.split("/")) {
         if (!segment.isEmpty()) {
            result = result.resolve(segment);
         }
      }

      return result;
   }

   public static String prettify(String id) {
      StringBuilder out = new StringBuilder();

      for (String word : id.replace('-', '_').split("_")) {
         if (!word.isEmpty()) {
            if (!out.isEmpty()) {
               out.append(' ');
            }

            out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
         }
      }

      return out.isEmpty() ? id : out.toString();
   }
}

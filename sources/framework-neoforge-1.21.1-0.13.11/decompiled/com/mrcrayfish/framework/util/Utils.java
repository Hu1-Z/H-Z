package com.mrcrayfish.framework.util;

import java.util.Optional;
import net.minecraft.resources.ResourceLocation;

public class Utils {
   public static ResourceLocation rl(String name) {
      return ResourceLocation.fromNamespaceAndPath("framework", name);
   }

   public static <T> Optional<T> or(T a, T b) {
      if (a != null) {
         return Optional.of(a);
      } else {
         return b != null ? Optional.of(b) : Optional.empty();
      }
   }
}

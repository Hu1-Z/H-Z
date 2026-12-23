package com.tacz.guns.util;

import java.util.Comparator;
import java.util.Map.Entry;
import net.minecraft.resources.ResourceLocation;

public final class ContentPackOrder {
   public static final Comparator<String> NAMESPACE_ORDER = Comparator.<String>comparingInt(namespace -> "tacz".equals(namespace) ? 0 : 1)
      .thenComparing(Comparator.naturalOrder());

   private ContentPackOrder() {
   }

   public static <T> Comparator<Entry<ResourceLocation, T>> byNamespace() {
      return Comparator.comparing(entry -> entry.getKey().getNamespace(), NAMESPACE_ORDER);
   }
}

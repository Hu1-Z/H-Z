package dev.rilith.swinginglanterns.client.util;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AdoptedLanternRendererTypes {
   private static final Set<Object> ADOPTED = ConcurrentHashMap.newKeySet();

   private AdoptedLanternRendererTypes() {
   }

   public static void adopt(Object blockEntityType) {
      if (blockEntityType != null) {
         ADOPTED.add(blockEntityType);
      }
   }

   public static boolean isAdopted(Object blockEntityType) {
      return blockEntityType != null && ADOPTED.contains(blockEntityType);
   }
}

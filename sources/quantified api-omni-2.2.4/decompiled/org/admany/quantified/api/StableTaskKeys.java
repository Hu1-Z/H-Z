package org.admany.quantified.api;

import java.nio.charset.StandardCharsets;

public final class StableTaskKeys {
   private static final long FNV64_OFFSET = -3750763034362895579L;
   private static final long FNV64_PRIME = 1099511628211L;

   private StableTaskKeys() {
   }

   public static long of(String namespace, String modId, String name) {
      return of(namespace, modId, name, "");
   }

   public static long of(String namespace, String modId, String name, String qualifier) {
      long hash = -3750763034362895579L;
      hash = mix(hash, namespace);
      hash = mix(hash, modId);
      hash = mix(hash, name);
      return mix(hash, qualifier);
   }

   public static long named(String namespace, String modId, String name, String explicitKey) {
      return of(namespace, modId, name, explicitKey == null ? "" : explicitKey);
   }

   private static long mix(long current, String value) {
      long hash = current;
      byte[] bytes = String.valueOf(value).getBytes(StandardCharsets.UTF_8);

      for (byte b : bytes) {
         hash ^= b & 0xFF;
         hash *= 1099511628211L;
      }

      hash ^= 255L;
      return hash * 1099511628211L;
   }
}

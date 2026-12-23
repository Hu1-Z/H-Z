package com.euphoriapatches.euphoria_patcher.util;

import java.lang.reflect.Method;
import java.util.Optional;

public final class Biomes {
   private static final long REVALIDATE_NANOS = 50000000L;

   private Biomes() {
   }

   public static String parseId(Object keyOrId) {
      if (keyOrId instanceof Optional) {
         keyOrId = ((Optional)keyOrId).orElse(null);
      }

      if (keyOrId == null) {
         return null;
      } else {
         String str = keyOrId.toString();
         int separator = str.indexOf(" / ");
         if (separator >= 0) {
            int end = str.endsWith("]") ? str.length() - 1 : str.length();
            return str.substring(separator + 3, end).trim();
         } else {
            return str;
         }
      }
   }

   public static boolean isModded(String biomeId) {
      return biomeId != null && !biomeId.startsWith("minecraft:");
   }

   public static final class Cache {
      private String biomeId;
      private long lastLookup;
      private boolean hasValue = false;

      public boolean isValid() {
         return this.hasValue && System.nanoTime() - this.lastLookup < 50000000L;
      }

      public String getBiomeId() {
         return this.biomeId;
      }

      public String update(String biomeId) {
         this.hasValue = true;
         this.biomeId = biomeId;
         this.lastLookup = System.nanoTime();
         return biomeId;
      }
   }

   public static final class ReflectiveLookup {
      private final String[] getBiomeNames;
      private final String holderClassName;
      private final String unwrapKeyName;
      private Method getBiome;
      private Method unwrapKey;

      public ReflectiveLookup(String[] getBiomeNames, String holderClassName, String unwrapKeyName) {
         this.getBiomeNames = getBiomeNames;
         this.holderClassName = holderClassName;
         this.unwrapKeyName = unwrapKeyName;
      }

      public String lookup(Object level, Object pos) throws Exception {
         if (this.getBiome == null) {
            this.getBiome = ReflectionUtils.accessible(this.findGetBiome(level, pos));
            if (this.unwrapKeyName != null) {
               this.unwrapKey = ReflectionUtils.accessible(Class.forName(this.holderClassName).getMethod(this.unwrapKeyName));
            }
         }

         Object result = this.getBiome.invoke(level, pos);
         if (result != null && this.unwrapKey != null) {
            result = this.unwrapKey.invoke(result);
         }

         return Biomes.parseId(result);
      }

      private Method findGetBiome(Object level, Object pos) throws NoSuchMethodException {
         NoSuchMethodException lastFailure = null;

         for (String name : this.getBiomeNames) {
            try {
               return ReflectionUtils.findMethodForInstance(level.getClass(), name, pos);
            } catch (NoSuchMethodException e) {
               lastFailure = e;
            }
         }

         throw lastFailure != null ? lastFailure : new NoSuchMethodException("no getBiome candidates provided");
      }
   }
}

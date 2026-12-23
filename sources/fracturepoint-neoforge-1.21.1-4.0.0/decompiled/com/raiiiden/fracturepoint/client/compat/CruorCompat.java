package com.raiiiden.fracturepoint.client.compat;

import com.raiiiden.fracturepoint.FracturePoint;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import java.util.List;
import java.util.function.Consumer;
import net.neoforged.fml.ModList;

public final class CruorCompat {
   private static boolean looked;
   private static MethodHandle cover;
   private static MethodHandle take;

   private CruorCompat() {
   }

   public static boolean available() {
      if (!looked) {
         looked = true;
         if (ModList.get().isLoaded("cruor")) {
            try {
               Class<?> api = Class.forName("com.raiiiden.cruor.api.LensBlood");
               Lookup lookup = MethodHandles.publicLookup();
               cover = lookup.findStatic(api, "cover", MethodType.methodType(void.class));
               take = lookup.findStatic(api, "take", MethodType.methodType(List.class));
            } catch (ReflectiveOperationException | LinkageError e) {
               take = null;
               cover = null;
               FracturePoint.LOGGER.info("Cruor has no LensBlood API (an older version); visor glass uses its own blood");
            }
         }
      }

      return cover != null;
   }

   public static void cover() {
      if (available()) {
         try {
            cover.invoke();
         } catch (Throwable e) {
            fail(e);
         }
      }
   }

   public static void drain(Consumer<CruorCompat.Drop> into) {
      if (available()) {
         try {
            for (Object entry : (List)take.invoke()) {
               if (entry instanceof float[] f && f.length >= 6) {
                  into.accept(new CruorCompat.Drop(f[0], f[1], f[2], (int)f[3], (int)f[4], f[5]));
               }
            }
         } catch (Throwable e) {
            fail(e);
         }
      }
   }

   private static void fail(Throwable e) {
      take = null;
      cover = null;
      FracturePoint.LOGGER.error("Cruor's LensBlood failed; visor glass uses its own blood from now on", e);
   }

   public record Drop(float x, float y, float size, int color, int dried, float amount) {
   }
}

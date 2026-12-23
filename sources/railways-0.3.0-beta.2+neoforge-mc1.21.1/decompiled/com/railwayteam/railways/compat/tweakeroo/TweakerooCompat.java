package com.railwayteam.railways.compat.tweakeroo;

import com.railwayteam.railways.Railways;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TweakerooCompat {
   private static final Lookup lookup = MethodHandles.lookup();

   public static <T extends Enum<T>> boolean inFreecam() {
      try {
         Class<?> clazz = Class.forName("fi.dy.masa.tweakeroo.config.FeatureToggle");
         if (!clazz.isEnum()) {
            return false;
         }

         T tweakFreeCameraEnum = Enum.valueOf((Class<T>)clazz, "TWEAK_FREE_CAMERA");
         MethodType methodType = MethodType.methodType(boolean.class);
         MethodHandle getBooleanValue = lookup.findVirtual(tweakFreeCameraEnum.getClass(), "getBooleanValue", methodType);
         return (boolean)getBooleanValue.invoke((Enum)tweakFreeCameraEnum);
      } catch (Throwable e) {
         Railways.LOGGER.error(e.toString());
         return false;
      }
   }
}

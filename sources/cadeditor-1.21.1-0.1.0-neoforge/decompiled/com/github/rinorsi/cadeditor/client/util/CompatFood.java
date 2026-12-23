package com.github.rinorsi.cadeditor.client.util;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.food.FoodProperties.PossibleEffect;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class CompatFood {
   private static final Logger LOGGER = LogManager.getLogger();

   private CompatFood() {
   }

   public static Optional<PossibleEffect> makePossibleEffect(MobEffectInstance inst, float prob) {
      if (inst == null) {
         return Optional.empty();
      }

      float p = Float.isFinite(prob) ? prob : 0.0F;
      if (p <= 0.0F) {
         return Optional.empty();
      }

      if (p > 1.0F) {
         p = 1.0F;
      }

      Class<PossibleEffect> c = PossibleEffect.class;

      try {
         try {
            Method m = c.getDeclaredMethod("create", MobEffectInstance.class, float.class);
            m.setAccessible(true);
            PossibleEffect pe = c.cast(m.invoke(null, inst, p));
            return Optional.of(pe);
         } catch (NoSuchMethodException var7) {
            try {
               Method m = c.getDeclaredMethod("of", MobEffectInstance.class, float.class);
               m.setAccessible(true);
               PossibleEffect pe = c.cast(m.invoke(null, inst, p));
               return Optional.of(pe);
            } catch (NoSuchMethodException var6) {
               Constructor<PossibleEffect> ctor = c.getDeclaredConstructor(MobEffectInstance.class, float.class);
               ctor.setAccessible(true);
               return Optional.of(ctor.newInstance(inst, p));
            }
         }
      } catch (Throwable t) {
         LOGGER.error("Failed to construct FoodProperties.PossibleEffect reflectively: {}", t.toString());
         return Optional.empty();
      }
   }
}

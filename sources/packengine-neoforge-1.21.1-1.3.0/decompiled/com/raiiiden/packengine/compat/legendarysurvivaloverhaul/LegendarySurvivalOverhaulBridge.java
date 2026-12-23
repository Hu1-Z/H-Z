package com.raiiiden.packengine.compat.legendarysurvivaloverhaul;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.entity.player.Player;

final class LegendarySurvivalOverhaulBridge {
   private static final String THIRST_UTIL = "sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil";
   private static final String BODY_DAMAGE_UTIL = "sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil";
   private static final String BODY_PART_ENUM = "sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum";
   private static final Method TAKE_DRINK;
   private static final Method HEAL_BODY_PART;
   private static final Map<String, Object> BODY_PARTS;

   private LegendarySurvivalOverhaulBridge() {
   }

   static void addThirst(Player player, int hydration, float saturation) {
      invoke(TAKE_DRINK, player, hydration, saturation);
   }

   static void healBodyParts(Player player, Set<LsoBodyPart> parts, float amount) {
      for (LsoBodyPart part : parts) {
         Object lsoPart = BODY_PARTS.get(part.name());
         if (lsoPart == null) {
            throw new IllegalStateException("LSO is missing body part " + part.name());
         }

         invoke(HEAL_BODY_PART, player, lsoPart, amount);
      }
   }

   private static void invoke(Method method, Object... arguments) {
      try {
         method.invoke(null, arguments);
      } catch (IllegalAccessException e) {
         throw new IllegalStateException("Cannot access LSO API method " + method.getName(), e);
      } catch (InvocationTargetException e) {
         Throwable cause = e.getCause();
         if (cause instanceof RuntimeException runtime) {
            throw runtime;
         } else if (cause instanceof Error error) {
            throw error;
         } else {
            throw new IllegalStateException("LSO API method " + method.getName() + " failed", cause);
         }
      }
   }

   static {
      try {
         Class<?> thirstUtil = Class.forName("sfiomn.legendarysurvivaloverhaul.api.thirst.ThirstUtil");
         Class<?> bodyDamageUtil = Class.forName("sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyDamageUtil");
         Class<?> bodyPart = Class.forName("sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum");
         if (!bodyPart.isEnum()) {
            throw new ReflectiveOperationException("sfiomn.legendarysurvivaloverhaul.api.bodydamage.BodyPartEnum is not an enum");
         }

         TAKE_DRINK = thirstUtil.getMethod("takeDrink", Player.class, int.class, float.class);
         HEAL_BODY_PART = bodyDamageUtil.getMethod("healBodyPart", Player.class, bodyPart, float.class);
         Map<String, Object> bodyParts = new HashMap<>();

         for (Object constant : bodyPart.getEnumConstants()) {
            bodyParts.put(((Enum)constant).name(), constant);
         }

         BODY_PARTS = Map.copyOf(bodyParts);
      } catch (ReflectiveOperationException | LinkageError e) {
         throw new ExceptionInInitializerError(e);
      }
   }
}

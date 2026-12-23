package com.raiiiden.packengine.compat.legendarysurvivaloverhaul;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.raiiiden.packengine.event.UseActionRegistry;
import com.raiiiden.packengine.platform.Platform;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class LegendarySurvivalOverhaulCompat {
   public static final String MOD_ID = "legendarysurvivaloverhaul";
   public static final String THIRST_ACTION = "legendarysurvivaloverhaul:thirst";
   public static final String BODY_HEAL_ACTION = "legendarysurvivaloverhaul:body_heal";
   private static final AtomicBoolean MISSING_WARNING = new AtomicBoolean();
   private static final AtomicBoolean BROKEN_WARNING = new AtomicBoolean();
   private static volatile boolean apiBroken;

   private LegendarySurvivalOverhaulCompat() {
   }

   public static void registerActions() {
      UseActionRegistry.register(ResourceLocation.parse("legendarysurvivaloverhaul:thirst"), LegendarySurvivalOverhaulCompat::parseThirstAction);
      UseActionRegistry.register(ResourceLocation.parse("legendarysurvivaloverhaul:body_heal"), LegendarySurvivalOverhaulCompat::parseBodyHealAction);
   }

   static void addThirst(Player player, int hydration, float saturation) {
      if (canCallApi()) {
         try {
            LegendarySurvivalOverhaulBridge.addThirst(player, hydration, saturation);
         } catch (LinkageError | RuntimeException e) {
            disableBrokenApi(e);
         }
      }
   }

   static void healBodyParts(Player player, Set<LsoBodyPart> parts, float amount) {
      if (canCallApi()) {
         try {
            LegendarySurvivalOverhaulBridge.healBodyParts(player, parts, amount);
         } catch (LinkageError | RuntimeException e) {
            disableBrokenApi(e);
         }
      }
   }

   private static boolean canCallApi() {
      if (apiBroken) {
         return false;
      }

      if (Platform.get().isModLoaded("legendarysurvivaloverhaul")) {
         return true;
      }

      if (MISSING_WARNING.compareAndSet(false, true)) {
         System.err
            .println(
               "[PackEngine] Legendary Survival Overhaul action skipped because 'legendarysurvivaloverhaul' is not installed. This integration is optional."
            );
      }

      return false;
   }

   private static void disableBrokenApi(Throwable error) {
      apiBroken = true;
      if (BROKEN_WARNING.compareAndSet(false, true)) {
         String detail = error.getMessage();
         System.err
            .println(
               "[PackEngine] Legendary Survival Overhaul integration was disabled because its API could not be called ("
                  + error.getClass().getSimpleName()
                  + (detail != null && !detail.isBlank() ? ": " + detail : "")
                  + "). PackEngine will continue without LSO actions."
            );
      }
   }

   private static LsoThirstAction parseThirstAction(JsonObject json) {
      int hydration = optionalInt(json, "hydration", 0);
      float saturation = optionalFloat(json, "saturation", 0.0F);
      if (hydration < 0) {
         throw new IllegalArgumentException("'hydration' must be 0 or greater");
      } else if (saturation < 0.0F) {
         throw new IllegalArgumentException("'saturation' must be 0 or greater");
      } else if (hydration == 0 && saturation == 0.0F) {
         throw new IllegalArgumentException("at least one of 'hydration' or 'saturation' must be positive");
      } else {
         return new LsoThirstAction(hydration, saturation);
      }
   }

   private static LsoBodyHealAction parseBodyHealAction(JsonObject json) {
      float amount = requiredFloat(json, "amount");
      if (amount <= 0.0F) {
         throw new IllegalArgumentException("'amount' must be positive");
      }

      JsonElement rawParts = required(json, "parts");
      EnumSet<LsoBodyPart> parts = EnumSet.noneOf(LsoBodyPart.class);
      if (isString(rawParts)) {
         addPart(parts, rawParts.getAsString());
      } else {
         if (!rawParts.isJsonArray()) {
            throw new IllegalArgumentException("'parts' must be a string or array of strings");
         }

         JsonArray array = rawParts.getAsJsonArray();
         if (array.isEmpty()) {
            throw new IllegalArgumentException("'parts' must not be an empty array");
         }

         for (int i = 0; i < array.size(); i++) {
            JsonElement entry = array.get(i);
            if (!isString(entry)) {
               throw new IllegalArgumentException("'parts' element " + i + " must be a string");
            }

            addPart(parts, entry.getAsString());
         }
      }

      return new LsoBodyHealAction(Set.copyOf(parts), amount);
   }

   private static void addPart(EnumSet<LsoBodyPart> parts, String raw) {
      String normalized = raw.trim().toLowerCase(Locale.ROOT);
      if (normalized.equals("all")) {
         if (!parts.isEmpty()) {
            throw new IllegalArgumentException("'all' cannot be combined with individual body parts");
         }

         parts.addAll(EnumSet.allOf(LsoBodyPart.class));
      } else {
         if (parts.size() == LsoBodyPart.values().length) {
            throw new IllegalArgumentException("'all' cannot be combined with individual body parts");
         }

         parts.add(LsoBodyPart.fromJsonName(normalized));
      }
   }

   private static JsonElement required(JsonObject json, String field) {
      if (json.has(field) && !json.get(field).isJsonNull()) {
         return json.get(field);
      } else {
         throw new IllegalArgumentException("'" + field + "' is required");
      }
   }

   private static int optionalInt(JsonObject json, String field, int fallback) {
      if (json.has(field) && !json.get(field).isJsonNull()) {
         JsonElement value = json.get(field);
         if (!isNumber(value)) {
            throw new IllegalArgumentException("'" + field + "' must be a whole number");
         }

         try {
            return value.getAsBigDecimal().intValueExact();
         } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException("'" + field + "' must be a whole number in the 32-bit integer range");
         }
      } else {
         return fallback;
      }
   }

   private static float optionalFloat(JsonObject json, String field, float fallback) {
      return json.has(field) && !json.get(field).isJsonNull() ? floatValue(json.get(field), field) : fallback;
   }

   private static float requiredFloat(JsonObject json, String field) {
      return floatValue(required(json, field), field);
   }

   private static float floatValue(JsonElement value, String field) {
      if (!isNumber(value)) {
         throw new IllegalArgumentException("'" + field + "' must be a number");
      } else {
         float result = value.getAsFloat();
         if (!Float.isFinite(result)) {
            throw new IllegalArgumentException("'" + field + "' must be a finite number");
         } else {
            return result;
         }
      }
   }

   private static boolean isString(JsonElement value) {
      return value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
   }

   private static boolean isNumber(JsonElement value) {
      if (!value.isJsonPrimitive()) {
         return false;
      }

      JsonPrimitive primitive = value.getAsJsonPrimitive();
      return primitive.isNumber();
   }
}

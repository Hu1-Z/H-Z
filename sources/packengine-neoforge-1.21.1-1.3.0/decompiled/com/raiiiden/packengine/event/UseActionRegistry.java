package com.raiiiden.packengine.event;

import com.google.gson.JsonObject;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.ResourceLocationException;
import net.minecraft.resources.ResourceLocation;

public final class UseActionRegistry {
   private static final Map<String, UseActionRegistry.Factory> FACTORIES = new LinkedHashMap<>();
   private static final Set<String> BUILT_INS = Set.of(
      "heal", "effect", "remove_effect", "clear_effects", "food", "damage", "extinguish", "absorption", "command", "sound", "hitbox"
   );

   private UseActionRegistry() {
   }

   public static synchronized void register(ResourceLocation id, UseActionRegistry.Factory factory) {
      register(id.toString(), factory);
   }

   public static synchronized void register(String id, UseActionRegistry.Factory factory) {
      if (id == null || id.isBlank()) {
         throw new IllegalArgumentException("Action ID must not be blank");
      }

      if (factory == null) {
         throw new IllegalArgumentException("Action factory must not be null");
      }

      String normalized = id.toLowerCase(Locale.ROOT);
      if (normalized.indexOf(58) < 1) {
         throw new IllegalArgumentException("Addon action ID must be namespaced: " + id);
      }

      try {
         ResourceLocation.parse(normalized);
      } catch (ResourceLocationException e) {
         throw new IllegalArgumentException("Invalid addon action ID: " + id, e);
      }

      if (BUILT_INS.contains(normalized)) {
         throw new IllegalArgumentException("Cannot replace built-in animation action: " + id);
      }

      if (FACTORIES.putIfAbsent(normalized, factory) != null) {
         throw new IllegalStateException("Animation action already registered: " + normalized);
      }
   }

   public static synchronized UseAction create(String id, JsonObject eventJson) throws Exception {
      UseActionRegistry.Factory factory = FACTORIES.get(id.toLowerCase(Locale.ROOT));
      return factory == null ? null : factory.create(eventJson.deepCopy());
   }

   public static synchronized Set<String> registeredIds() {
      return Collections.unmodifiableSet(Set.copyOf(FACTORIES.keySet()));
   }

   @FunctionalInterface
   public interface Factory {
      UseAction create(JsonObject var1) throws Exception;
   }
}

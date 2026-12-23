package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.config.AddonSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public final class AddonPassThrough {
   static final String OFFER_PREFIX = "#pass:";
   private static final String NO_TYPE = "";
   private static final Map<String, Predicate<Object>> TYPES = new ConcurrentHashMap<>();
   private static final Map<Object, String> TYPE_BY_STATE = new ConcurrentHashMap<>();
   private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();
   private static volatile boolean anyRegistered;
   private static volatile boolean integratedServer;
   private static volatile boolean anyEnabled;
   private static volatile int enabledSettingsVersion = Integer.MIN_VALUE;
   private static final Set<String> CHAIN_TYPES = ConcurrentHashMap.newKeySet();
   private static volatile boolean anyChainTypes;

   private AddonPassThrough() {
   }

   static void register(String modId, String typeId, Predicate<Object> blocks) {
      if (typeId == null || typeId.isBlank() || typeId.length() + "#pass:".length() > 64 || blocks == null) {
         SwingingLanterns.LOGGER.error("Add-on {} registered player pass-through for an invalid type '{}'; it is ignored", modId, typeId);
      } else if (TYPES.putIfAbsent(typeId, blocks) != null) {
         SwingingLanterns.LOGGER.warn("Player pass-through for {} from {} is already registered; it is ignored", typeId, modId);
      } else {
         TYPE_BY_STATE.clear();
         enabledSettingsVersion = Integer.MIN_VALUE;
         anyRegistered = true;
      }
   }

   static void registerHangingChains(String modId, String typeId) {
      register(modId, typeId, state -> false);
      if (registered(typeId)) {
         CHAIN_TYPES.add(typeId);
         anyChainTypes = true;
      }
   }

   public static boolean letsPlayersThroughHangingChains(boolean clientSide) {
      if (anyChainTypes && anyEnabled()) {
         for (String typeId : CHAIN_TYPES) {
            if (letsPlayersThroughType(typeId, clientSide)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean anyRegistered() {
      return anyRegistered;
   }

   public static boolean anyActive() {
      return anyRegistered && anyEnabled();
   }

   public static boolean registered(String typeId) {
      return typeId != null && TYPES.containsKey(typeId);
   }

   public static boolean letsPlayersThrough(Object state, boolean clientSide) {
      if (anyRegistered && anyEnabled()) {
         String type = typeFor(state);
         return type != null && letsPlayersThroughType(type, clientSide);
      } else {
         return false;
      }
   }

   public static boolean letsPlayersThroughType(String typeId, boolean clientSide) {
      return registered(typeId) && AddonSettings.get(typeId).playerPassThrough()
         ? !clientSide || integratedServer || AddonActions.serverOffers("#pass:" + typeId)
         : false;
   }

   public static void setIntegratedServer(boolean running) {
      integratedServer = running;
   }

   static List<String> offerEntries() {
      List<String> entries = new ArrayList<>();

      for (String typeId : TYPES.keySet()) {
         if (AddonSettings.get(typeId).playerPassThrough()) {
            entries.add("#pass:" + typeId);
         }
      }

      entries.sort(null);
      return entries;
   }

   static String typeFor(Object state) {
      if (state == null) {
         return null;
      }

      String known = TYPE_BY_STATE.get(state);
      if (known == null) {
         known = "";

         for (Entry<String, Predicate<Object>> type : TYPES.entrySet()) {
            if (matches(type.getKey(), type.getValue(), state)) {
               known = type.getKey();
               break;
            }
         }

         TYPE_BY_STATE.put(state, known);
      }

      return known.isEmpty() ? null : known;
   }

   private static boolean matches(String typeId, Predicate<Object> blocks, Object state) {
      try {
         return blocks.test(state);
      } catch (RuntimeException | LinkageError failure) {
         if (FAILED.add(typeId)) {
            SwingingLanterns.LOGGER.error("Player pass-through for {} failed testing a block; its blocks stay solid", typeId, failure);
         }

         return false;
      }
   }

   private static boolean anyEnabled() {
      int settingsVersion = AddonSettings.version();
      if (settingsVersion != enabledSettingsVersion) {
         boolean enabled = false;

         for (String typeId : TYPES.keySet()) {
            enabled |= AddonSettings.get(typeId).playerPassThrough();
         }

         anyEnabled = enabled;
         enabledSettingsVersion = settingsVersion;
      }

      return anyEnabled;
   }
}

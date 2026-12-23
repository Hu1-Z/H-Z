package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.ClientRegistrar;
import dev.rilith.swinginglanterns.api.CommonRegistrar;
import dev.rilith.swinginglanterns.api.ServerActionHandler;
import dev.rilith.swinginglanterns.api.SwingBody;
import dev.rilith.swinginglanterns.api.SwingingLanternsAddon;
import dev.rilith.swinginglanterns.api.SwingingType;
import dev.rilith.swinginglanterns.util.StateFacts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

public final class AddonRegistry {
   public static final int API_VERSION = 1;
   private static final Object NO_TYPE = new Object();
   private static final ConcurrentLinkedQueue<SwingingLanternsAddon> QUEUE = new ConcurrentLinkedQueue<>();
   private static final Map<String, SwingingLanternsAddon> ACCEPTED = new ConcurrentHashMap<>();
   private static final Map<String, Integer> REFUSED = new ConcurrentHashMap<>();
   private static final Set<String> COMMON_DONE = ConcurrentHashMap.newKeySet();
   private static final Set<String> CLIENT_DONE = ConcurrentHashMap.newKeySet();
   private static final List<SwingingType<?>> TYPES = new CopyOnWriteArrayList<>();
   private static final List<SwingingType<?>> TYPES_VIEW = Collections.unmodifiableList(TYPES);
   private static final Set<String> TYPE_IDS = ConcurrentHashMap.newKeySet();
   private static final List<AddonRegistry.RegisteredType> REGISTERED_TYPES = new CopyOnWriteArrayList<>();
   private static final Set<String> FWA_CLAIMS = ConcurrentHashMap.newKeySet();
   private static final Map<Object, Object> TYPE_BY_STATE = new ConcurrentHashMap<>();
   private static final Map<Object, SwingBody> BODY_BY_STATE = new ConcurrentHashMap<>();
   private static final List<SwingingType<?>> CHAIN_TYPES = new CopyOnWriteArrayList<>();
   private static final List<SwingingType<?>> CHAIN_TYPES_VIEW = Collections.unmodifiableList(CHAIN_TYPES);
   private static final Map<Object, Object> CHAIN_TYPE_BY_STATE = new ConcurrentHashMap<>();
   private static final Map<Object, SwingBody> CHAIN_BODY_BY_STATE = new ConcurrentHashMap<>();
   private static volatile boolean anyType;
   private static volatile boolean anyChainType;
   public static final int TERRAIN_BODY_NO = 0;
   public static final int TERRAIN_BODY_YES = 1;
   public static final int TERRAIN_BODY_BUSY = 2;
   private static final ThreadLocal<boolean[]> ASKING_TERRAIN_BODY = ThreadLocal.withInitial(() -> new boolean[1]);

   private AddonRegistry() {
   }

   public static void enqueue(SwingingLanternsAddon addon) {
      if (addon != null) {
         QUEUE.add(addon);
      }
   }

   public static boolean physicsAvailable() {
      return true;
   }

   public static synchronized void runCommon() {
      acceptQueued();

      for (SwingingLanternsAddon addon : snapshot()) {
         if (COMMON_DONE.add(addon.modId())) {
            try {
               addon.registerCommon(new AddonRegistry.Common(addon.modId()));
            } catch (RuntimeException | LinkageError failure) {
               SwingingLanterns.LOGGER.error("Add-on {} failed in its common registration; it may not work", addon.modId(), failure);
            }
         }
      }
   }

   public static synchronized void runClient() {
      runCommon();

      for (SwingingLanternsAddon addon : snapshot()) {
         if (CLIENT_DONE.add(addon.modId())) {
            AddonRegistry.Client registrar = new AddonRegistry.Client(addon.modId());

            try {
               addon.registerClient(registrar);
            } catch (RuntimeException | LinkageError failure) {
               SwingingLanterns.LOGGER.error("Add-on {} failed in its client registration; its blocks may stay still", addon.modId(), failure);
            }

            SwingingLanterns.LOGGER
               .info(
                  "Add-on {} registered {} swinging type(s){}",
                  new Object[]{
                     addon.modId(),
                     registrar.types,
                     physicsAvailable() ? "" : " (this Swinging Lanterns jar has no physics: they sway in the wind but cannot be pushed)"
                  }
               );
         }
      }
   }

   private static void acceptQueued() {
      SwingingLanternsAddon addon;
      while ((addon = QUEUE.poll()) != null) {
         String modId;
         int required;
         try {
            modId = addon.modId();
            required = addon.requiredApiVersion();
         } catch (RuntimeException | LinkageError failure) {
            SwingingLanterns.LOGGER.error("An add-on of class {} could not say who it is; it is ignored", addon.getClass().getName(), failure);
            continue;
         }

         if (modId == null || modId.isBlank()) {
            SwingingLanterns.LOGGER.error("An add-on of class {} has no mod id; it is ignored", addon.getClass().getName());
         } else if (required > 1) {
            SwingingLanterns.LOGGER
               .error(
                  "Add-on {} needs Swinging Lanterns API {} but this Swinging Lanterns offers {}; update Swinging Lanterns. The add-on is not loaded.",
                  new Object[]{modId, required, 1}
               );
            REFUSED.put(modId, required);
         } else if (ACCEPTED.putIfAbsent(modId, addon) == null) {
            SwingingLanterns.LOGGER.info("Swinging Lanterns add-on found: {}", modId);
         }
      }
   }

   private static List<SwingingLanternsAddon> snapshot() {
      return new ArrayList<>(ACCEPTED.values());
   }

   public static boolean hasTypes() {
      return anyType;
   }

   public static Set<String> addonIds() {
      return Set.copyOf(ACCEPTED.keySet());
   }

   public static Map<String, Integer> refusedAddons() {
      return Map.copyOf(REFUSED);
   }

   public static List<AddonRegistry.RegisteredType> registeredTypes() {
      return List.copyOf(REGISTERED_TYPES);
   }

   public static Set<String> fancyWorldAnimationsClaims() {
      return Set.copyOf(FWA_CLAIMS);
   }

   public static int fancyWorldAnimationsClaimCount() {
      return FWA_CLAIMS.size();
   }

   public static SwingingType<?> typeFor(Object state) {
      if (anyType && state != null) {
         Object found = TYPE_BY_STATE.get(state);
         if (found == null) {
            found = findType(state);
            Object raced = TYPE_BY_STATE.putIfAbsent(state, found);
            if (raced != null) {
               found = raced;
            }
         }

         return found == NO_TYPE ? null : (SwingingType)found;
      } else {
         return null;
      }
   }

   public static boolean hasChainTypes() {
      return anyChainType;
   }

   public static SwingingType<?> chainTypeFor(Object state) {
      if (anyChainType && state != null) {
         Object found = CHAIN_TYPE_BY_STATE.get(state);
         if (found == null) {
            found = findType(CHAIN_TYPES, state);
            Object raced = CHAIN_TYPE_BY_STATE.putIfAbsent(state, found);
            if (raced != null) {
               found = raced;
            }
         }

         return found == NO_TYPE ? null : (SwingingType)found;
      } else {
         return null;
      }
   }

   public static SwingBody chainBodyFor(SwingingType<?> type, Object state) {
      return bodyFor(type, state, CHAIN_BODY_BY_STATE);
   }

   public static List<SwingingType<?>> chainTypes() {
      return CHAIN_TYPES_VIEW;
   }

   public static List<SwingingType<?>> swingingTypes() {
      return TYPES_VIEW;
   }

   private static Object findType(Object state) {
      return findType(TYPES, state);
   }

   private static Object findType(List<SwingingType<?>> types, Object state) {
      for (SwingingType type : types) {
         try {
            if (type.claims(state)) {
               return type;
            }
         } catch (ClassCastException var5) {
         } catch (RuntimeException | LinkageError failure) {
            SwingingLanterns.LOGGER
               .error("Swinging type {} failed deciding whether it claims {}; it is skipped for that state", new Object[]{type.id(), state, failure});
         }
      }

      return NO_TYPE;
   }

   public static SwingBody bodyFor(SwingingType type, Object state) {
      return bodyFor(type, state, BODY_BY_STATE);
   }

   private static SwingBody bodyFor(SwingingType type, Object state, Map<Object, SwingBody> cache) {
      if (type != null && state != null) {
         SwingBody body = cache.get(state);
         if (body != null) {
            return body;
         }

         try {
            body = type.body(state);
         } catch (RuntimeException | LinkageError failure) {
            SwingingLanterns.LOGGER.error("Swinging type {} failed giving the body of {}", new Object[]{type.id(), state, failure});
            body = null;
         }

         if (body == null) {
            return null;
         }

         SwingBody raced = cache.putIfAbsent(state, body);
         return raced != null ? raced : body;
      } else {
         return null;
      }
   }

   public static boolean claimsTerrainBody(Object state) {
      SwingingType<?> type = typeFor(state);
      if (type == null) {
         return false;
      }

      SwingBody body = bodyFor(type, state);
      return body != null && (body.hangsFromChains() || body.swingsBlockModel());
   }

   public static int terrainBody(Object state) {
      boolean[] asking = ASKING_TERRAIN_BODY.get();
      if (asking[0]) {
         return 2;
      }

      asking[0] = true;

      try {
         return claimsTerrainBody(state) ? 1 : 0;
      } finally {
         asking[0] = false;
      }
   }

   public static void clearCaches() {
      TYPE_BY_STATE.clear();
      BODY_BY_STATE.clear();
      CHAIN_TYPE_BY_STATE.clear();
      CHAIN_BODY_BY_STATE.clear();
      StateFacts.invalidate();
   }

   private static final class Client implements ClientRegistrar {
      private final String modId;
      private int types;

      private Client(String modId) {
         this.modId = modId;
      }

      @Override
      public void swingingType(SwingingType<?> type) {
         if (type != null) {
            String id = type.id();
            if (id == null || id.isBlank()) {
               SwingingLanterns.LOGGER.error("Add-on {} registered a swinging type with no id; it is ignored", this.modId);
            } else if (!AddonRegistry.TYPE_IDS.add(id)) {
               SwingingLanterns.LOGGER.warn("Swinging type {} is already registered; the second registration from {} is ignored", id, this.modId);
            } else {
               AddonRegistry.TYPES.add(type);
               AddonRegistry.REGISTERED_TYPES.add(new AddonRegistry.RegisteredType(id, this.modId));
               this.types++;
               AddonRegistry.clearCaches();
               AddonRegistry.anyType = true;
               StateFacts.invalidate();
            }
         }
      }

      @Override
      public void hangingChains(SwingingType<?> type) {
         if (type != null) {
            String id = type.id();
            if (id == null || id.isBlank()) {
               SwingingLanterns.LOGGER.error("Add-on {} registered hanging chains with no type id; they are ignored", this.modId);
            } else if (!AddonRegistry.TYPE_IDS.add(id)) {
               SwingingLanterns.LOGGER.warn("Swinging type {} is already registered; the second registration from {} is ignored", id, this.modId);
            } else {
               AddonRegistry.CHAIN_TYPES.add(type);
               AddonRegistry.REGISTERED_TYPES.add(new AddonRegistry.RegisteredType(id, this.modId));
               this.types++;
               AddonRegistry.clearCaches();
               AddonRegistry.anyChainType = true;
               StateFacts.invalidate();
            }
         }
      }

      @Override
      public void claimFromFancyWorldAnimations(String blockId) {
         if (blockId != null && !blockId.isBlank()) {
            AddonRegistry.FWA_CLAIMS.add(blockId);
         }
      }
   }

   private static final class Common implements CommonRegistrar {
      private final String modId;

      private Common(String modId) {
         this.modId = modId;
      }

      @Override
      public String modId() {
         return this.modId;
      }

      @Override
      public void serverAction(String actionId, ServerActionHandler handler) {
         AddonActions.register(this.modId, actionId, handler);
      }

      @Override
      public void playerPassThrough(String typeId, Predicate<Object> blockStates) {
         AddonPassThrough.register(this.modId, typeId, blockStates);
      }

      @Override
      public void playerPassThroughHangingChains(String typeId) {
         AddonPassThrough.registerHangingChains(this.modId, typeId);
      }
   }

   public record RegisteredType(String typeId, String modId) {
   }
}

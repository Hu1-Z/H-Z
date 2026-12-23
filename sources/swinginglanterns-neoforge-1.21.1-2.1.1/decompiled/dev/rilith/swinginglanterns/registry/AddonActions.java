package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.ServerActionHandler;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;

public final class AddonActions {
   public static final int MAX_ID_LENGTH = 64;
   public static final int MAX_ACTIONS = 64;
   private static final int BURST = 6;
   private static final long REFILL_MS = 150L;
   private static final Map<String, ServerActionHandler> HANDLERS = new ConcurrentHashMap<>();
   private static final Map<Object, long[]> BUCKETS = new WeakHashMap<>();
   private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();
   private static volatile Set<String> offered = Set.of();
   private static volatile AddonActions.Sender sender;

   private AddonActions() {
   }

   static void register(String modId, String actionId, ServerActionHandler handler) {
      if (actionId != null && !actionId.isBlank() && actionId.length() <= 64 && handler != null) {
         if (HANDLERS.size() >= 64 || HANDLERS.putIfAbsent(actionId, handler) != null) {
            SwingingLanterns.LOGGER.warn("Server action {} from {} is already registered or one too many; it is ignored", actionId, modId);
         }
      } else {
         SwingingLanterns.LOGGER.error("Add-on {} registered a server action with an invalid id '{}'; it is ignored", modId, actionId);
      }
   }

   public static boolean anyHandlers() {
      return !HANDLERS.isEmpty() || AddonPassThrough.anyRegistered();
   }

   public static List<String> handlerIds() {
      List<String> ids = new ArrayList<>(HANDLERS.keySet());
      ids.sort(null);

      for (String entry : AddonPassThrough.offerEntries()) {
         if (ids.size() < 64) {
            ids.add(entry);
         }
      }

      return ids;
   }

   public static void dispatch(Object player, Object level, String actionId, long blockPos, int data, long nowMs) {
      ServerActionHandler handler = actionId == null ? null : HANDLERS.get(actionId);
      if (handler != null && takeToken(player, nowMs)) {
         try {
            handler.handle(player, level, blockPos, data);
         } catch (RuntimeException | LinkageError failure) {
            if (FAILED.add(actionId)) {
               SwingingLanterns.LOGGER.error("Server action {} failed; it is not reported again", actionId, failure);
            }
         }
      }
   }

   private static boolean takeToken(Object player, long nowMs) {
      synchronized (BUCKETS) {
         long[] bucket = BUCKETS.computeIfAbsent(player, ignored -> new long[]{6L, nowMs});
         long refilled = Math.max(0L, nowMs - bucket[1]) / 150L;
         if (refilled > 0L) {
            bucket[0] = Math.min(6L, bucket[0] + refilled);
            bucket[1] += refilled * 150L;
         }

         if (bucket[0] <= 0L) {
            return false;
         }

         bucket[0]--;
         return true;
      }
   }

   public static void onServerOffer(Collection<String> actionIds) {
      Set<String> ids = ConcurrentHashMap.newKeySet();
      if (actionIds != null) {
         for (String id : actionIds) {
            if (id != null && !id.isBlank() && id.length() <= 64 && ids.size() < 64) {
               ids.add(id);
            }
         }
      }

      Set<String> previous = offered;
      offered = Set.copyOf(ids);
      if (!offered.isEmpty() && !offered.equals(previous) && !AddonRegistry.addonIds().isEmpty()) {
         SwingingLanterns.LOGGER.info("This server offers the add-on actions {}", offered);
      }
   }

   public static void clearServerOffer() {
      offered = Set.of();
   }

   public static void installSender(AddonActions.Sender newSender) {
      sender = newSender;
   }

   public static boolean serverOffers(String actionId) {
      return actionId != null && offered.contains(actionId);
   }

   public static boolean request(String actionId, long blockPos, int data) {
      AddonActions.Sender current = sender;
      if (current != null && serverOffers(actionId)) {
         try {
            return current.send(actionId, blockPos, data);
         } catch (RuntimeException failure) {
            SwingingLanterns.LOGGER.warn("Could not ask the server for {}: {}", actionId, failure.toString());
            return false;
         }
      } else {
         return false;
      }
   }

   @FunctionalInterface
   public interface Sender {
      boolean send(String var1, long var2, int var4);
   }
}

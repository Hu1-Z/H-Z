package bin.cnpcplus.perf;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.neoforged.bus.api.IEventBus;
import noppes.npcs.api.wrapper.WrapperNpcAPI;

public final class CollideEventGate {
   private static final long RECHECK_INTERVAL_NANOS = 2000000000L;
   private static Field listenersField;
   private static boolean busUnknown;
   private static long lastCheckNanos;
   private static boolean cachedHasListeners = true;
   private static final Map<Object, Boolean> UNUSED = new ConcurrentHashMap<>(0);

   private CollideEventGate() {
   }

   public static boolean apiMayListen() {
      if (!busUnknown && listenersField != null) {
         long now = System.nanoTime();
         if (now - lastCheckNanos < 2000000000L) {
            return cachedHasListeners;
         }

         lastCheckNanos = now;

         try {
            cachedHasListeners = !(listenersField.get(WrapperNpcAPI.EVENT_BUS) instanceof Map<?, ?> map && map.isEmpty());
         } catch (Throwable t) {
            busUnknown = true;
            cachedHasListeners = true;
         }

         return cachedHasListeners;
      } else {
         return true;
      }
   }

   static {
      try {
         IEventBus bus = WrapperNpcAPI.EVENT_BUS;
         Field f = bus.getClass().getDeclaredField("listeners");
         f.setAccessible(true);
         Object value = f.get(bus);
         if (value instanceof Map) {
            listenersField = f;
         } else {
            busUnknown = true;
         }
      } catch (Throwable t) {
         busUnknown = true;
      }
   }
}

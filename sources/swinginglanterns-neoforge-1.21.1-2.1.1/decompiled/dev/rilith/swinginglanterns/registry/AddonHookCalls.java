package dev.rilith.swinginglanterns.registry;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.DelegateHooks;
import dev.rilith.swinginglanterns.api.SwingListener;
import dev.rilith.swinginglanterns.api.SwingingType;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class AddonHookCalls {
   private static final Set<String> FAILED = ConcurrentHashMap.newKeySet();

   private AddonHookCalls() {
   }

   public static SwingListener listener(SwingingType<?> type) {
      try {
         SwingListener listener = type.listener();
         return listener == null ? SwingListener.NONE : listener;
      } catch (RuntimeException | LinkageError failure) {
         failed(type, "listener", failure);
         return SwingListener.NONE;
      }
   }

   public static void beforeImmediateDraw(SwingingType<?> type, Object blockEntity) {
      try {
         DelegateHooks hooks = type.hooks();
         if (hooks != null) {
            hooks.beforeImmediateDraw(blockEntity);
         }
      } catch (RuntimeException | LinkageError failure) {
         failed(type, "beforeImmediateDraw", failure);
      }
   }

   public static void afterImmediateDraw(SwingingType<?> type, Object blockEntity) {
      try {
         DelegateHooks hooks = type.hooks();
         if (hooks != null) {
            hooks.afterImmediateDraw(blockEntity);
         }
      } catch (RuntimeException | LinkageError failure) {
         failed(type, "afterImmediateDraw", failure);
      }
   }

   public static void afterExtract(SwingingType<?> type, Object blockEntity, Object renderState) {
      try {
         DelegateHooks hooks = type.hooks();
         if (hooks != null) {
            hooks.afterExtract(blockEntity, renderState);
         }
      } catch (RuntimeException | LinkageError failure) {
         failed(type, "afterExtract", failure);
      }
   }

   private static void failed(SwingingType<?> type, String call, Throwable failure) {
      String id = safeId(type);
      if (FAILED.add(id + "#" + call)) {
         SwingingLanterns.LOGGER.error("Swinging type {} failed in {}; it is not reported again", new Object[]{id, call, failure});
      }
   }

   private static String safeId(SwingingType<?> type) {
      try {
         return String.valueOf(type.id());
      } catch (RuntimeException | LinkageError failure) {
         return type.getClass().getName();
      }
   }
}

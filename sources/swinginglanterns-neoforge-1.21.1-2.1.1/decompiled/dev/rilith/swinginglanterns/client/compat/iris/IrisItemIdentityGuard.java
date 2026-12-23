package dev.rilith.swinginglanterns.client.compat.iris;

import dev.rilith.swinginglanterns.SwingingLanterns;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;

public final class IrisItemIdentityGuard {
   private static final String[] STATE_CLASSES = new String[]{
      "net.irisshaders.iris.uniforms.CapturedRenderingState", "net.coderbot.iris.uniforms.CapturedRenderingState"
   };
   private static final long NOTHING_SAVED = Long.MIN_VALUE;
   private static boolean resolved;
   private static MethodHandle getItem;
   private static MethodHandle setItem;
   private static MethodHandle getBlockEntity;
   private static MethodHandle setBlockEntity;

   private IrisItemIdentityGuard() {
   }

   public static long save() {
      if (!isAvailable()) {
         return Long.MIN_VALUE;
      }

      try {
         int item = (int)getItem.invokeExact();
         int blockEntity = (int)getBlockEntity.invokeExact();
         return (long)item << 32 | blockEntity & 4294967295L;
      } catch (Throwable failure) {
         disable(failure);
         return Long.MIN_VALUE;
      }
   }

   public static void restore(long saved) {
      if (saved != Long.MIN_VALUE && isAvailable()) {
         try {
            setItem.invokeExact((int)((int)(saved >> 32)));
            setBlockEntity.invokeExact((int)((int)saved));
         } catch (Throwable failure) {
            disable(failure);
         }
      }
   }

   private static boolean isAvailable() {
      if (!resolved) {
         resolved = true;
         resolve();
      }

      return setBlockEntity != null;
   }

   private static void resolve() {
      for (String name : STATE_CLASSES) {
         Class<?> stateClass = loadClass(name);
         if (stateClass != null) {
            try {
               Lookup lookup = MethodHandles.publicLookup();
               Object instance = (Object)lookup.findStaticGetter(stateClass, "INSTANCE", stateClass).invoke();
               MethodType getter = MethodType.methodType(int.class);
               MethodType setter = MethodType.methodType(void.class, int.class);
               MethodHandle itemGetter = lookup.findVirtual(stateClass, "getCurrentRenderedItem", getter).bindTo(instance);
               MethodHandle itemSetter = lookup.findVirtual(stateClass, "setCurrentRenderedItem", setter).bindTo(instance);
               MethodHandle blockEntityGetter = lookup.findVirtual(stateClass, "getCurrentRenderedBlockEntity", getter).bindTo(instance);
               MethodHandle blockEntitySetter = lookup.findVirtual(stateClass, "setCurrentBlockEntity", setter).bindTo(instance);
               getItem = itemGetter;
               setItem = itemSetter;
               getBlockEntity = blockEntityGetter;
               setBlockEntity = blockEntitySetter;
               SwingingLanterns.LOGGER.info("Found {}: swinging lanterns put its item identity back after each draw", name);
               return;
            } catch (Throwable var13) {
            }
         }
      }
   }

   private static void disable(Throwable failure) {
      if (setBlockEntity != null) {
         SwingingLanterns.LOGGER.warn("Could not keep the shader mod's item identity in step around swinging lanterns; the guard is off", failure);
      }

      getItem = null;
      setItem = null;
      getBlockEntity = null;
      setBlockEntity = null;
   }

   private static Class<?> loadClass(String name) {
      ClassLoader contextLoader = Thread.currentThread().getContextClassLoader();
      ClassLoader fallbackLoader = IrisItemIdentityGuard.class.getClassLoader();

      try {
         return Class.forName(name, false, contextLoader == null ? fallbackLoader : contextLoader);
      } catch (Throwable firstFailure) {
         if (fallbackLoader != null && fallbackLoader != contextLoader) {
            try {
               return Class.forName(name, false, fallbackLoader);
            } catch (Throwable var5) {
            }
         }

         return null;
      }
   }
}

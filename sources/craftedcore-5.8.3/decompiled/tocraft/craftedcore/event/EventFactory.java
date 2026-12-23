package tocraft.craftedcore.event;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.InteractionResult;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class EventFactory {
   @Contract(value = "_ -> new", pure = true)
   @NotNull
   public static <T> Event<T> createWithCallback(Function<List<T>, T> invoker) {
      return new Event<>(invoker);
   }

   @SafeVarargs
   @NotNull
   public static <T> Event<T> createWithInteractionResult(T... typeGetter) {
      return createWithInteractionResult((Class<T>)typeGetter.getClass().getComponentType());
   }

   @Contract(value = "_ -> new", pure = true)
   @NotNull
   public static <T> Event<T> createWithInteractionResult(Class<T> clazz) {
      return new Event<>(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, (proxy, method, args) -> {
         for (T listener : listeners) {
            Object result = MethodHandles.lookup().unreflect(method).bindTo(listener).invokeWithArguments(args);
            if (result != InteractionResult.PASS) {
               return result;
            }
         }

         return InteractionResult.PASS;
      }));
   }

   @SafeVarargs
   @NotNull
   public static <T> Event<T> createWithVoid(T... typeGetter) {
      return createWithVoid((Class<T>)typeGetter.getClass().getComponentType());
   }

   @Contract(value = "_ -> new", pure = true)
   @NotNull
   public static <T> Event<T> createWithVoid(Class<T> clazz) {
      return new Event<>(listeners -> (T)Proxy.newProxyInstance(EventFactory.class.getClassLoader(), new Class[]{clazz}, (proxy, method, args) -> {
         for (T listener : listeners) {
            MethodHandles.lookup().unreflect(method).bindTo(listener).invokeWithArguments(args);
         }

         return null;
      }));
   }
}

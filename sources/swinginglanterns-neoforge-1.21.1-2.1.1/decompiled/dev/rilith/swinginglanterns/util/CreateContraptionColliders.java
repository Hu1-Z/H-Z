package dev.rilith.swinginglanterns.util;

import java.lang.reflect.Method;
import java.util.Optional;

public final class CreateContraptionColliders {
   private static final ClassValue<Optional<Method>> INVALIDATE = new ClassValue<Optional<Method>>() {
      protected Optional<Method> computeValue(Class<?> type) {
         try {
            return Optional.of(type.getMethod("invalidateColliders"));
         } catch (NoSuchMethodException | RuntimeException missing) {
            return Optional.empty();
         }
      }
   };

   private CreateContraptionColliders() {
   }

   public static void invalidate(Object contraption) {
      Method invalidate = INVALIDATE.get(contraption.getClass()).orElse(null);
      if (invalidate != null) {
         try {
            invalidate.invoke(contraption);
         } catch (ReflectiveOperationException | RuntimeException var3) {
         }
      }
   }
}

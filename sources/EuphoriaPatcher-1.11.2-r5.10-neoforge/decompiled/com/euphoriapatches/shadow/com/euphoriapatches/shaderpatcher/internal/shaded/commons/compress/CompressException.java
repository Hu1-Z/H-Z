package com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.compress;

import com.euphoriapatches.shadow.com.euphoriapatches.shaderpatcher.internal.shaded.commons.lang3.function.Suppliers;
import java.io.IOException;
import java.util.function.Supplier;

public class CompressException extends IOException {
   private static final long serialVersionUID = 1L;

   protected static <T, E extends Throwable> T requireNonNull(Class<? super E> cls, T obj, Supplier<String> messageSupplier) throws E {
      if (obj == null) {
         try {
            cls.getConstructor(String.class).newInstance(Suppliers.get(messageSupplier));
         } catch (ReflectiveOperationException | SecurityException e) {
            new CompressException(Suppliers.get(messageSupplier), e);
         }
      }

      return obj;
   }

   public CompressException() {
   }

   public CompressException(String message) {
      super(message);
   }

   public CompressException(String message, Throwable cause) {
      super(message, cause);
   }

   public CompressException(Throwable cause) {
      super(cause);
   }
}

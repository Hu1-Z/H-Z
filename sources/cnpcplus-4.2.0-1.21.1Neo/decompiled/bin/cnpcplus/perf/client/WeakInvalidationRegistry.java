package bin.cnpcplus.perf.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public final class WeakInvalidationRegistry {
   private final Set<WeakInvalidationRegistry.Resettable> models = Collections.newSetFromMap(new WeakHashMap<>());

   public synchronized void register(WeakInvalidationRegistry.Resettable model) {
      this.models.add(model);
   }

   public void resetAll() {
      RuntimeException first = null;
      ArrayList<WeakInvalidationRegistry.Resettable> snapshot;
      synchronized (this) {
         snapshot = new ArrayList<>(this.models);
      }

      for (WeakInvalidationRegistry.Resettable model : snapshot) {
         try {
            model.cnpcplus$resetRenderCache();
         } catch (RuntimeException e) {
            if (first == null) {
               first = e;
            } else {
               first.addSuppressed(e);
            }
         }
      }

      if (first != null) {
         throw first;
      }
   }

   public interface Resettable {
      void cnpcplus$resetRenderCache();
   }
}

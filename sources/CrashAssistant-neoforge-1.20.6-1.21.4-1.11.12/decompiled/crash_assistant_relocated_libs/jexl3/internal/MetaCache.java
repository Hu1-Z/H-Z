package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlCache;
import java.lang.ref.Reference;
import java.lang.ref.ReferenceQueue;
import java.lang.ref.WeakReference;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntFunction;

final class MetaCache {
   private final IntFunction<JexlCache<?, ?>> factory;
   private final Set<Reference<JexlCache<?, ?>>> references;
   private final ReferenceQueue<JexlCache<?, ?>> queue;

   MetaCache(IntFunction<JexlCache<?, ?>> factory) {
      this.factory = factory;
      this.references = new HashSet<>();
      this.queue = new ReferenceQueue<>();
   }

   <K, V> JexlCache<K, V> createCache(int capacity) {
      if (capacity > 0) {
         JexlCache<K, V> cache = (JexlCache<K, V>)this.factory.apply(capacity);
         if (cache != null) {
            synchronized (this.references) {
               this.references.add(new WeakReference<>(cache, this.queue));
               this.cleanUp();
            }
         }

         return cache;
      } else {
         return null;
      }
   }

   void clearCaches() {
      synchronized (this.references) {
         for (Reference<JexlCache<?, ?>> ref : this.references) {
            JexlCache<?, ?> cache = ref.get();
            if (cache != null) {
               cache.clear();
            }
         }

         this.cleanUp();
      }
   }

   private int cleanUp() {
      Reference<JexlCache<?, ?>> reference;
      while ((reference = (Reference<JexlCache<?, ?>>)this.queue.poll()) != null) {
         this.references.remove(reference);
      }

      return this.references.size();
   }

   int size() {
      synchronized (this.references) {
         return this.cleanUp();
      }
   }
}

package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlCache;
import java.lang.ref.SoftReference;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public class SoftCache<K, V> implements JexlCache<K, V> {
   protected static final float LOAD_FACTOR = 0.75F;
   protected final int capacity;
   protected volatile SoftReference<Map<K, V>> reference;

   public static <K, V> Map<K, V> createSynchronizedLinkedHashMap(final int capacity) {
      return Collections.synchronizedMap(new LinkedHashMap<K, V>(capacity, 0.75F, true) {
         private static final long serialVersionUID = 1L;

         @Override
         protected boolean removeEldestEntry(Entry<K, V> eldest) {
            return super.size() > capacity;
         }
      });
   }

   public SoftCache(int theSize) {
      this.capacity = theSize;
   }

   @Override
   public int capacity() {
      return this.capacity;
   }

   @Override
   public void clear() {
      SoftReference<Map<K, V>> ref = this.reference;
      if (ref != null) {
         this.reference = null;
         Map<K, V> map = ref.get();
         if (map != null) {
            map.clear();
         }
      }
   }

   protected <KT, VT> Map<KT, VT> createMap(int cacheSize) {
      return createSynchronizedLinkedHashMap(cacheSize);
   }

   @Override
   public Collection<Entry<K, V>> entries() {
      SoftReference<Map<K, V>> ref = this.reference;
      Map<K, V> map = ref != null ? ref.get() : null;
      return map == null ? Collections.emptyList() : map.entrySet();
   }

   @Override
   public V get(K key) {
      SoftReference<Map<K, V>> ref = this.reference;
      Map<K, V> map = ref != null ? ref.get() : null;
      return map != null ? map.get(key) : null;
   }

   @Override
   public V put(K key, V script) {
      SoftReference<Map<K, V>> ref = this.reference;
      Map<K, V> map = ref != null ? ref.get() : null;
      if (map == null) {
         synchronized (this) {
            ref = this.reference;
            map = ref != null ? ref.get() : null;
            if (map == null) {
               map = this.createMap(this.capacity);
               this.reference = new SoftReference<>(map);
            }
         }
      }

      return map.put(key, script);
   }

   @Override
   public int size() {
      SoftReference<Map<K, V>> ref = this.reference;
      Map<K, V> map = ref != null ? ref.get() : null;
      return map != null ? map.size() : 0;
   }
}

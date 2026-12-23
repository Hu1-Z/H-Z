package bin.cnpcplus.perf.client;

import java.util.Iterator;
import java.util.LinkedHashMap;

public final class BoundedLru<K, V> {
   private final LinkedHashMap<K, V> entries = new LinkedHashMap<>(16, 0.75F, true);
   private int capacity;

   public BoundedLru(int capacity) {
      this.setCapacity(capacity);
   }

   public V get(K key) {
      return this.entries.get(key);
   }

   public void put(K key, V value) {
      this.entries.put(key, value);
      this.trim();
   }

   public void clear() {
      this.entries.clear();
   }

   public int size() {
      return this.entries.size();
   }

   public void setCapacity(int capacity) {
      if (capacity < 1) {
         throw new IllegalArgumentException("capacity must be positive");
      }

      this.capacity = capacity;
      this.trim();
   }

   private void trim() {
      while (this.entries.size() > this.capacity) {
         Iterator<K> it = this.entries.keySet().iterator();
         it.next();
         it.remove();
      }
   }
}

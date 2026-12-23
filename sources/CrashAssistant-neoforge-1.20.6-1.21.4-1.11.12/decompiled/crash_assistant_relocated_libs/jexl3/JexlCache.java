package crash_assistant_relocated_libs.jexl3;

import java.util.Collection;
import java.util.Collections;
import java.util.Map.Entry;

public interface JexlCache<K, V> {
   int capacity();

   void clear();

   default Collection<Entry<K, V>> entries() {
      return Collections.emptyList();
   }

   V get(K var1);

   V put(K var1, V var2);

   int size();

   interface Reference {
      Object getCache();

      void setCache(Object var1);
   }
}

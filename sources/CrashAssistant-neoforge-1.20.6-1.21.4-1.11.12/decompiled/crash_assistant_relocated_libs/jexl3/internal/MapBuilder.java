package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class MapBuilder implements JexlArithmetic.MapBuilder {
   protected final Map<Object, Object> map;

   public MapBuilder(int size) {
      this(size, false);
   }

   public MapBuilder(int size, boolean extended) {
      this.map = extended ? new LinkedHashMap<>(size) : new HashMap<>(size);
   }

   public Map<Object, Object> create() {
      return this.map;
   }

   @Override
   public void put(Object key, Object value) {
      this.map.put(key, value);
   }
}

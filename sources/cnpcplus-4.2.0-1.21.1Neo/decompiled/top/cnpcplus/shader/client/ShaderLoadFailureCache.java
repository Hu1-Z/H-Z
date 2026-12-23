package top.cnpcplus.shader.client;

import java.util.HashSet;
import java.util.Set;

final class ShaderLoadFailureCache {
   private final Set<String> ids = new HashSet<>();

   boolean contains(String id) {
      return this.ids.contains(id);
   }

   void add(String id) {
      this.ids.add(id);
   }

   void remove(String id) {
      this.ids.remove(id);
   }

   void clear() {
      this.ids.clear();
   }
}

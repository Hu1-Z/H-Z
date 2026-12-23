package snownee.kiwi;

import java.util.Map;

public class KiwiAnnotationData {
   private String target;
   private Map<String, Object> data;

   public void setTarget(String target) {
      this.target = target;
   }

   public void setData(Map<String, Object> data) {
      this.data = data;
   }

   public String getTarget() {
      return this.target;
   }

   public Map<String, Object> getData() {
      return this.data == null ? Map.of() : this.data;
   }
}

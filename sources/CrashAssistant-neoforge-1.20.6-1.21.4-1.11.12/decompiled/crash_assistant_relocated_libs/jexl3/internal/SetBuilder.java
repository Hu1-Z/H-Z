package crash_assistant_relocated_libs.jexl3.internal;

import crash_assistant_relocated_libs.jexl3.JexlArithmetic;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

public class SetBuilder implements JexlArithmetic.SetBuilder {
   protected final Set<Object> set;

   public SetBuilder(int size) {
      this(size, false);
   }

   public SetBuilder(int size, boolean extended) {
      this.set = extended ? new LinkedHashSet<>(size) : new HashSet<>(size);
   }

   @Override
   public void add(Object value) {
      this.set.add(value);
   }

   public Set<?> create() {
      return this.set;
   }
}

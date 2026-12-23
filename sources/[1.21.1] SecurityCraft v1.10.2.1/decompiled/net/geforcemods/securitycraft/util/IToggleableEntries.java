package net.geforcemods.securitycraft.util;

import java.util.Map;
import java.util.function.ToIntFunction;

public interface IToggleableEntries<T> {
   default void toggleFilter(T type) {
      this.setFilter(type, !this.getFilter(type));
   }

   void setFilter(T var1, boolean var2);

   boolean getFilter(T var1);

   Map<T, Boolean> getFilters();

   default ToIntFunction<T> getComparatorOutputFunction() {
      return t -> 0;
   }

   T getDefaultType();

   default String getDefaultTypeName() {
      return this.getDefaultType().toString();
   }
}

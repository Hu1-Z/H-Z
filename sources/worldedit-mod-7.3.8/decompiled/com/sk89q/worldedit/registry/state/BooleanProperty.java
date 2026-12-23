package com.sk89q.worldedit.registry.state;

import java.util.List;
import javax.annotation.Nullable;

public class BooleanProperty extends AbstractProperty<Boolean> {
   public BooleanProperty(final String name, final List<Boolean> values) {
      super(name, values);
   }

   @Nullable
   public Boolean getValueFor(String string) {
      boolean val = Boolean.parseBoolean(string);
      if (!this.getValues().contains(val)) {
         throw new IllegalArgumentException("Invalid boolean value: " + string + ". Must be in " + this.getValues().toString());
      } else {
         return val;
      }
   }
}

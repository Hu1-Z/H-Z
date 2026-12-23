package com.sk89q.worldedit.registry.state;

import java.util.List;
import javax.annotation.Nullable;

public class EnumProperty extends AbstractProperty<String> {
   public EnumProperty(final String name, final List<String> values) {
      super(name, values);
   }

   @Nullable
   public String getValueFor(String string) {
      if (!this.getValues().contains(string)) {
         throw new IllegalArgumentException("Invalid value: " + string + ". Must be in " + this.getValues().toString());
      } else {
         return string;
      }
   }
}

package com.sk89q.worldedit.registry.state;

import java.util.List;
import javax.annotation.Nullable;

public class IntegerProperty extends AbstractProperty<Integer> {
   public IntegerProperty(final String name, final List<Integer> values) {
      super(name, values);
   }

   @Nullable
   public Integer getValueFor(String string) {
      try {
         int val = Integer.parseInt(string);
         if (!this.getValues().contains(val)) {
            throw new IllegalArgumentException("Invalid int value: " + string + ". Must be in " + this.getValues().toString());
         } else {
            return val;
         }
      } catch (NumberFormatException e) {
         throw new IllegalArgumentException("Invalid int value: " + string + ". Not an int.");
      }
   }
}

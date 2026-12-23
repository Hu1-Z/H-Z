package com.sk89q.worldedit.registry.state;

import com.sk89q.worldedit.util.Direction;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;

public class DirectionalProperty extends AbstractProperty<Direction> {
   public DirectionalProperty(final String name, final List<Direction> values) {
      super(name, values);
   }

   @Nullable
   public Direction getValueFor(final String string) {
      Direction direction = Direction.valueOf(string.toUpperCase(Locale.ROOT));
      if (!this.getValues().contains(direction)) {
         throw new IllegalArgumentException("Invalid direction value: " + string + ". Must be in " + this.getValues().toString());
      } else {
         return direction;
      }
   }
}

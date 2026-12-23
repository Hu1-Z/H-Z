package com.sk89q.worldedit.fabric.internal;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import com.sk89q.worldedit.registry.state.Property;
import java.util.List;
import java.util.Optional;
import net.minecraft.class_2769;

class PropertyAdapter<T extends Comparable<T>> implements Property<T> {
   private final class_2769<T> property;
   private final List<T> values;

   public PropertyAdapter(class_2769<T> property) {
      this.property = property;
      this.values = ImmutableList.copyOf(property.method_11898());
   }

   @Override
   public String getName() {
      return this.property.method_11899();
   }

   @Override
   public List<T> getValues() {
      return this.values;
   }

   public T getValueFor(String string) throws IllegalArgumentException {
      Optional<T> val = this.property.method_11900(string);
      Preconditions.checkArgument(val.isPresent(), "%s has no value for %s", this.getName(), string);
      return val.get();
   }

   @Override
   public int hashCode() {
      return this.getName().hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof Property) ? false : this.getName().equals(((Property)obj).getName());
   }
}

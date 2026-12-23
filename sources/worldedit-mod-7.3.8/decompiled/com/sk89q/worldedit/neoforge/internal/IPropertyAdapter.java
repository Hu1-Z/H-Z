package com.sk89q.worldedit.neoforge.internal;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableList;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.level.block.state.properties.Property;

class IPropertyAdapter<T extends Comparable<T>> implements com.sk89q.worldedit.registry.state.Property<T> {
   private final Property<T> property;
   private final List<T> values;

   public IPropertyAdapter(Property<T> property) {
      this.property = property;
      this.values = ImmutableList.copyOf(property.getPossibleValues());
   }

   @Override
   public String getName() {
      return this.property.getName();
   }

   @Override
   public List<T> getValues() {
      return this.values;
   }

   public T getValueFor(String string) throws IllegalArgumentException {
      Optional<T> val = this.property.getValue(string);
      Preconditions.checkArgument(val.isPresent(), "%s has no value for %s", this.getName(), string);
      return val.get();
   }

   @Override
   public int hashCode() {
      return this.getName().hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof com.sk89q.worldedit.registry.state.Property)
         ? false
         : this.getName().equals(((com.sk89q.worldedit.registry.state.Property)obj).getName());
   }
}

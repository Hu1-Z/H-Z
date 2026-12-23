package com.sk89q.worldedit.registry.state;

import java.util.List;

public abstract class AbstractProperty<T> implements Property<T> {
   private final String name;
   private final List<T> values;

   public AbstractProperty(final String name, final List<T> values) {
      this.name = name;
      this.values = values;
   }

   @Override
   public List<T> getValues() {
      return this.values;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String toString() {
      return this.getClass().getSimpleName() + "{name=" + this.name + "}";
   }

   @Override
   public int hashCode() {
      return this.name.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      return !(obj instanceof Property) ? false : this.getName().equals(((Property)obj).getName());
   }
}

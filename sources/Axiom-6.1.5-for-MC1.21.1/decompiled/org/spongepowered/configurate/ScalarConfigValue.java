package org.spongepowered.configurate;

import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.Nullable;

final class ScalarConfigValue<N extends ScopedConfigurationNode<N>, A extends AbstractConfigurationNode<N, A>> implements ConfigValue<N, A> {
   private final A holder;
   private volatile @Nullable Object value;

   ScalarConfigValue(final A holder) {
      this.holder = holder;
   }

   @Override
   public @Nullable Object get() {
      return this.value;
   }

   @Override
   public void set(final @Nullable Object value) {
      if (value != null && !this.holder.options().acceptsType(value.getClass())) {
         throw new IllegalArgumentException("Configuration does not accept objects of type " + value.getClass());
      }

      this.value = value;
   }

   @Override
   public @Nullable A putChild(final Object key, final @Nullable A value) {
      return null;
   }

   @Override
   public @Nullable A putChildIfAbsent(final Object key, final @Nullable A value) {
      return null;
   }

   @Override
   public @Nullable A child(final @Nullable Object key) {
      return null;
   }

   @Override
   public Iterable<A> iterateChildren() {
      return Collections.emptySet();
   }

   public ScalarConfigValue<N, A> copy(final A holder) {
      ScalarConfigValue<N, A> copy = new ScalarConfigValue<>(holder);
      copy.value = this.value;
      return copy;
   }

   @Override
   public boolean isEmpty() {
      Object value = this.value;
      return value instanceof String && ((String)value).isEmpty() || value instanceof Collection && ((Collection)value).isEmpty();
   }

   @Override
   public void clear() {
      this.value = null;
   }

   @Override
   public boolean equals(final Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof ScalarConfigValue)) {
         return false;
      }

      ScalarConfigValue<?, ?> that = (ScalarConfigValue<?, ?>)other;
      return Objects.equals(this.value, that.value);
   }

   @Override
   public int hashCode() {
      return 7 + Objects.hashCode(this.value);
   }

   @Override
   public String toString() {
      return "ScalarConfigValue{value=" + this.value + '}';
   }
}

package org.spongepowered.configurate;

import io.leangen.geantyref.TypeToken;
import org.checkerframework.checker.nullness.qual.Nullable;

final class AutoValue_RepresentationHint<V> extends RepresentationHint<V> {
   private final String identifier;
   private final TypeToken<V> valueType;
   private final V defaultValue;
   private final boolean inheritable;

   private AutoValue_RepresentationHint(String identifier, TypeToken<V> valueType, V defaultValue, boolean inheritable) {
      this.identifier = identifier;
      this.valueType = valueType;
      this.defaultValue = defaultValue;
      this.inheritable = inheritable;
   }

   @Override
   public String identifier() {
      return this.identifier;
   }

   @Override
   public TypeToken<V> valueType() {
      return this.valueType;
   }

   @Override
   public V defaultValue() {
      return this.defaultValue;
   }

   @Override
   public boolean inheritable() {
      return this.inheritable;
   }

   @Override
   public String toString() {
      return "RepresentationHint{identifier="
         + this.identifier
         + ", valueType="
         + this.valueType
         + ", defaultValue="
         + this.defaultValue
         + ", inheritable="
         + this.inheritable
         + "}";
   }

   @Override
   public boolean equals(@Nullable Object o) {
      if (o == this) {
         return true;
      }

      if (!(o instanceof RepresentationHint)) {
         return false;
      }

      RepresentationHint<?> that = (RepresentationHint<?>)o;
      return this.identifier.equals(that.identifier())
         && this.valueType.equals(that.valueType())
         && (this.defaultValue == null ? that.defaultValue() == null : this.defaultValue.equals(that.defaultValue()))
         && this.inheritable == that.inheritable();
   }

   @Override
   public int hashCode() {
      int h$ = 1;
      h$ *= 1000003;
      h$ ^= this.identifier.hashCode();
      h$ *= 1000003;
      h$ ^= this.valueType.hashCode();
      h$ *= 1000003;
      h$ ^= this.defaultValue == null ? 0 : this.defaultValue.hashCode();
      h$ *= 1000003;
      return h$ ^ (this.inheritable ? 1231 : 1237);
   }

   static final class Builder<V> extends RepresentationHint.Builder<V> {
      private String identifier;
      private TypeToken<V> valueType;
      private V defaultValue;
      private Boolean inheritable;

      @Override
      public RepresentationHint.Builder<V> identifier(String identifier) {
         if (identifier == null) {
            throw new NullPointerException("Null identifier");
         }

         this.identifier = identifier;
         return this;
      }

      @Override
      public RepresentationHint.Builder<V> valueType(TypeToken<V> valueType) {
         if (valueType == null) {
            throw new NullPointerException("Null valueType");
         }

         this.valueType = valueType;
         return this;
      }

      @Override
      public RepresentationHint.Builder<V> defaultValue(V defaultValue) {
         this.defaultValue = defaultValue;
         return this;
      }

      @Override
      public RepresentationHint.Builder<V> inheritable(boolean inheritable) {
         this.inheritable = inheritable;
         return this;
      }

      @Override
      public RepresentationHint<V> build() {
         String missing = "";
         if (this.identifier == null) {
            missing = missing + " identifier";
         }

         if (this.valueType == null) {
            missing = missing + " valueType";
         }

         if (this.inheritable == null) {
            missing = missing + " inheritable";
         }

         if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing required properties:" + missing);
         } else {
            return new AutoValue_RepresentationHint<>(this.identifier, this.valueType, this.defaultValue, this.inheritable);
         }
      }
   }
}

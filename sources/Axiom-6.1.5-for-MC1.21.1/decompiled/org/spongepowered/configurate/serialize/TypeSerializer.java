package org.spongepowered.configurate.serialize;

import java.lang.reflect.Type;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.util.CheckedFunction;

public interface TypeSerializer<T> {
   static <T> ScalarSerializer<T> of(
      Type type, BiFunction<T, Predicate<Class<?>>, Object> serializer, CheckedFunction<Object, T, SerializationException> deserializer
   ) {
      return new FunctionScalarSerializer<>(type, deserializer, serializer);
   }

   static <T> ScalarSerializer<T> of(
      Class<T> type, BiFunction<T, Predicate<Class<?>>, Object> serializer, CheckedFunction<Object, T, SerializationException> deserializer
   ) {
      if (type.getTypeParameters().length > 0) {
         throw new IllegalArgumentException("Parameterized types must be specified using TypeTokens, not raw classes");
      } else {
         return new FunctionScalarSerializer<>(type, deserializer, serializer);
      }
   }

   T deserialize(Type type, ConfigurationNode node) throws SerializationException;

   void serialize(Type type, @Nullable T obj, ConfigurationNode node) throws SerializationException;

   default @Nullable T emptyValue(final Type specificType, ConfigurationOptions options) {
      return null;
   }
}

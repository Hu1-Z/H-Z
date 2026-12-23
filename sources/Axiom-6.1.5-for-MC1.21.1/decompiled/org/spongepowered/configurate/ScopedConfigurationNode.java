package org.spongepowered.configurate;

import io.leangen.geantyref.GenericTypeReflector;
import io.leangen.geantyref.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collector;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.util.CheckedConsumer;

public interface ScopedConfigurationNode<N extends ScopedConfigurationNode<N>> extends ConfigurationNode {
   N self();

   N appendListNode();

   N copy();

   N node(Object... path);

   N node(Iterable<?> path);

   @Nullable N parent();

   N from(ConfigurationNode other);

   N mergeFrom(ConfigurationNode other);

   N set(@Nullable Object value) throws SerializationException;

   default N set(Type type, Object value) throws SerializationException {
      if (value == null) {
         return this.set(null);
      }

      Class<?> erasedType = GenericTypeReflector.erase(type);
      if (!erasedType.isInstance(value)) {
         throw new SerializationException(
            this,
            type,
            "Got a value of unexpected type " + value.getClass().getName() + ", when the value should be an instance of " + erasedType.getSimpleName()
         );
      }

      TypeSerializer<?> serial = this.options().serializers().get(type);
      if (serial != null) {
         ((TypeSerializer<Object>)serial).serialize(type, value, this.self());
      } else {
         if (!this.options().acceptsType(value.getClass())) {
            throw new SerializationException(this, type, "No serializer available for type " + type);
         }

         this.raw(value);
      }

      return this.self();
   }

   default <V> N set(Class<V> type, @Nullable V value) throws SerializationException {
      return this.set((Type)type, value);
   }

   default <V> N set(TypeToken<V> type, @Nullable V value) throws SerializationException {
      return this.set((Type)type.getType(), value);
   }

   default <V> N setList(Class<V> elementType, @Nullable List<V> items) throws SerializationException {
      ConfigurationNode.super.setList(elementType, items);
      return this.self();
   }

   default <V> N setList(TypeToken<V> elementType, @Nullable List<V> items) throws SerializationException {
      ConfigurationNode.super.setList(elementType, items);
      return this.self();
   }

   N raw(@Nullable Object value);

   @Override
   List<N> childrenList();

   @Override
   Map<Object, N> childrenMap();

   @Override
   default <V> Collector<Entry<?, V>, N, N> toMapCollector(final TypeToken<V> valueType) {
      return (Collector<Entry<?, V>, N, N>)ConfigurationNode.super.toMapCollector(valueType);
   }

   @Override
   default <V> Collector<Entry<?, V>, N, N> toMapCollector(final Class<V> valueType) {
      return (Collector<Entry<?, V>, N, N>)ConfigurationNode.super.toMapCollector(valueType);
   }

   @Override
   default <V> Collector<V, N, N> toListCollector(final TypeToken<V> valueType) {
      return (Collector<V, N, N>)ConfigurationNode.super.toListCollector(valueType);
   }

   @Override
   default <V> Collector<V, N, N> toListCollector(final Class<V> valueType) {
      return (Collector<V, N, N>)ConfigurationNode.super.toListCollector(valueType);
   }

   default <E extends Exception> N act(CheckedConsumer<? super N, E> action) throws E {
      action.accept(this.self());
      return this.self();
   }

   <V> N hint(RepresentationHint<V> hint, @Nullable V value);
}

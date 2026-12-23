package org.spongepowered.configurate;

import io.leangen.geantyref.TypeFactory;
import io.leangen.geantyref.TypeToken;
import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Collector;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.serialize.Scalars;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.util.Types;

public interface ConfigurationNode {
   int NUMBER_DEF = 0;

   @Nullable Object key();

   NodePath path();

   @Nullable ConfigurationNode parent();

   ConfigurationNode node(Object... path);

   ConfigurationNode node(Iterable<?> path);

   boolean hasChild(Object... path);

   boolean hasChild(Iterable<?> path);

   boolean virtual();

   ConfigurationOptions options();

   boolean isNull();

   boolean isList();

   boolean isMap();

   boolean empty();

   List<? extends ConfigurationNode> childrenList();

   Map<Object, ? extends ConfigurationNode> childrenMap();

   default <V> Collector<Entry<?, V>, ? extends ConfigurationNode, ? extends ConfigurationNode> toMapCollector(final TypeToken<V> valueType) {
      return Collector.of(() -> this, (node, entry) -> {
         try {
            node.node(entry.getKey()).set(valueType, entry.getValue());
         } catch (SerializationException e) {
            throw new IllegalArgumentException(e);
         }
      }, ConfigurationNode::mergeFrom);
   }

   default <V> Collector<Entry<?, V>, ? extends ConfigurationNode, ? extends ConfigurationNode> toMapCollector(final Class<V> valueType) {
      return Collector.of(() -> this, (node, entry) -> {
         try {
            node.node(entry.getKey()).set(valueType, entry.getValue());
         } catch (SerializationException e) {
            throw new IllegalArgumentException(e);
         }
      }, ConfigurationNode::mergeFrom);
   }

   default <V> Collector<V, ? extends ConfigurationNode, ? extends ConfigurationNode> toListCollector(final TypeToken<V> valueType) {
      return Collector.of(() -> this, (node, value) -> {
         try {
            node.appendListNode().set(valueType, value);
         } catch (SerializationException e) {
            throw new IllegalArgumentException(e);
         }
      }, ConfigurationNode::mergeFrom);
   }

   default <V> Collector<V, ? extends ConfigurationNode, ? extends ConfigurationNode> toListCollector(final Class<V> valueType) {
      return Collector.of(() -> this, (node, value) -> {
         try {
            node.appendListNode().set(valueType, value);
         } catch (SerializationException e) {
            throw new IllegalArgumentException(e);
         }
      }, ConfigurationNode::mergeFrom);
   }

   default <V> V require(final TypeToken<V> type) throws SerializationException {
      V ret = this.get(type);
      if (ret == null) {
         throw new NoSuchElementException("Node value was null when a non-null node was require()d");
      } else {
         return ret;
      }
   }

   default <V> V require(final Class<V> type) throws SerializationException {
      V ret = this.get(type);
      if (ret == null) {
         throw new NoSuchElementException("Node value was null when a non-null node was require()d");
      } else {
         return ret;
      }
   }

   default Object require(final Type type) throws SerializationException {
      Object ret = this.get(type);
      if (ret == null) {
         throw new NoSuchElementException("Node value was null when a non-null node was require()d");
      } else {
         return ret;
      }
   }

   default <V> @Nullable V get(TypeToken<V> type) throws SerializationException {
      return (V)this.get(type.getType());
   }

   default <V> V get(TypeToken<V> type, V def) throws SerializationException {
      return (V)this.get(type.getType(), def);
   }

   default <V> V get(TypeToken<V> type, Supplier<V> defSupplier) throws SerializationException {
      return (V)this.get(type.getType(), defSupplier);
   }

   default <V> @Nullable V get(Class<V> type) throws SerializationException {
      return (V)this.get((Type)type);
   }

   default <V> V get(Class<V> type, V def) throws SerializationException {
      return (V)this.get((Type)type, (Object)def);
   }

   default <V> V get(Class<V> type, Supplier<V> defSupplier) throws SerializationException {
      return (V)this.get((Type)type, defSupplier);
   }

   @Nullable Object get(Type type) throws SerializationException;

   default Object get(Type type, Object def) throws SerializationException {
      Object value = this.get(type);
      return value == null ? AbstractConfigurationNode.storeDefault(this, type, def) : value;
   }

   default Object get(Type type, Supplier<?> defSupplier) throws SerializationException {
      Object value = this.get(type);
      return value == null ? AbstractConfigurationNode.storeDefault(this, type, defSupplier.get()) : value;
   }

   default <V> @Nullable List<V> getList(TypeToken<V> type) throws SerializationException {
      return this.get(Types.makeListType(type));
   }

   default <V> List<V> getList(TypeToken<V> elementType, List<V> def) throws SerializationException {
      TypeToken<List<V>> type = Types.makeListType(elementType);
      List<V> ret = this.get(type, def);
      return ret != null && !ret.isEmpty() ? ret : AbstractConfigurationNode.storeDefault(this, type.getType(), def);
   }

   default <V> List<V> getList(TypeToken<V> elementType, Supplier<List<V>> defSupplier) throws SerializationException {
      TypeToken<List<V>> type = Types.makeListType(elementType);
      List<V> ret = this.get(type, defSupplier);
      return ret.isEmpty() ? AbstractConfigurationNode.storeDefault(this, type.getType(), defSupplier.get()) : ret;
   }

   default <V> @Nullable List<V> getList(Class<V> type) throws SerializationException {
      return (List<V>)this.get(TypeFactory.parameterizedClass(List.class, type));
   }

   default <V> List<V> getList(Class<V> elementType, List<V> def) throws SerializationException {
      Type type = TypeFactory.parameterizedClass(List.class, elementType);
      List<V> ret = (List<V>)this.get(type, def);
      return ret != null && !ret.isEmpty() ? ret : AbstractConfigurationNode.storeDefault(this, type, def);
   }

   default <V> List<V> getList(Class<V> elementType, Supplier<List<V>> defSupplier) throws SerializationException {
      Type type = TypeFactory.parameterizedClass(List.class, elementType);
      List<V> ret = (List<V>)this.get(type, defSupplier);
      return ret.isEmpty() ? AbstractConfigurationNode.storeDefault(this, type, defSupplier.get()) : ret;
   }

   default @Nullable String getString() {
      return Scalars.STRING.tryDeserialize(this.rawScalar());
   }

   default String getString(final String def) {
      Objects.requireNonNull(def, "def");
      String value = this.getString();
      if (value != null) {
         return value;
      }

      if (this.options().shouldCopyDefaults()) {
         Scalars.STRING.serialize(float.class, def, this);
      }

      return def;
   }

   default float getFloat() {
      return this.getFloat(0.0F);
   }

   default float getFloat(float def) {
      Float val = Scalars.FLOAT.tryDeserialize(this.rawScalar());
      if (val != null) {
         return val;
      }

      if (this.options().shouldCopyDefaults() && def != 0.0F) {
         Scalars.FLOAT.serialize(float.class, def, this);
      }

      return def;
   }

   default double getDouble() {
      return this.getDouble(0.0);
   }

   default double getDouble(double def) {
      Double val = Scalars.DOUBLE.tryDeserialize(this.rawScalar());
      if (val != null) {
         return val;
      }

      if (this.options().shouldCopyDefaults() && def != 0.0) {
         Scalars.DOUBLE.serialize(double.class, def, this);
      }

      return def;
   }

   default int getInt() {
      return this.getInt(0);
   }

   default int getInt(int def) {
      Integer val = Scalars.INTEGER.tryDeserialize(this.rawScalar());
      if (val != null) {
         return val;
      }

      if (this.options().shouldCopyDefaults() && def != 0) {
         Scalars.INTEGER.serialize(int.class, def, this);
      }

      return def;
   }

   default long getLong() {
      return this.getLong(0L);
   }

   default long getLong(long def) {
      Long val = Scalars.LONG.tryDeserialize(this.rawScalar());
      if (val != null) {
         return val;
      }

      if (this.options().shouldCopyDefaults() && def != 0L) {
         Scalars.LONG.serialize(long.class, def, this);
      }

      return def;
   }

   default boolean getBoolean() {
      return this.getBoolean(false);
   }

   default boolean getBoolean(boolean def) {
      Boolean val = Scalars.BOOLEAN.tryDeserialize(this.rawScalar());
      if (val != null) {
         return val;
      }

      if (this.options().shouldCopyDefaults()) {
         Scalars.BOOLEAN.serialize(boolean.class, def, this);
      }

      return def;
   }

   ConfigurationNode set(@Nullable Object value) throws SerializationException;

   <V> ConfigurationNode set(TypeToken<V> type, @Nullable V value) throws SerializationException;

   <V> ConfigurationNode set(Class<V> type, @Nullable V value) throws SerializationException;

   ConfigurationNode set(Type type, @Nullable Object value) throws SerializationException;

   default <V> ConfigurationNode setList(Class<V> elementType, @Nullable List<V> items) throws SerializationException {
      return this.set(TypeFactory.parameterizedClass(List.class, elementType), items);
   }

   default <V> ConfigurationNode setList(TypeToken<V> elementType, @Nullable List<V> items) throws SerializationException {
      return this.set(TypeFactory.parameterizedClass(List.class, elementType.getType()), items);
   }

   @Nullable Object raw();

   ConfigurationNode raw(@Nullable Object value);

   @Nullable Object rawScalar();

   ConfigurationNode from(ConfigurationNode other);

   ConfigurationNode mergeFrom(ConfigurationNode other);

   boolean removeChild(Object key);

   ConfigurationNode appendListNode();

   ConfigurationNode copy();

   default <S, T, E extends Exception> T visit(ConfigurationVisitor<S, T, E> visitor) throws E {
      return this.visit(visitor, visitor.newState());
   }

   <S, T, E extends Exception> T visit(ConfigurationVisitor<S, T, E> visitor, S state) throws E;

   default <S, T> T visit(ConfigurationVisitor.Safe<S, T> visitor) {
      return this.visit(visitor, visitor.newState());
   }

   <S, T> T visit(ConfigurationVisitor.Safe<S, T> visitor, S state);

   <V> ConfigurationNode hint(RepresentationHint<V> hint, @Nullable V value);

   <V> @Nullable V hint(RepresentationHint<V> hint);

   <V> @Nullable V ownHint(RepresentationHint<V> hint);

   Map<RepresentationHint<?>, ?> ownHints();
}

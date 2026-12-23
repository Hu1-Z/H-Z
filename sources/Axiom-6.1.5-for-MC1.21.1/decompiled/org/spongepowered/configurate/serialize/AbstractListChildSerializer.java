package org.spongepowered.configurate.serialize;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.List;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.util.CheckedConsumer;

public abstract class AbstractListChildSerializer<T> implements TypeSerializer<T> {
   protected AbstractListChildSerializer() {
   }

   @Override
   public final T deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
      Type entryType = this.elementType(type);
      TypeSerializer<?> entrySerial = node.options().serializers().get(entryType);
      if (entrySerial == null) {
         throw new SerializationException(node, entryType, "No applicable type serializer for type");
      }

      if (!node.isList()) {
         Object unwrappedVal = node.raw();
         if (unwrappedVal != null) {
            T ret = this.createNew(1, entryType);
            this.deserializeSingle(0, ret, entrySerial.deserialize(entryType, node));
            return ret;
         } else {
            return this.createNew(0, entryType);
         }
      } else {
         List<? extends ConfigurationNode> values = node.childrenList();
         T ret = this.createNew(values.size(), entryType);

         for (int i = 0; i < values.size(); i++) {
            try {
               this.deserializeSingle(i, ret, entrySerial.deserialize(entryType, values.get(i)));
            } catch (SerializationException ex) {
               ex.initPath(values.get(i)::path);
               throw ex;
            }
         }

         return ret;
      }
   }

   @Override
   public final void serialize(final Type type, final T obj, final ConfigurationNode node) throws SerializationException {
      Type entryType = this.elementType(type);
      TypeSerializer entrySerial = node.options().serializers().get(entryType);
      if (entrySerial == null) {
         throw new SerializationException(node, entryType, "No applicable type serializer for type");
      }

      node.raw(Collections.emptyList());
      if (obj != null) {
         this.forEachElement(obj, el -> {
            ConfigurationNode child = node.appendListNode();

            try {
               entrySerial.serialize(entryType, el, child);
            } catch (SerializationException ex) {
               ex.initPath(child::path);
               throw ex;
            }
         });
      }
   }

   @Override
   public @Nullable T emptyValue(final Type specificType, final ConfigurationOptions options) {
      try {
         return this.createNew(0, this.elementType(specificType));
      } catch (SerializationException ex) {
         return null;
      }
   }

   protected abstract Type elementType(Type containerType) throws SerializationException;

   protected abstract T createNew(int length, Type elementType) throws SerializationException;

   protected abstract void forEachElement(T collection, CheckedConsumer<Object, SerializationException> action) throws SerializationException;

   protected abstract void deserializeSingle(int index, T collection, @Nullable Object deserialized) throws SerializationException;
}

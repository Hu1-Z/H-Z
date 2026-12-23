package org.spongepowered.configurate.objectmapping;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.Processor;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.util.CheckedFunction;

class ObjectMapperImpl<I, V> implements ObjectMapper<V> {
   private final Type type;
   private final List<FieldData<I, V>> fields;
   final FieldDiscoverer.InstanceFactory<I> instanceFactory;

   ObjectMapperImpl(final Type type, final List<FieldData<I, V>> fields, final FieldDiscoverer.InstanceFactory<I> instanceFactory) {
      this.type = type;
      this.fields = Collections.unmodifiableList(fields);
      this.instanceFactory = instanceFactory;
   }

   @Override
   public V load(final ConfigurationNode source) throws SerializationException {
      return this.load0(source, intermediate -> (V)this.instanceFactory.complete(intermediate));
   }

   final V load0(final ConfigurationNode source, final CheckedFunction<I, V, SerializationException> completer) throws SerializationException {
      I intermediate = this.instanceFactory.begin();
      List<FieldData<I, V>> unseenFields = null;
      SerializationException failure = null;

      for (FieldData<I, V> field : this.fields) {
         ConfigurationNode node = field.resolveNode(source);
         if (node != null) {
            try {
               TypeSerializer<?> serial = field.serializerFrom(node);
               Object newVal = node.isNull() ? null : serial.deserialize(field.resolvedType().getType(), node);
               field.validate(newVal);
               Supplier<Object> implicitInitializer;
               if (newVal == null && node.options().implicitInitialization()) {
                  implicitInitializer = () -> serial.emptyValue(field.resolvedType().getType(), node.options());
               } else {
                  implicitInitializer = () -> null;
               }

               field.deserializer().accept(intermediate, newVal, implicitInitializer);
               if (newVal == null && source.options().shouldCopyDefaults()) {
                  if (unseenFields == null) {
                     unseenFields = new ArrayList<>();
                  }

                  unseenFields.add(field);
               }
            } catch (SerializationException ex) {
               ex.initPath(node::path);
               ex.initType(field.resolvedType().getType());
               if (failure == null) {
                  failure = ex;
               } else {
                  failure.addSuppressed(ex);
               }
            }
         }
      }

      if (failure != null) {
         throw failure;
      }

      V complete = completer.apply(intermediate);
      if (unseenFields != null) {
         for (FieldData<I, V> field : unseenFields) {
            this.saveSingle(field, complete, source);
         }
      }

      return complete;
   }

   @Override
   public void save(final V value, final ConfigurationNode target) throws SerializationException {
      for (FieldData<I, V> field : this.fields) {
         this.saveSingle(field, value, target);
      }

      if (target.virtual()) {
         target.set(Collections.emptyMap());
      }
   }

   private void saveSingle(final FieldData<I, V> field, final V value, final ConfigurationNode target) throws SerializationException {
      ConfigurationNode node = field.resolveNode(target);
      if (node != null) {
         try {
            Object fieldVal;
            try {
               fieldVal = field.serializer().apply(value);
            } catch (SerializationException ex) {
               throw ex;
            } catch (Exception ex) {
               throw new SerializationException(node, field.resolvedType().getType(), ex);
            }

            if (fieldVal == null) {
               node.set(null);
            } else {
               TypeSerializer<Object> serial = (TypeSerializer<Object>)field.serializerFrom(node);
               serial.serialize(field.resolvedType().getType(), fieldVal, node);

               for (Processor<?> processor : field.processors()) {
                  ((Processor<Object>)processor).process(fieldVal, node);
               }
            }
         } catch (SerializationException ex) {
            ex.initPath(node::path);
            ex.initType(field.resolvedType().getType());
            throw ex;
         }
      }
   }

   @Override
   public List<FieldData<I, V>> fields() {
      return this.fields;
   }

   @Override
   public Type mappedType() {
      return this.type;
   }

   @Override
   public boolean canCreateInstances() {
      return this.instanceFactory.canCreateInstances();
   }

   static final class Mutable<I, V> extends ObjectMapperImpl<I, V> implements ObjectMapper.Mutable<V> {
      Mutable(final Type type, final List<FieldData<I, V>> fields, final FieldDiscoverer.MutableInstanceFactory<I> instanceFactory) {
         super(type, fields, instanceFactory);
      }

      @Override
      public void load(final V value, final ConfigurationNode node) throws SerializationException {
         this.load0(node, intermediate -> {
            ((FieldDiscoverer.MutableInstanceFactory)this.instanceFactory).complete(value, intermediate);
            return value;
         });
      }
   }
}

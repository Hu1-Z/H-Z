package org.spongepowered.configurate.objectmapping;

import com.google.auto.value.AutoValue;
import io.leangen.geantyref.GenericTypeReflector;
import java.lang.reflect.AnnotatedType;
import java.util.List;
import java.util.function.Supplier;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.Constraint;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import org.spongepowered.configurate.objectmapping.meta.Processor;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.util.CheckedFunction;
import org.spongepowered.configurate.util.UnmodifiableCollections;

@AutoValue
public abstract class FieldData<I, O> {
   static <I, O> FieldData<I, O> of(
      final String name,
      final AnnotatedType resolvedFieldType,
      final List<Constraint<?>> constraints,
      final List<Processor<?>> processors,
      final FieldData.Deserializer<I> deserializer,
      final CheckedFunction<O, @Nullable Object, Exception> serializer,
      final NodeResolver resolver
   ) {
      return new AutoValue_FieldData<>(
         name, resolvedFieldType, UnmodifiableCollections.copyOf(constraints), UnmodifiableCollections.copyOf(processors), deserializer, serializer, resolver
      );
   }

   FieldData() {
   }

   public abstract String name();

   public abstract AnnotatedType resolvedType();

   abstract List<Constraint<?>> constraints();

   abstract List<Processor<?>> processors();

   abstract FieldData.Deserializer<I> deserializer();

   abstract CheckedFunction<O, @Nullable Object, Exception> serializer();

   abstract NodeResolver nodeResolver();

   public boolean isValid(final Object instance) {
      try {
         this.validate(instance);
         return true;
      } catch (SerializationException ex) {
         return false;
      }
   }

   public void validate(final @Nullable Object instance) throws SerializationException {
      if (instance != null && !GenericTypeReflector.erase(GenericTypeReflector.box(this.resolvedType().getType())).isInstance(instance)) {
         throw new SerializationException("Object " + instance + " is not of expected type " + this.resolvedType().getType());
      }

      for (Constraint<?> constraint : this.constraints()) {
         ((Constraint<Object>)constraint).validate(instance);
      }
   }

   TypeSerializer<?> serializerFrom(final ConfigurationNode node) throws SerializationException {
      TypeSerializer<?> serial = node.options().serializers().get(this.resolvedType().getType());
      if (serial == null) {
         throw new SerializationException("No TypeSerializer found for field " + this.name() + " of type " + this.resolvedType().getType());
      } else {
         return serial;
      }
   }

   public @Nullable ConfigurationNode resolveNode(final ConfigurationNode source) {
      return this.nodeResolver().resolve(source);
   }

   @FunctionalInterface
   public interface Deserializer<I> {
      void accept(I intermediate, @Nullable Object newValue, Supplier<@Nullable Object> implicitInitializer);
   }
}

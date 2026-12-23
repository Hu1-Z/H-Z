package org.spongepowered.configurate.serialize;

import io.leangen.geantyref.GenericTypeReflector;
import io.leangen.geantyref.TypeToken;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.util.Types;
import org.spongepowered.configurate.util.UnmodifiableCollections;

public final class TypeSerializerCollection {
   private static final TypeSerializerCollection DEFAULTS = builder()
      .registerExact(Scalars.STRING)
      .registerExact(Scalars.BOOLEAN)
      .register(MapSerializer.TYPE, new MapSerializer())
      .register(ListSerializer.TYPE, new ListSerializer())
      .registerExact(Scalars.BYTE)
      .registerExact(Scalars.SHORT)
      .registerExact(Scalars.INTEGER)
      .registerExact(Scalars.LONG)
      .registerExact(Scalars.FLOAT)
      .registerExact(Scalars.DOUBLE)
      .registerAnnotatedObjects(ObjectMapper.factory())
      .register(Scalars.ENUM)
      .registerExact(Scalars.CHAR)
      .registerExact(Scalars.URI)
      .registerExact(Scalars.URL)
      .registerExact(Scalars.UUID)
      .registerExact(Scalars.PATTERN)
      .register(ArraySerializer.Objects::accepts, new ArraySerializer.Objects())
      .registerExact(ArraySerializer.Booleans.TYPE, new ArraySerializer.Booleans())
      .registerExact(ArraySerializer.Bytes.TYPE, new ArraySerializer.Bytes())
      .registerExact(ArraySerializer.Chars.TYPE, new ArraySerializer.Chars())
      .registerExact(ArraySerializer.Shorts.TYPE, new ArraySerializer.Shorts())
      .registerExact(ArraySerializer.Ints.TYPE, new ArraySerializer.Ints())
      .registerExact(ArraySerializer.Longs.TYPE, new ArraySerializer.Longs())
      .registerExact(ArraySerializer.Floats.TYPE, new ArraySerializer.Floats())
      .registerExact(ArraySerializer.Doubles.TYPE, new ArraySerializer.Doubles())
      .register(SetSerializer::accepts, new SetSerializer())
      .register(ConfigurationNodeSerializer.TYPE, new ConfigurationNodeSerializer())
      .register(PathSerializer.TYPE, PathSerializer.INSTANCE)
      .registerExact(FileSerializer.TYPE, FileSerializer.INSTANCE)
      .build();
   private final @Nullable TypeSerializerCollection parent;
   final List<TypeSerializerCollection.RegisteredSerializer> serializers;
   private final Map<Type, TypeSerializer<?>> typeMatches = new ConcurrentHashMap<>();

   private TypeSerializerCollection(final @Nullable TypeSerializerCollection parent, final List<TypeSerializerCollection.RegisteredSerializer> serializers) {
      this.parent = parent;
      this.serializers = UnmodifiableCollections.copyOf(serializers);
   }

   public <T> @Nullable TypeSerializer<T> get(final TypeToken<T> token) {
      Objects.requireNonNull(token, "type");
      return (TypeSerializer<T>)this.get0(token.getType());
   }

   public <T> @Nullable TypeSerializer<T> get(final Class<T> token) {
      Objects.requireNonNull(token, "type");
      Types.requireCompleteParameters(token);
      return (TypeSerializer<T>)this.get((Type)token);
   }

   public @Nullable TypeSerializer<?> get(final Type type) {
      return this.get0(GenericTypeReflector.box(type));
   }

   private TypeSerializer<?> get0(final Type canonical) {
      TypeSerializer<?> serial = this.typeMatches.computeIfAbsent(canonical, param -> {
         for (TypeSerializerCollection.RegisteredSerializer ent : this.serializers) {
            if (ent.predicate.test(param)) {
               return ent.serializer;
            }
         }

         return TypeSerializerCollection.NoOp.INSTANCE;
      });
      if (serial == TypeSerializerCollection.NoOp.INSTANCE) {
         serial = null;
      }

      if (serial == null && this.parent != null) {
         serial = this.parent.get0(canonical);
      }

      return serial;
   }

   public TypeSerializerCollection.Builder childBuilder() {
      return new TypeSerializerCollection.Builder(this);
   }

   @Override
   public String toString() {
      return "TypeSerializerCollection{parent=" + this.parent + ", serializers=" + this.serializers + '}';
   }

   @Override
   public boolean equals(final Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof TypeSerializerCollection)) {
         return false;
      }

      TypeSerializerCollection that = (TypeSerializerCollection)other;
      return Objects.equals(this.parent, that.parent) && this.serializers.equals(that.serializers);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.parent, this.serializers);
   }

   public static TypeSerializerCollection.Builder builder() {
      return new TypeSerializerCollection.Builder(null);
   }

   public static TypeSerializerCollection defaults() {
      return DEFAULTS;
   }

   public static class Builder {
      private final @Nullable TypeSerializerCollection parent;
      private final List<TypeSerializerCollection.RegisteredSerializer> serializers = new ArrayList<>();

      Builder(final @Nullable TypeSerializerCollection parent) {
         this.parent = parent;
      }

      public <T> TypeSerializerCollection.Builder register(final TypeToken<T> type, final TypeSerializer<? super T> serializer) {
         return this.register0(type.getType(), serializer);
      }

      public <T> TypeSerializerCollection.Builder register(final Class<T> type, final TypeSerializer<? super T> serializer) {
         return this.register0(type, serializer);
      }

      public <T> TypeSerializerCollection.Builder register(final Predicate<Type> test, final TypeSerializer<? super T> serializer) {
         Objects.requireNonNull(test, "test");
         Objects.requireNonNull(serializer, "serializer");
         this.serializers.add(new TypeSerializerCollection.RegisteredSerializer(test, serializer));
         return this;
      }

      public <T> TypeSerializerCollection.Builder register(final ScalarSerializer<T> serializer) {
         Objects.requireNonNull(serializer, "serializer");
         return this.register(serializer.type(), serializer);
      }

      private TypeSerializerCollection.Builder register0(final Type type, final TypeSerializer<?> serializer) {
         Objects.requireNonNull(type, "type");
         Objects.requireNonNull(serializer, "serializer");
         this.serializers.add(new TypeSerializerCollection.RegisteredSerializer(test -> {
            if (GenericTypeReflector.isSuperType(type, test)) {
               return true;
            }

            if (test instanceof WildcardType) {
               Type[] upperBounds = ((WildcardType)test).getUpperBounds();
               if (upperBounds.length == 1) {
                  return GenericTypeReflector.isSuperType(type, upperBounds[0]);
               }
            }

            return false;
         }, serializer));
         return this;
      }

      public <T> TypeSerializerCollection.Builder registerExact(final TypeToken<T> type, final TypeSerializer<? super T> serializer) {
         return this.registerExact0(type.getType(), serializer);
      }

      public <T> TypeSerializerCollection.Builder registerExact(final Class<T> type, final TypeSerializer<? super T> serializer) {
         return this.registerExact0(type, serializer);
      }

      public <T> TypeSerializerCollection.Builder registerExact(final ScalarSerializer<T> serializer) {
         Objects.requireNonNull(serializer, "serializer");
         return this.registerExact(serializer.type(), serializer);
      }

      private TypeSerializerCollection.Builder registerExact0(final Type type, final TypeSerializer<?> serializer) {
         Objects.requireNonNull(type, "type");
         Objects.requireNonNull(serializer, "serializer");
         this.serializers.add(new TypeSerializerCollection.RegisteredSerializer(test -> test.equals(type), serializer));
         return this;
      }

      public TypeSerializerCollection.Builder registerAll(final TypeSerializerCollection other) {
         this.serializers.addAll(Objects.requireNonNull(other, "other").serializers);
         return this;
      }

      public TypeSerializerCollection.Builder registerAnnotatedObjects(final ObjectMapper.Factory factory) {
         return this.register(TypeSerializerCollection.Builder::isAnnotatedTarget, factory.asTypeSerializer());
      }

      static boolean isAnnotatedTarget(final Type type) {
         return GenericTypeReflector.annotate(type).isAnnotationPresent(ConfigSerializable.class);
      }

      public TypeSerializerCollection build() {
         return new TypeSerializerCollection(this.parent, this.serializers);
      }
   }

   static final class NoOp implements TypeSerializer<Void> {
      static final TypeSerializerCollection.NoOp INSTANCE = new TypeSerializerCollection.NoOp();

      private NoOp() {
      }

      public Void deserialize(final Type type, final ConfigurationNode node) throws SerializationException {
         throw new UnsupportedOperationException("this is a placeholder for null, should not be called directly");
      }

      public void serialize(final Type type, final @Nullable Void obj, final ConfigurationNode node) throws SerializationException {
         throw new UnsupportedOperationException("this is a placeholder for null, should not be called directly");
      }
   }

   static final class RegisteredSerializer {
      final Predicate<Type> predicate;
      final TypeSerializer<?> serializer;

      private RegisteredSerializer(final Predicate<Type> predicate, final TypeSerializer<?> serializer) {
         this.predicate = predicate;
         this.serializer = serializer;
      }
   }
}

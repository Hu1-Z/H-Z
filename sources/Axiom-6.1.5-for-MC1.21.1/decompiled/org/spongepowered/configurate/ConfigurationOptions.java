package org.spongepowered.configurate;

import com.google.auto.value.AutoValue;
import com.google.errorprone.annotations.CheckReturnValue;
import java.lang.reflect.Type;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.serialize.TypeSerializerCollection;
import org.spongepowered.configurate.util.MapFactories;
import org.spongepowered.configurate.util.MapFactory;
import org.spongepowered.configurate.util.Types;
import org.spongepowered.configurate.util.UnmodifiableCollections;

@CheckReturnValue
@AutoValue
public abstract class ConfigurationOptions {
   ConfigurationOptions() {
   }

   public static ConfigurationOptions defaults() {
      return ConfigurationOptions.Lazy.DEFAULTS;
   }

   public abstract MapFactory mapFactory();

   public ConfigurationOptions mapFactory(final MapFactory mapFactory) {
      Objects.requireNonNull(mapFactory, "mapFactory");
      return this.mapFactory() == mapFactory
         ? this
         : new AutoValue_ConfigurationOptions(
            mapFactory, this.header(), this.serializers(), this.nativeTypes(), this.shouldCopyDefaults(), this.implicitInitialization()
         );
   }

   public abstract @Nullable String header();

   public ConfigurationOptions header(final @Nullable String header) {
      return Objects.equals(this.header(), header)
         ? this
         : new AutoValue_ConfigurationOptions(
            this.mapFactory(), header, this.serializers(), this.nativeTypes(), this.shouldCopyDefaults(), this.implicitInitialization()
         );
   }

   public abstract TypeSerializerCollection serializers();

   public ConfigurationOptions serializers(final TypeSerializerCollection serializers) {
      Objects.requireNonNull(serializers, "serializers");
      return this.serializers().equals(serializers)
         ? this
         : new AutoValue_ConfigurationOptions(
            this.mapFactory(), this.header(), serializers, this.nativeTypes(), this.shouldCopyDefaults(), this.implicitInitialization()
         );
   }

   public final ConfigurationOptions serializers(final Consumer<TypeSerializerCollection.Builder> serializerBuilder) {
      Objects.requireNonNull(serializerBuilder, "serializerBuilder");
      TypeSerializerCollection.Builder builder = this.serializers().childBuilder();
      serializerBuilder.accept(builder);
      return this.serializers(builder.build());
   }

   abstract @Nullable Set<Class<?>> nativeTypes();

   public ConfigurationOptions nativeTypes(final @Nullable Set<Class<?>> nativeTypes) {
      return Objects.equals(this.nativeTypes(), nativeTypes)
         ? this
         : new AutoValue_ConfigurationOptions(
            this.mapFactory(),
            this.header(),
            this.serializers(),
            nativeTypes == null ? null : UnmodifiableCollections.copyOf(nativeTypes),
            this.shouldCopyDefaults(),
            this.implicitInitialization()
         );
   }

   public final boolean acceptsType(final Class<?> type) {
      Objects.requireNonNull(type, "type");
      Set<Class<?>> nativeTypes = this.nativeTypes();
      if (nativeTypes == null) {
         return true;
      }

      if (nativeTypes.contains(type)) {
         return true;
      }

      if (type.isPrimitive() && nativeTypes.contains(Types.box(type))) {
         return true;
      }

      Type unboxed = Types.unbox(type);
      if (unboxed != type && nativeTypes.contains(unboxed)) {
         return true;
      }

      for (Class<?> clazz : nativeTypes) {
         if (clazz.isAssignableFrom(type)) {
            return true;
         }
      }

      return false;
   }

   public abstract boolean shouldCopyDefaults();

   public ConfigurationOptions shouldCopyDefaults(final boolean shouldCopyDefaults) {
      return this.shouldCopyDefaults() == shouldCopyDefaults
         ? this
         : new AutoValue_ConfigurationOptions(
            this.mapFactory(), this.header(), this.serializers(), this.nativeTypes(), shouldCopyDefaults, this.implicitInitialization()
         );
   }

   public abstract boolean implicitInitialization();

   public ConfigurationOptions implicitInitialization(final boolean implicitInitialization) {
      return this.implicitInitialization() == implicitInitialization
         ? this
         : new AutoValue_ConfigurationOptions(
            this.mapFactory(), this.header(), this.serializers(), this.nativeTypes(), this.shouldCopyDefaults(), implicitInitialization
         );
   }

   static class Lazy {
      static final ConfigurationOptions DEFAULTS = new AutoValue_ConfigurationOptions(
         MapFactories.insertionOrdered(), null, TypeSerializerCollection.defaults(), null, true, true
      );
   }
}

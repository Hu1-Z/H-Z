package org.spongepowered.configurate.reference;

import io.leangen.geantyref.TypeToken;
import java.util.concurrent.Executor;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.ScopedConfigurationNode;
import org.spongepowered.configurate.reactive.Disposable;
import org.spongepowered.configurate.reactive.Publisher;
import org.spongepowered.configurate.reactive.Subscriber;
import org.spongepowered.configurate.reactive.TransactionFailedException;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;
import org.spongepowered.configurate.util.UnmodifiableCollections;

class ValueReferenceImpl<T, N extends ScopedConfigurationNode<N>> implements ValueReference<T, N>, Publisher<T> {
   private final ManualConfigurationReference<N> root;
   private final NodePath path;
   private final TypeToken<T> type;
   private final TypeSerializer<T> serializer;
   private final Publisher.Cached<@Nullable T> deserialized;

   ValueReferenceImpl(final ManualConfigurationReference<N> root, final NodePath path, final TypeToken<T> type, final T def) throws SerializationException {
      this.root = root;
      this.path = path;
      this.type = type;
      TypeSerializer<T> serializer = root.node().options().serializers().get(type);
      if (serializer == null) {
         throw new SerializationException(this.path, type.getType(), "Unsupported type" + type);
      }

      this.serializer = serializer;
      this.deserialized = root.updateListener.map(n -> {
         try {
            return this.deserializedValueFrom((N)n, def);
         } catch (SerializationException e) {
            root.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.VALUE, e));
            throw new TransactionFailedException(e);
         }
      }).cache(this.deserializedValueFrom(root.node(), def));
   }

   ValueReferenceImpl(final ManualConfigurationReference<N> root, final NodePath path, final Class<T> type, final @Nullable T def) throws SerializationException {
      this(root, path, TypeToken.get(type), def);
   }

   private T deserializedValueFrom(final N parent, final T defaultVal) throws SerializationException {
      N node = parent.node(this.path);
      if (!node.virtual()) {
         return this.serializer.deserialize(this.type.getType(), node);
      }

      T defaultOrEmpty = defaultVal == null ? this.serializer.emptyValue(this.type.getType(), node.options()) : defaultVal;
      if (node.options().shouldCopyDefaults()) {
         this.serializer.serialize(this.type.getType(), defaultOrEmpty, node);
      }

      return defaultOrEmpty;
   }

   @Override
   public @Nullable T get() {
      return this.deserialized.get();
   }

   @Override
   public boolean set(final @Nullable T value) {
      try {
         this.serializer.serialize(this.type.getType(), value, this.node());
         this.deserialized.submit(value);
         return true;
      } catch (SerializationException e) {
         this.root.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.SAVING, e));
         return false;
      }
   }

   @Override
   public boolean setAndSave(final @Nullable T value) {
      try {
         if (this.set(value)) {
            this.root.save();
            return true;
         }
      } catch (ConfigurateException e) {
         this.root.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.SAVING, e));
      }

      return false;
   }

   @Override
   public Publisher<Boolean> setAndSaveAsync(final @Nullable T value) {
      return Publisher.execute(() -> {
         this.serializer.serialize(this.type.getType(), value, this.node());
         this.deserialized.submit(value);
         this.root.save();
         return true;
      }, this.root.updates().executor());
   }

   @Override
   public boolean update(final Function<@Nullable T, ? extends T> action) {
      try {
         return this.set((T)action.apply(this.get()));
      } catch (Exception t) {
         this.root.errorListener.submit(UnmodifiableCollections.immutableMapEntry(ConfigurationReference.ErrorPhase.VALUE, t));
         return false;
      }
   }

   @Override
   public Publisher<Boolean> updateAsync(final Function<@Nullable T, ? extends T> action) {
      return Publisher.execute(() -> {
         T orig = this.get();
         T updated = (T)action.apply(orig);
         this.serializer.serialize(this.type.getType(), updated, this.node());
         this.deserialized.submit(updated);
         this.root.save();
         return true;
      }, this.root.updates().executor());
   }

   public N node() {
      return this.root.node().node(this.path);
   }

   @Override
   public Disposable subscribe(final Subscriber<? super T> subscriber) {
      return this.deserialized.subscribe(subscriber);
   }

   @Override
   public boolean hasSubscribers() {
      return this.deserialized.hasSubscribers();
   }

   @Override
   public Executor executor() {
      return this.deserialized.executor();
   }
}

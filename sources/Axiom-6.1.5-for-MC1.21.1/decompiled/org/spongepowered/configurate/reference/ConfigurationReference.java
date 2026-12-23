package org.spongepowered.configurate.reference;

import io.leangen.geantyref.TypeToken;
import java.nio.file.Path;
import java.util.Map.Entry;
import java.util.concurrent.ForkJoinPool;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.NodePath;
import org.spongepowered.configurate.ScopedConfigurationNode;
import org.spongepowered.configurate.loader.ConfigurationLoader;
import org.spongepowered.configurate.reactive.Publisher;
import org.spongepowered.configurate.serialize.SerializationException;

public interface ConfigurationReference<N extends ConfigurationNode> extends AutoCloseable {
   static <N extends ScopedConfigurationNode<N>> ConfigurationReference<N> fixed(ConfigurationLoader<? extends N> loader) throws ConfigurateException {
      ConfigurationReference<N> ret = new ManualConfigurationReference<>(loader, ForkJoinPool.commonPool());
      ret.load();
      return ret;
   }

   static <T extends ScopedConfigurationNode<T>> ConfigurationReference<T> watching(
      Function<Path, ConfigurationLoader<? extends T>> loaderCreator, Path file, WatchServiceListener listener
   ) throws ConfigurateException {
      WatchingConfigurationReference<T> ret = new WatchingConfigurationReference<>(loaderCreator.apply(file), listener.taskExecutor);
      ret.load();
      ret.disposable(listener.listenToFile(file, ret));
      return ret;
   }

   void load() throws ConfigurateException;

   void save() throws ConfigurateException;

   void save(ConfigurationNode newNode) throws ConfigurateException;

   Publisher<N> saveAsync();

   Publisher<N> updateAsync(Function<N, ? extends N> updater);

   N node();

   ConfigurationLoader<? extends N> loader();

   N get(Object... path);

   N get(Iterable<?> path);

   default void set(Object[] path, @Nullable Object value) throws SerializationException {
      this.node().node(path).set(value);
   }

   default <T> void set(Object[] path, Class<T> type, @Nullable T value) throws SerializationException {
      this.node().node(path).set(type, value);
   }

   default <T> void set(Object[] path, TypeToken<T> type, @Nullable T value) throws SerializationException {
      this.node().node(path).set(type, value);
   }

   default void set(NodePath path, @Nullable Object value) throws SerializationException {
      this.node().node(path).set(value);
   }

   default <T> void set(NodePath path, Class<T> type, @Nullable T value) throws SerializationException {
      this.node().node(path).set(type, value);
   }

   default <T> void set(NodePath path, TypeToken<T> type, @Nullable T value) throws SerializationException {
      this.node().node(path).set(type, value);
   }

   default <T> ValueReference<T, N> referenceTo(TypeToken<T> type, Object... path) throws SerializationException {
      return this.referenceTo(type, NodePath.of(path));
   }

   default <T> ValueReference<T, N> referenceTo(Class<T> type, Object... path) throws SerializationException {
      return this.referenceTo(type, NodePath.of(path));
   }

   default <T> ValueReference<T, N> referenceTo(TypeToken<T> type, NodePath path) throws SerializationException {
      return this.referenceTo(type, path, null);
   }

   default <T> ValueReference<T, N> referenceTo(Class<T> type, NodePath path) throws SerializationException {
      return this.referenceTo(type, path, null);
   }

   <T> ValueReference<T, N> referenceTo(TypeToken<T> type, NodePath path, @Nullable T defaultValue) throws SerializationException;

   <T> ValueReference<T, N> referenceTo(Class<T> type, NodePath path, @Nullable T defaultValue) throws SerializationException;

   Publisher<N> updates();

   Publisher<Entry<ConfigurationReference.ErrorPhase, Throwable>> errors();

   @Override
   void close();

   enum ErrorPhase {
      LOADING,
      SAVING,
      UNKNOWN,
      VALUE;
   }
}

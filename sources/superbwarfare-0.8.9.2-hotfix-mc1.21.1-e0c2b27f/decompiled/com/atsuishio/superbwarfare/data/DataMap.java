package com.atsuishio.superbwarfare.data;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.AbstractMap.SimpleImmutableEntry;
import java.util.Map.Entry;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;

public class DataMap<T> extends HashMap<String, T> {
   private final String directory;
   private final Map<String, DataLoader.GeneralData<?>> loadedData;

   DataMap(String directory, Map<String, DataLoader.GeneralData<?>> loadedData) {
      this.directory = directory;
      this.loadedData = loadedData;
   }

   @Override
   public int size() {
      return !this.loadedData.containsKey(this.directory) ? 0 : this.loadedData.get(this.directory).getDataMap().size();
   }

   @Override
   public boolean isEmpty() {
      return !this.loadedData.containsKey(this.directory) ? true : this.loadedData.get(this.directory).getDataMap().isEmpty();
   }

   @Override
   public T get(Object key) {
      return (T)(!this.loadedData.containsKey(this.directory) ? null : this.loadedData.get(this.directory).getDataMap().get(key));
   }

   @Override
   public T getOrDefault(Object key, T defaultValue) {
      T value = this.get(key);
      return value == null ? defaultValue : value;
   }

   public T getOrElseGet(Object key, Supplier<T> supplier) {
      T value = this.get(key);
      return value == null ? supplier.get() : value;
   }

   @Override
   public boolean containsKey(Object key) {
      return !this.loadedData.containsKey(this.directory) ? false : this.loadedData.get(this.directory).getDataMap().containsKey(key);
   }

   public T put(String key, T value) {
      return (T)this.loadedData.get(this.directory).getDataMap().put(key, value);
   }

   @Override
   public void putAll(Map<? extends String, ? extends T> m) {
      this.loadedData.get(this.directory).getDataMap().putAll(m);
   }

   @Override
   public T remove(Object key) {
      return (T)this.loadedData.get(this.directory).getDataMap().remove(key);
   }

   @Override
   public void clear() {
      this.loadedData.get(this.directory).getDataMap().clear();
   }

   @Override
   public boolean containsValue(Object value) {
      return !this.loadedData.containsKey(this.directory) ? false : this.loadedData.get(this.directory).getDataMap().containsValue(value);
   }

   @NotNull
   @Override
   public Set<String> keySet() {
      return !this.loadedData.containsKey(this.directory) ? Set.of() : this.loadedData.get(this.directory).getDataMap().keySet();
   }

   @NotNull
   @Override
   public Collection<T> values() {
      return !this.loadedData.containsKey(this.directory)
         ? Set.of()
         : this.loadedData.get(this.directory).getDataMap().values().stream().map(v -> (T)v).toList();
   }

   @NotNull
   @Override
   public Set<Entry<String, T>> entrySet() {
      return !this.loadedData.containsKey(this.directory)
         ? Set.of()
         : this.loadedData
            .get(this.directory)
            .getDataMap()
            .entrySet()
            .stream()
            .map(e -> new SimpleImmutableEntry<>(e.getKey(), e.getValue()))
            .collect(Collectors.toCollection(HashSet::new));
   }
}

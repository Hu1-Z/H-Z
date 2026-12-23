package com.sk89q.worldedit.registry;

import com.google.common.base.Preconditions;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import javax.annotation.Nullable;

public final class NamespacedRegistry<V extends Keyed> extends Registry<V> {
   private static final String MINECRAFT_NAMESPACE = "minecraft";
   private final Set<String> knownNamespaces = new HashSet<>();
   private final String defaultNamespace;

   public NamespacedRegistry(final String name) {
      this(name, "minecraft");
   }

   public NamespacedRegistry(final String name, final boolean checkInitialized) {
      this(name, "minecraft", checkInitialized);
   }

   public NamespacedRegistry(final String name, final String defaultNamespace) {
      this(name, defaultNamespace, false);
   }

   public NamespacedRegistry(final String name, final String defaultNamespace, final boolean checkInitialized) {
      super(name, checkInitialized);
      this.defaultNamespace = defaultNamespace;
   }

   @Nullable
   @Override
   public V get(final String key) {
      return super.get(this.orDefaultNamespace(key));
   }

   @Override
   public V register(final String key, final V value) {
      Objects.requireNonNull(key, "key");
      int i = key.indexOf(58);
      Preconditions.checkState(i > 0, "key is not namespaced");
      V registered = super.register(key, value);
      this.knownNamespaces.add(key.substring(0, i));
      return registered;
   }

   public Set<String> getKnownNamespaces() {
      return Collections.unmodifiableSet(this.knownNamespaces);
   }

   public String getDefaultNamespace() {
      return this.defaultNamespace;
   }

   private String orDefaultNamespace(final String key) {
      return key.indexOf(58) == -1 ? this.defaultNamespace + ":" + key : key;
   }
}

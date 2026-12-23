package com.sk89q.worldedit.registry;

import com.google.common.base.Preconditions;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Supplier;

public abstract class Category<T extends Keyed> implements Keyed {
   private final Set<T> set = new HashSet<>();
   private final Supplier<Set<T>> supplier;
   protected final String id;
   private boolean empty = true;

   public Category(final String id) {
      this.id = id;
      this.supplier = null;
   }

   public Category(final String id, final Supplier<Set<T>> contentSupplier) {
      this.id = id;
      this.supplier = contentSupplier;
   }

   @Override
   public final String id() {
      return this.id;
   }

   public final Set<T> getAll() {
      if (this.empty) {
         this.set.addAll(this.load());
         this.empty = false;
      }

      return this.set;
   }

   @Deprecated
   protected Set<T> load() {
      Preconditions.checkState(this.supplier != null, "load() should be overriden or a supplier should be provided in the constructor.");
      return this.supplier.get();
   }

   public boolean contains(final T object) {
      return this.getAll().contains(object);
   }

   public void invalidateCache() {
      this.set.clear();
      this.empty = true;
   }

   @Override
   public String toString() {
      return this.id();
   }
}

package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.kyori.Key;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class StorageNbtComponentImpl extends NbtComponentImpl<StorageNbtComponent, StorageNbtComponent.Builder> implements StorageNbtComponent {
   private final Key storage;

   protected StorageNbtComponentImpl(
      final @NonNull List<Component> children, final @NonNull Style style, final String nbtPath, final boolean interpret, final Key storage
   ) {
      super(children, style, nbtPath, interpret);
      this.storage = storage;
   }

   public @NonNull StorageNbtComponent nbtPath(final @NonNull String nbtPath) {
      return Objects.equals(this.nbtPath, nbtPath) ? this : new StorageNbtComponentImpl(this.children, this.style, nbtPath, this.interpret, this.storage);
   }

   public @NonNull StorageNbtComponent interpret(final boolean interpret) {
      return this.interpret == interpret ? this : new StorageNbtComponentImpl(this.children, this.style, this.nbtPath, interpret, this.storage);
   }

   @Override
   public @NonNull Key storage() {
      return this.storage;
   }

   @Override
   public @NonNull StorageNbtComponent storage(final @NonNull Key storage) {
      return Objects.equals(this.storage, storage) ? this : new StorageNbtComponentImpl(this.children, this.style, this.nbtPath, this.interpret, storage);
   }

   public @NonNull StorageNbtComponent children(final @NonNull List<Component> children) {
      return new StorageNbtComponentImpl(children, this.style, this.nbtPath, this.interpret, this.storage);
   }

   public @NonNull StorageNbtComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new StorageNbtComponentImpl(this.children, style, this.nbtPath, this.interpret, this.storage);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof StorageNbtComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      StorageNbtComponentImpl that = (StorageNbtComponentImpl)other;
      return Objects.equals(this.storage, that.storage());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      return 31 * result + this.storage.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      super.populateToString(builder);
      builder.put("storage", this.storage);
   }

   public StorageNbtComponent.@NonNull Builder toBuilder() {
      return new StorageNbtComponentImpl.BuilderImpl(this);
   }

   static class BuilderImpl extends NbtComponentImpl.BuilderImpl<StorageNbtComponent, StorageNbtComponent.Builder> implements StorageNbtComponent.Builder {
      private @MonotonicNonNull Key storage;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull StorageNbtComponent component) {
         super(component);
         this.storage = component.storage();
      }

      @Override
      public StorageNbtComponent.@NonNull Builder storage(final @NonNull Key storage) {
         this.storage = storage;
         return this;
      }

      public @NonNull StorageNbtComponent build() {
         if (this.nbtPath == null) {
            throw new IllegalStateException("nbt path must be set");
         } else if (this.storage == null) {
            throw new IllegalStateException("storage must be set");
         } else {
            return new StorageNbtComponentImpl(this.children, this.buildStyle(), this.nbtPath, this.interpret, this.storage);
         }
      }
   }
}

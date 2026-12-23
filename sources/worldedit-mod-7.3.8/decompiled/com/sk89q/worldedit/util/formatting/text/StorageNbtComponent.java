package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.kyori.Key;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface StorageNbtComponent extends NbtComponent<StorageNbtComponent, StorageNbtComponent.Builder>, ScopedComponent<StorageNbtComponent> {
   static StorageNbtComponent.@NonNull Builder builder() {
      return new StorageNbtComponentImpl.BuilderImpl();
   }

   static @NonNull StorageNbtComponent of(final @NonNull String nbtPath, final @NonNull Key storage) {
      return builder().nbtPath(nbtPath).storage(storage).build();
   }

   static @NonNull StorageNbtComponent make(final @NonNull Consumer<? super StorageNbtComponent.Builder> consumer) {
      StorageNbtComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull Key storage();

   @NonNull StorageNbtComponent storage(final @NonNull Key storage);

   interface Builder extends NbtComponentBuilder<StorageNbtComponent, StorageNbtComponent.Builder> {
      StorageNbtComponent.@NonNull Builder storage(final @NonNull Key storage);
   }
}

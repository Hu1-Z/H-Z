package com.sk89q.worldedit.util.formatting.text;

import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface EntityNbtComponent extends NbtComponent<EntityNbtComponent, EntityNbtComponent.Builder>, ScopedComponent<EntityNbtComponent> {
   static EntityNbtComponent.@NonNull Builder builder() {
      return new EntityNbtComponentImpl.BuilderImpl();
   }

   static @NonNull EntityNbtComponent of(final @NonNull String nbtPath, final @NonNull String selector) {
      return builder().nbtPath(nbtPath).selector(selector).build();
   }

   static @NonNull EntityNbtComponent make(final @NonNull Consumer<? super EntityNbtComponent.Builder> consumer) {
      EntityNbtComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String selector();

   @NonNull EntityNbtComponent selector(final @NonNull String selector);

   interface Builder extends NbtComponentBuilder<EntityNbtComponent, EntityNbtComponent.Builder> {
      EntityNbtComponent.@NonNull Builder selector(final @NonNull String selector);
   }
}

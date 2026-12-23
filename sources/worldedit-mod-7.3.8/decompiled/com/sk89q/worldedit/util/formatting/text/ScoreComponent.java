package com.sk89q.worldedit.util.formatting.text;

import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ScoreComponent extends BuildableComponent<ScoreComponent, ScoreComponent.Builder>, ScopedComponent<ScoreComponent> {
   static ScoreComponent.@NonNull Builder builder() {
      return new ScoreComponentImpl.BuilderImpl();
   }

   static ScoreComponent.@NonNull Builder builder(final @NonNull String name, final @NonNull String objective) {
      return builder().name(name).objective(objective);
   }

   static @NonNull ScoreComponent of(final @NonNull String name, final @NonNull String objective) {
      return of(name, objective, null);
   }

   static @NonNull ScoreComponent of(final @NonNull String name, final @NonNull String objective, final @Nullable String value) {
      return builder().name(name).objective(objective).value(value).build();
   }

   static @NonNull ScoreComponent make(final @NonNull Consumer<? super ScoreComponent.Builder> consumer) {
      ScoreComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull ScoreComponent make(
      final @NonNull String name, final @NonNull String objective, final @NonNull Consumer<? super ScoreComponent.Builder> consumer
   ) {
      ScoreComponent.Builder builder = builder(name, objective);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String name();

   @NonNull ScoreComponent name(final @NonNull String name);

   @NonNull String objective();

   @NonNull ScoreComponent objective(final @NonNull String objective);

   @Nullable String value();

   @NonNull ScoreComponent value(final @Nullable String value);

   interface Builder extends ComponentBuilder<ScoreComponent, ScoreComponent.Builder> {
      ScoreComponent.@NonNull Builder name(final @NonNull String name);

      ScoreComponent.@NonNull Builder objective(final @NonNull String objective);

      ScoreComponent.@NonNull Builder value(final @Nullable String value);
   }
}

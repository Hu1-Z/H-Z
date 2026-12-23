package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import com.sk89q.worldedit.util.formatting.text.util.ShadyPines;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface TranslatableComponent extends BuildableComponent<TranslatableComponent, TranslatableComponent.Builder>, ScopedComponent<TranslatableComponent> {
   static TranslatableComponent.@NonNull Builder builder() {
      return new TranslatableComponentImpl.BuilderImpl();
   }

   static TranslatableComponent.@NonNull Builder builder(final @NonNull String key) {
      return builder().key(key);
   }

   static @NonNull TranslatableComponent of(final @NonNull String key) {
      return builder(key).build();
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @Nullable TextColor color) {
      return builder(key).color(color).build();
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(key, color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(key).color(color).decorations(decorations, true).build();
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @NonNull Component... args) {
      return of(key, null, args);
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @Nullable TextColor color, final @NonNull Component... args) {
      return of(key, color, Collections.emptySet(), args);
   }

   static @NonNull TranslatableComponent of(
      final @NonNull String key, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations, final @NonNull Component... args
   ) {
      return of(key, color, decorations, Arrays.asList(args));
   }

   static @NonNull TranslatableComponent of(final @NonNull String key, final @NonNull List<? extends Component> args) {
      return of(key, null, args);
   }

   static TranslatableComponent of(final @NonNull String key, final @Nullable TextColor color, final @NonNull List<? extends Component> args) {
      return of(key, color, Collections.emptySet(), args);
   }

   static @NonNull TranslatableComponent of(
      final @NonNull String key, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations, final @NonNull List<? extends Component> args
   ) {
      return builder(key).color(color).decorations(decorations, true).args(args).build();
   }

   static @NonNull TranslatableComponent make(final @NonNull Consumer<? super TranslatableComponent.Builder> consumer) {
      TranslatableComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull TranslatableComponent make(final @NonNull String key, final @NonNull Consumer<? super TranslatableComponent.Builder> consumer) {
      TranslatableComponent.Builder builder = builder(key);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull TranslatableComponent make(
      final @NonNull String key, final @NonNull List<? extends Component> args, final @NonNull Consumer<? super TranslatableComponent.Builder> consumer
   ) {
      TranslatableComponent.Builder builder = builder(key).args(args);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String key();

   @NonNull TranslatableComponent key(final @NonNull String key);

   @NonNull List<Component> args();

   @NonNull TranslatableComponent args(final @NonNull Component @NonNull ... args);

   @NonNull TranslatableComponent args(final @NonNull List<? extends Component> args);

   interface Builder extends ComponentBuilder<TranslatableComponent, TranslatableComponent.Builder> {
      TranslatableComponent.@NonNull Builder key(final @NonNull String key);

      TranslatableComponent.@NonNull Builder args(final @NonNull ComponentBuilder<?, ?> arg);

      TranslatableComponent.@NonNull Builder args(final @NonNull ComponentBuilder<?, ?>... args);

      TranslatableComponent.@NonNull Builder args(final @NonNull Component arg);

      TranslatableComponent.@NonNull Builder args(final @NonNull Component... args);

      TranslatableComponent.@NonNull Builder args(final @NonNull List<? extends Component> args);
   }
}

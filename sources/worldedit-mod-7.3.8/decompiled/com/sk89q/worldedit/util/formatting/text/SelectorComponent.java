package com.sk89q.worldedit.util.formatting.text;

import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface SelectorComponent extends BuildableComponent<SelectorComponent, SelectorComponent.Builder>, ScopedComponent<SelectorComponent> {
   static SelectorComponent.@NonNull Builder builder() {
      return new SelectorComponentImpl.BuilderImpl();
   }

   static SelectorComponent.@NonNull Builder builder(final @NonNull String pattern) {
      return builder().pattern(pattern);
   }

   static @NonNull SelectorComponent of(final @NonNull String pattern) {
      return builder(pattern).build();
   }

   static @NonNull SelectorComponent make(final @NonNull Consumer<? super SelectorComponent.Builder> consumer) {
      SelectorComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull SelectorComponent make(final @NonNull String pattern, final @NonNull Consumer<? super SelectorComponent.Builder> consumer) {
      SelectorComponent.Builder builder = builder(pattern);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String pattern();

   @NonNull SelectorComponent pattern(final @NonNull String pattern);

   interface Builder extends ComponentBuilder<SelectorComponent, SelectorComponent.Builder> {
      SelectorComponent.@NonNull Builder pattern(final @NonNull String pattern);
   }
}

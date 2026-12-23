package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import com.sk89q.worldedit.util.formatting.text.util.ShadyPines;
import java.util.Collections;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface KeybindComponent extends BuildableComponent<KeybindComponent, KeybindComponent.Builder>, ScopedComponent<KeybindComponent> {
   static KeybindComponent.@NonNull Builder builder() {
      return new KeybindComponentImpl.BuilderImpl();
   }

   static KeybindComponent.@NonNull Builder builder(final @NonNull String keybind) {
      return builder().keybind(keybind);
   }

   static @NonNull KeybindComponent of(final @NonNull String keybind) {
      return builder(keybind).build();
   }

   static @NonNull KeybindComponent of(final @NonNull String keybind, final @Nullable TextColor color) {
      return of(keybind, color, Collections.emptySet());
   }

   static @NonNull KeybindComponent of(final @NonNull String content, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(content, color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull KeybindComponent of(final @NonNull String keybind, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(keybind).color(color).decorations(decorations, true).build();
   }

   static @NonNull KeybindComponent make(final @NonNull Consumer<? super KeybindComponent.Builder> consumer) {
      KeybindComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull KeybindComponent make(final @NonNull String keybind, final @NonNull Consumer<? super KeybindComponent.Builder> consumer) {
      KeybindComponent.Builder builder = builder(keybind);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String keybind();

   @NonNull KeybindComponent keybind(final @NonNull String keybind);

   interface Builder extends ComponentBuilder<KeybindComponent, KeybindComponent.Builder> {
      KeybindComponent.@NonNull Builder keybind(final @NonNull String keybind);
   }
}

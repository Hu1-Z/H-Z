package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ComponentBuilders {
   static BlockNbtComponent.@NonNull Builder blockNbt() {
      return BlockNbtComponent.builder();
   }

   static EntityNbtComponent.@NonNull Builder entityNbt() {
      return EntityNbtComponent.builder();
   }

   static StorageNbtComponent.@NonNull Builder storageNbt() {
      return StorageNbtComponent.builder();
   }

   static KeybindComponent.@NonNull Builder keybind() {
      return KeybindComponent.builder();
   }

   static KeybindComponent.@NonNull Builder keybind(final @NonNull String keybind) {
      return KeybindComponent.builder(keybind);
   }

   static ScoreComponent.@NonNull Builder score() {
      return ScoreComponent.builder();
   }

   static ScoreComponent.@NonNull Builder score(final @NonNull String name, final @NonNull String objective) {
      return ScoreComponent.builder(name, objective);
   }

   static SelectorComponent.@NonNull Builder selector() {
      return SelectorComponent.builder();
   }

   static SelectorComponent.@NonNull Builder selector(final @NonNull String pattern) {
      return SelectorComponent.builder(pattern);
   }

   static TextComponent.@NonNull Builder text() {
      return TextComponent.builder();
   }

   static TextComponent.@NonNull Builder text(final @NonNull String content, final @Nullable TextColor color) {
      return TextComponent.builder(content).color(color);
   }

   static TextComponent.@NonNull Builder text(final char value) {
      return text(String.valueOf(value));
   }

   static TextComponent.@NonNull Builder text(final double value) {
      return text(String.valueOf(value));
   }

   static TextComponent.@NonNull Builder text(final float value) {
      return text(String.valueOf(value));
   }

   static TextComponent.@NonNull Builder text(final int value) {
      return text(String.valueOf(value));
   }

   static TextComponent.@NonNull Builder text(final long value) {
      return text(String.valueOf(value));
   }

   static TextComponent.@NonNull Builder text(final @NonNull String content) {
      return TextComponent.builder(content);
   }

   static TranslatableComponent.@NonNull Builder translatable() {
      return TranslatableComponent.builder();
   }

   static TranslatableComponent.@NonNull Builder translatable(final @NonNull String key) {
      return TranslatableComponent.builder(key);
   }
}

package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import com.sk89q.worldedit.util.formatting.text.util.ShadyPines;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface TextComponent extends BuildableComponent<TextComponent, TextComponent.Builder>, ScopedComponent<TextComponent> {
   static @NonNull TextComponent empty() {
      return TextComponentImpl.EMPTY;
   }

   static @NonNull TextComponent newline() {
      return TextComponentImpl.NEWLINE;
   }

   static @NonNull TextComponent space() {
      return TextComponentImpl.SPACE;
   }

   static @NonNull TextComponent join(final @NonNull Component separator, final Component... components) {
      return join(separator, Arrays.asList(components));
   }

   static @NonNull TextComponent join(final @NonNull Component separator, final Iterable<? extends Component> components) {
      Iterator<? extends Component> it = components.iterator();
      if (!it.hasNext()) {
         return empty();
      }

      TextComponent.Builder builder = builder();

      while (it.hasNext()) {
         builder.append(it.next());
         if (it.hasNext()) {
            builder.append(separator);
         }
      }

      return builder.build();
   }

   static @NonNull TextComponent of(final @NonNull String content) {
      return content.isEmpty() ? empty() : builder(content).build();
   }

   static @NonNull TextComponent of(final @NonNull String content, final @Nullable TextColor color) {
      return builder(content).color(color).build();
   }

   static @NonNull TextComponent of(final @NonNull String content, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(content, color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final @NonNull String content, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(content).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final @NonNull String content, final @NonNull Style style) {
      return builder(content).style(style).build();
   }

   static @NonNull TextComponent of(final boolean value) {
      return of(String.valueOf(value));
   }

   static @NonNull TextComponent of(final boolean value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final boolean value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final boolean value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final boolean value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static @NonNull TextComponent of(final char value) {
      if (value == '\n') {
         return newline();
      } else {
         return value == ' ' ? space() : of(String.valueOf(value));
      }
   }

   static @NonNull TextComponent of(final char value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final char value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final char value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final char value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static @NonNull TextComponent of(final double value) {
      return of(String.valueOf(value));
   }

   static @NonNull TextComponent of(final double value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final double value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final double value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final double value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static @NonNull TextComponent of(final float value) {
      return of(String.valueOf(value));
   }

   static @NonNull TextComponent of(final float value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final float value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final float value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final float value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static @NonNull TextComponent of(final int value) {
      return of(String.valueOf(value));
   }

   static @NonNull TextComponent of(final int value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final int value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final int value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final int value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static @NonNull TextComponent of(final long value) {
      return of(String.valueOf(value));
   }

   static @NonNull TextComponent of(final long value, final @Nullable TextColor color) {
      return builder(String.valueOf(value)).color(color).build();
   }

   static @NonNull TextComponent of(final long value, final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      return of(String.valueOf(value), color, ShadyPines.enumSet(TextDecoration.class, decorations));
   }

   static @NonNull TextComponent of(final long value, final @Nullable TextColor color, final @NonNull Set<TextDecoration> decorations) {
      return builder(String.valueOf(value)).color(color).decorations(decorations, true).build();
   }

   static @NonNull TextComponent of(final long value, final @NonNull Style style) {
      return builder(String.valueOf(value)).style(style).build();
   }

   static TextComponent.@NonNull Builder builder() {
      return new TextComponentImpl.BuilderImpl();
   }

   static TextComponent.@NonNull Builder builder(final @NonNull String content) {
      return builder().content(content);
   }

   static TextComponent.@NonNull Builder builder(final @NonNull String content, final @Nullable TextColor color) {
      return builder(content).color(color);
   }

   static @NonNull TextComponent make(final @NonNull Consumer<? super TextComponent.Builder> consumer) {
      TextComponent.Builder builder = builder();
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   static @NonNull TextComponent make(final @NonNull String content, final @NonNull Consumer<? super TextComponent.Builder> consumer) {
      TextComponent.Builder builder = builder(content);
      return AbstractComponentBuilder.configureAndBuild(builder, consumer);
   }

   @NonNull String content();

   @NonNull TextComponent content(final @NonNull String content);

   boolean isEmpty();

   interface Builder extends ComponentBuilder<TextComponent, TextComponent.Builder> {
      TextComponent.@NonNull Builder content(final @NonNull String content);
   }
}

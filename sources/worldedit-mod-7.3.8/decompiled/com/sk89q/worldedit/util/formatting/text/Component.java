package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.event.ClickEvent;
import com.sk89q.worldedit.util.formatting.text.event.HoverEvent;
import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface Component {
   @NonNull List<Component> children();

   @NonNull Component children(final @NonNull List<Component> children);

   default boolean contains(final @NonNull Component that) {
      if (this == that) {
         return true;
      }

      for (Component child : this.children()) {
         if (child.contains(that)) {
            return true;
         }
      }

      HoverEvent hoverEvent = this.hoverEvent();
      if (hoverEvent != null) {
         Component hover = hoverEvent.value();
         if (that == hover) {
            return true;
         }

         for (Component child : hover.children()) {
            if (child.contains(that)) {
               return true;
            }
         }
      }

      return false;
   }

   default void detectCycle(final @NonNull Component that) {
      if (that.contains(this)) {
         throw new IllegalStateException("Component cycle detected between " + this + " and " + that);
      }
   }

   @NonNull Component append(final @NonNull Component component);

   default @NonNull Component append(final @NonNull ComponentBuilder<?, ?> builder) {
      return this.append(builder.build());
   }

   @NonNull Style style();

   @NonNull Component style(final @NonNull Style style);

   default @NonNull Component style(final @NonNull Consumer<Style.Builder> consumer) {
      return this.style(this.style().edit(consumer));
   }

   default @NonNull Component style(final @NonNull Consumer<Style.Builder> consumer, final Style.Merge.@NonNull Strategy strategy) {
      return this.style(this.style().edit(consumer, strategy));
   }

   default @NonNull Component style(final Style.@NonNull Builder style) {
      return this.style(style.build());
   }

   default @NonNull Component mergeStyle(final @NonNull Component that) {
      return this.mergeStyle(that, Style.Merge.all());
   }

   default @NonNull Component mergeStyle(final @NonNull Component that, final Style.@NonNull Merge @NonNull ... merges) {
      return this.mergeStyle(that, Style.Merge.of(merges));
   }

   default @NonNull Component mergeStyle(final @NonNull Component that, final @NonNull Set<Style.Merge> merges) {
      return this.style(this.style().merge(that.style(), merges));
   }

   default @Nullable TextColor color() {
      return this.style().color();
   }

   default @NonNull Component color(final @Nullable TextColor color) {
      return this.style(this.style().color(color));
   }

   default @NonNull Component colorIfAbsent(final @Nullable TextColor color) {
      return this.color() == null ? this.color(color) : this;
   }

   default boolean hasDecoration(final @NonNull TextDecoration decoration) {
      return this.decoration(decoration) == TextDecoration.State.TRUE;
   }

   default TextDecoration.@NonNull State decoration(final @NonNull TextDecoration decoration) {
      return this.style().decoration(decoration);
   }

   default @NonNull Component decoration(final @NonNull TextDecoration decoration, final boolean flag) {
      return this.decoration(decoration, TextDecoration.State.byBoolean(flag));
   }

   default @NonNull Component decoration(final @NonNull TextDecoration decoration, final TextDecoration.@NonNull State state) {
      return this.style(this.style().decoration(decoration, state));
   }

   default @NonNull Set<TextDecoration> decorations() {
      return this.decorations(Collections.emptySet());
   }

   default @NonNull Set<TextDecoration> decorations(final @NonNull Set<TextDecoration> defaultValues) {
      return this.style().decorations(defaultValues);
   }

   default @Nullable ClickEvent clickEvent() {
      return this.style().clickEvent();
   }

   default @NonNull Component clickEvent(final @Nullable ClickEvent event) {
      return this.style(this.style().clickEvent(event));
   }

   default @Nullable HoverEvent hoverEvent() {
      return this.style().hoverEvent();
   }

   default @NonNull Component hoverEvent(final @Nullable HoverEvent event) {
      if (event != null) {
         this.detectCycle(event.value());
      }

      return this.style(this.style().hoverEvent(event));
   }

   default @Nullable String insertion() {
      return this.style().insertion();
   }

   default @NonNull Component insertion(final @Nullable String insertion) {
      return this.style(this.style().insertion(insertion));
   }

   @Deprecated
   default @NonNull Component mergeColor(final @NonNull Component that) {
      return this.style(this.style().mergeColor(that.style()));
   }

   @Deprecated
   default @NonNull Component mergeDecorations(final @NonNull Component that) {
      return this.style(this.style().mergeDecorations(that.style()));
   }

   @Deprecated
   default @NonNull Component mergeEvents(final @NonNull Component that) {
      return this.style(this.style().mergeEvents(that.style()));
   }

   default boolean hasStyling() {
      return !this.style().isEmpty();
   }
}

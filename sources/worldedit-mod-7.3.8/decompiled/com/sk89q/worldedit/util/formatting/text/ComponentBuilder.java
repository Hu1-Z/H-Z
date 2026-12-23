package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.event.ClickEvent;
import com.sk89q.worldedit.util.formatting.text.event.HoverEvent;
import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import java.util.Collections;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ComponentBuilder<C extends BuildableComponent<C, B>, B extends ComponentBuilder<C, B>> {
   default @NonNull B append(final @NonNull String content) {
      return this.append(TextComponent.of(content));
   }

   default @NonNull B append(final @NonNull String content, final @NonNull TextColor color) {
      return this.append(TextComponent.of(content, color));
   }

   default @NonNull B append(final @NonNull String content, final @NonNull TextColor color, final TextDecoration @NonNull ... decorations) {
      return this.append(TextComponent.of(content, color, decorations));
   }

   default @NonNull B append(final @NonNull String content, final @NonNull Consumer<? super TextComponent.Builder> builder) {
      return this.append(TextComponent.make(content, builder));
   }

   @NonNull B append(final @NonNull Component component);

   default @NonNull B append(final @NonNull ComponentBuilder<?, ?> builder) {
      return this.append(builder.build());
   }

   @NonNull B append(final @NonNull Component @NonNull ... components);

   @NonNull B append(final @NonNull Iterable<? extends Component> components);

   default @NonNull B apply(final @NonNull Consumer<? super ComponentBuilder<?, ?>> consumer) {
      consumer.accept(this);
      return (B)this;
   }

   @NonNull B applyDeep(final @NonNull Consumer<? super ComponentBuilder<?, ?>> action);

   @NonNull B mapChildren(final @NonNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function);

   @NonNull B mapChildrenDeep(final @NonNull Function<BuildableComponent<?, ?>, ? extends BuildableComponent<?, ?>> function);

   @NonNull B style(final @NonNull Style style);

   @NonNull B style(final @NonNull Consumer<Style.Builder> consumer);

   @NonNull B color(final @Nullable TextColor color);

   @NonNull B colorIfAbsent(final @Nullable TextColor color);

   default @NonNull B decorations(final @NonNull Set<TextDecoration> decorations, final boolean flag) {
      TextDecoration.State state = TextDecoration.State.byBoolean(flag);
      decorations.forEach(decoration -> this.decoration(decoration, state));
      return (B)this;
   }

   default @NonNull B decoration(final @NonNull TextDecoration decoration, final boolean flag) {
      return this.decoration(decoration, TextDecoration.State.byBoolean(flag));
   }

   @NonNull B decoration(final @NonNull TextDecoration decoration, final TextDecoration.@NonNull State state);

   @NonNull B clickEvent(final @Nullable ClickEvent event);

   @NonNull B hoverEvent(final @Nullable HoverEvent event);

   @NonNull B insertion(final @Nullable String insertion);

   default @NonNull B mergeStyle(final @NonNull Component that) {
      return this.mergeStyle(that, Style.Merge.all());
   }

   default @NonNull B mergeStyle(final @NonNull Component that, final Style.@NonNull Merge @NonNull ... merges) {
      return this.mergeStyle(that, Style.Merge.of(merges));
   }

   @NonNull B mergeStyle(final @NonNull Component that, final @NonNull Set<Style.Merge> merges);

   @Deprecated
   default @NonNull B mergeColor(final @NonNull Component that) {
      return this.mergeStyle(that, Collections.singleton(Style.Merge.COLOR));
   }

   @Deprecated
   default @NonNull B mergeDecorations(final @NonNull Component that) {
      return this.mergeStyle(that, Collections.singleton(Style.Merge.DECORATIONS));
   }

   @Deprecated
   default @NonNull B mergeEvents(final @NonNull Component that) {
      return this.mergeStyle(that, Collections.singleton(Style.Merge.EVENTS));
   }

   @NonNull B resetStyle();

   @NonNull C build();
}

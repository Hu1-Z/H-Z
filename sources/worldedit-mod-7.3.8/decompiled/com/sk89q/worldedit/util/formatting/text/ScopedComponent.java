package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.event.ClickEvent;
import com.sk89q.worldedit.util.formatting.text.event.HoverEvent;
import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.formatting.text.format.TextColor;
import com.sk89q.worldedit.util.formatting.text.format.TextDecoration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface ScopedComponent<C extends Component> extends Component {
   @Override
   @NonNull C children(final @NonNull List<Component> children);

   @Override
   @NonNull C style(final @NonNull Style style);

   @Override
   default @NonNull C style(final @NonNull Consumer<Style.Builder> style) {
      return (C)Component.super.style(style);
   }

   @Override
   default @NonNull C style(final Style.@NonNull Builder style) {
      return (C)Component.super.style(style);
   }

   @Override
   default @NonNull C mergeStyle(final @NonNull Component that) {
      return (C)Component.super.mergeStyle(that);
   }

   @Override
   default @NonNull C mergeStyle(final @NonNull Component that, final Style.@NonNull Merge @NonNull ... merges) {
      return (C)Component.super.mergeStyle(that, merges);
   }

   @Override
   default @NonNull C append(final @NonNull Component component) {
      this.detectCycle(component);
      List<Component> oldChildren = this.children();
      List<Component> newChildren = new ArrayList<>(oldChildren.size() + 1);
      newChildren.addAll(oldChildren);
      newChildren.add(component);
      return this.children(newChildren);
   }

   @Override
   default @NonNull C append(final @NonNull ComponentBuilder<?, ?> builder) {
      return (C)Component.super.append(builder);
   }

   @Override
   default @NonNull C mergeStyle(final @NonNull Component that, final @NonNull Set<Style.Merge> merges) {
      return (C)Component.super.mergeStyle(that, merges);
   }

   @Override
   default @NonNull C color(final @Nullable TextColor color) {
      return (C)Component.super.color(color);
   }

   @Override
   default @NonNull C colorIfAbsent(final @Nullable TextColor color) {
      return (C)Component.super.colorIfAbsent(color);
   }

   @Override
   default @NonNull C decoration(final @NonNull TextDecoration decoration, final boolean flag) {
      return (C)Component.super.decoration(decoration, flag);
   }

   @Override
   default @NonNull C decoration(final @NonNull TextDecoration decoration, final TextDecoration.@NonNull State state) {
      return (C)Component.super.decoration(decoration, state);
   }

   @Override
   default @NonNull C clickEvent(final @Nullable ClickEvent event) {
      return (C)Component.super.clickEvent(event);
   }

   @Override
   default @NonNull C hoverEvent(final @Nullable HoverEvent event) {
      return (C)Component.super.hoverEvent(event);
   }

   @Override
   default @NonNull C insertion(final @Nullable String insertion) {
      return (C)Component.super.insertion(insertion);
   }

   @Deprecated
   @Override
   default @NonNull C mergeColor(final @NonNull Component that) {
      return (C)Component.super.mergeColor(that);
   }

   @Deprecated
   @Override
   default @NonNull C mergeDecorations(final @NonNull Component that) {
      return (C)Component.super.mergeDecorations(that);
   }

   @Deprecated
   @Override
   default @NonNull C mergeEvents(final @NonNull Component that) {
      return (C)Component.super.mergeEvents(that);
   }
}

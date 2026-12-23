package com.sk89q.worldedit.util.formatting.text.renderer;

import com.sk89q.worldedit.util.formatting.text.BlockNbtComponent;
import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.EntityNbtComponent;
import com.sk89q.worldedit.util.formatting.text.KeybindComponent;
import com.sk89q.worldedit.util.formatting.text.NbtComponent;
import com.sk89q.worldedit.util.formatting.text.ScoreComponent;
import com.sk89q.worldedit.util.formatting.text.SelectorComponent;
import com.sk89q.worldedit.util.formatting.text.StorageNbtComponent;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.TranslatableComponent;
import org.checkerframework.checker.nullness.qual.NonNull;

public abstract class AbstractComponentRenderer<C> implements ComponentRenderer<C> {
   @Override
   public @NonNull Component render(final @NonNull Component component, final @NonNull C context) {
      if (component instanceof TextComponent) {
         return this.renderText((TextComponent)component, context);
      }

      if (component instanceof TranslatableComponent) {
         return this.renderTranslatable((TranslatableComponent)component, context);
      }

      if (component instanceof KeybindComponent) {
         return this.renderKeybind((KeybindComponent)component, context);
      }

      if (component instanceof ScoreComponent) {
         return this.renderScore((ScoreComponent)component, context);
      }

      if (component instanceof SelectorComponent) {
         return this.renderSelector((SelectorComponent)component, context);
      }

      if (component instanceof NbtComponent) {
         if (component instanceof BlockNbtComponent) {
            return this.renderBlockNbt((BlockNbtComponent)component, context);
         }

         if (component instanceof EntityNbtComponent) {
            return this.renderEntityNbt((EntityNbtComponent)component, context);
         }

         if (component instanceof StorageNbtComponent) {
            return this.renderStorageNbt((StorageNbtComponent)component, context);
         }
      }

      return component;
   }

   protected abstract @NonNull Component renderBlockNbt(final @NonNull BlockNbtComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderEntityNbt(final @NonNull EntityNbtComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderStorageNbt(final @NonNull StorageNbtComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderKeybind(final @NonNull KeybindComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderScore(final @NonNull ScoreComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderSelector(final @NonNull SelectorComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderText(final @NonNull TextComponent component, final @NonNull C context);

   protected abstract @NonNull Component renderTranslatable(final @NonNull TranslatableComponent component, final @NonNull C context);
}

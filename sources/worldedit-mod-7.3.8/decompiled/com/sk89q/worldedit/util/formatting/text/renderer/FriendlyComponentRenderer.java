package com.sk89q.worldedit.util.formatting.text.renderer;

import com.sk89q.worldedit.util.formatting.text.Component;
import java.text.MessageFormat;
import java.util.function.BiFunction;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

@Deprecated
public abstract class FriendlyComponentRenderer<C> implements ComponentRenderer<C> {
   private final TranslatableComponentRenderer<C> renderer = new TranslatableComponentRenderer<C>() {
      @Override
      protected @Nullable MessageFormat translation(final @NonNull C context, final @NonNull String key) {
         return FriendlyComponentRenderer.this.translation(context, key);
      }
   };

   public static <C> @NonNull FriendlyComponentRenderer<C> from(final @NonNull BiFunction<C, String, MessageFormat> translations) {
      return new FriendlyComponentRenderer<C>() {
         @Override
         protected @NonNull MessageFormat translation(final @NonNull C context, final @NonNull String key) {
            return translations.apply(context, key);
         }
      };
   }

   @Override
   public @NonNull Component render(final @NonNull Component component, final @NonNull C context) {
      return this.renderer.render(component, context);
   }

   protected abstract @Nullable MessageFormat translation(final @NonNull C context, final @NonNull String key);
}

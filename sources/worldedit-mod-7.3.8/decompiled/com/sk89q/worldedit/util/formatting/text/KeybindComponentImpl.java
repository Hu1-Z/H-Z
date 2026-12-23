package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class KeybindComponentImpl extends AbstractComponent implements KeybindComponent {
   private final String keybind;

   KeybindComponentImpl(final @NonNull List<Component> children, final @NonNull Style style, final @NonNull String keybind) {
      super(children, style);
      this.keybind = keybind;
   }

   @Override
   public @NonNull String keybind() {
      return this.keybind;
   }

   @Override
   public @NonNull KeybindComponent keybind(final @NonNull String keybind) {
      return Objects.equals(this.keybind, keybind) ? this : new KeybindComponentImpl(this.children, this.style, Objects.requireNonNull(keybind, "keybind"));
   }

   public @NonNull KeybindComponent children(final @NonNull List<Component> children) {
      return new KeybindComponentImpl(children, this.style, this.keybind);
   }

   public @NonNull KeybindComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new KeybindComponentImpl(this.children, style, this.keybind);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof KeybindComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      KeybindComponent that = (KeybindComponent)other;
      return Objects.equals(this.keybind, that.keybind());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      return 31 * result + this.keybind.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      builder.put("keybind", this.keybind);
   }

   public KeybindComponent.@NonNull Builder toBuilder() {
      return new KeybindComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl extends AbstractComponentBuilder<KeybindComponent, KeybindComponent.Builder> implements KeybindComponent.Builder {
      private @Nullable String keybind;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull KeybindComponent component) {
         super(component);
         this.keybind = component.keybind();
      }

      @Override
      public KeybindComponent.@NonNull Builder keybind(final @NonNull String keybind) {
         this.keybind = keybind;
         return this;
      }

      public @NonNull KeybindComponent build() {
         if (this.keybind == null) {
            throw new IllegalStateException("keybind must be set");
         } else {
            return new KeybindComponentImpl(this.children, this.buildStyle(), this.keybind);
         }
      }
   }
}

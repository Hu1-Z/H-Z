package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class EntityNbtComponentImpl extends NbtComponentImpl<EntityNbtComponent, EntityNbtComponent.Builder> implements EntityNbtComponent {
   private final String selector;

   EntityNbtComponentImpl(
      final @NonNull List<Component> children, final @NonNull Style style, final String nbtPath, final boolean interpret, final String selector
   ) {
      super(children, style, nbtPath, interpret);
      this.selector = selector;
   }

   public @NonNull EntityNbtComponent nbtPath(final @NonNull String nbtPath) {
      return Objects.equals(this.nbtPath, nbtPath) ? this : new EntityNbtComponentImpl(this.children, this.style, nbtPath, this.interpret, this.selector);
   }

   public @NonNull EntityNbtComponent interpret(final boolean interpret) {
      return this.interpret == interpret ? this : new EntityNbtComponentImpl(this.children, this.style, this.nbtPath, interpret, this.selector);
   }

   @Override
   public @NonNull String selector() {
      return this.selector;
   }

   @Override
   public @NonNull EntityNbtComponent selector(final @NonNull String selector) {
      return Objects.equals(this.selector, selector) ? this : new EntityNbtComponentImpl(this.children, this.style, this.nbtPath, this.interpret, selector);
   }

   public @NonNull EntityNbtComponent children(final @NonNull List<Component> children) {
      return new EntityNbtComponentImpl(children, this.style, this.nbtPath, this.interpret, this.selector);
   }

   public @NonNull EntityNbtComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new EntityNbtComponentImpl(this.children, style, this.nbtPath, this.interpret, this.selector);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof EntityNbtComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      EntityNbtComponentImpl that = (EntityNbtComponentImpl)other;
      return Objects.equals(this.selector, that.selector());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      return 31 * result + this.selector.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      super.populateToString(builder);
      builder.put("selector", this.selector);
   }

   public EntityNbtComponent.@NonNull Builder toBuilder() {
      return new EntityNbtComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl extends NbtComponentImpl.BuilderImpl<EntityNbtComponent, EntityNbtComponent.Builder> implements EntityNbtComponent.Builder {
      private @Nullable String selector;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull EntityNbtComponent component) {
         super(component);
         this.selector = component.selector();
      }

      @Override
      public EntityNbtComponent.@NonNull Builder selector(final @NonNull String selector) {
         this.selector = selector;
         return this;
      }

      public @NonNull EntityNbtComponent build() {
         if (this.nbtPath == null) {
            throw new IllegalStateException("nbt path must be set");
         } else if (this.selector == null) {
            throw new IllegalStateException("selector must be set");
         } else {
            return new EntityNbtComponentImpl(this.children, this.buildStyle(), this.nbtPath, this.interpret, this.selector);
         }
      }
   }
}

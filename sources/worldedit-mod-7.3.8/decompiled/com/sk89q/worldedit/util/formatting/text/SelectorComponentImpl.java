package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class SelectorComponentImpl extends AbstractComponent implements SelectorComponent {
   private final String pattern;

   SelectorComponentImpl(final @NonNull List<Component> children, final @NonNull Style style, final @NonNull String pattern) {
      super(children, style);
      this.pattern = pattern;
   }

   @Override
   public @NonNull String pattern() {
      return this.pattern;
   }

   @Override
   public @NonNull SelectorComponent pattern(final @NonNull String pattern) {
      return Objects.equals(this.pattern, pattern) ? this : new SelectorComponentImpl(this.children, this.style, Objects.requireNonNull(pattern, "pattern"));
   }

   public @NonNull SelectorComponent children(final @NonNull List<Component> children) {
      return new SelectorComponentImpl(children, this.style, this.pattern);
   }

   public @NonNull SelectorComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new SelectorComponentImpl(this.children, style, this.pattern);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof SelectorComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      SelectorComponent that = (SelectorComponent)other;
      return Objects.equals(this.pattern, that.pattern());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      return 31 * result + this.pattern.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      builder.put("pattern", this.pattern);
   }

   public SelectorComponent.@NonNull Builder toBuilder() {
      return new SelectorComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl extends AbstractComponentBuilder<SelectorComponent, SelectorComponent.Builder> implements SelectorComponent.Builder {
      private @Nullable String pattern;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull SelectorComponent component) {
         super(component);
         this.pattern = component.pattern();
      }

      @Override
      public SelectorComponent.@NonNull Builder pattern(final @NonNull String pattern) {
         this.pattern = pattern;
         return this;
      }

      public @NonNull SelectorComponent build() {
         if (this.pattern == null) {
            throw new IllegalStateException("pattern must be set");
         } else {
            return new SelectorComponentImpl(this.children, this.buildStyle(), this.pattern);
         }
      }
   }
}

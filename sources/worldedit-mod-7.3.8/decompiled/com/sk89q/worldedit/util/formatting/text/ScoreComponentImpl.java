package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class ScoreComponentImpl extends AbstractComponent implements ScoreComponent {
   private final String name;
   private final String objective;
   private final @Nullable String value;

   ScoreComponentImpl(
      final @NonNull List<Component> children,
      final @NonNull Style style,
      final @NonNull String name,
      final @NonNull String objective,
      final @Nullable String value
   ) {
      super(children, style);
      this.name = name;
      this.objective = objective;
      this.value = value;
   }

   @Override
   public @NonNull String name() {
      return this.name;
   }

   @Override
   public @NonNull ScoreComponent name(final @NonNull String name) {
      return Objects.equals(this.name, name)
         ? this
         : new ScoreComponentImpl(this.children, this.style, Objects.requireNonNull(name, "name"), this.objective, this.value);
   }

   @Override
   public @NonNull String objective() {
      return this.objective;
   }

   @Override
   public @NonNull ScoreComponent objective(final @NonNull String objective) {
      return Objects.equals(this.objective, objective)
         ? this
         : new ScoreComponentImpl(this.children, this.style, this.name, Objects.requireNonNull(objective, "objective"), this.value);
   }

   @Override
   public @Nullable String value() {
      return this.value;
   }

   @Override
   public @NonNull ScoreComponent value(final @Nullable String value) {
      return Objects.equals(this.value, value) ? this : new ScoreComponentImpl(this.children, this.style, this.name, this.objective, value);
   }

   public @NonNull ScoreComponent children(final @NonNull List<Component> children) {
      return new ScoreComponentImpl(children, this.style, this.name, this.objective, this.value);
   }

   public @NonNull ScoreComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new ScoreComponentImpl(this.children, style, this.name, this.objective, this.value);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof ScoreComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      ScoreComponent that = (ScoreComponent)other;
      return Objects.equals(this.name, that.name()) && Objects.equals(this.objective, that.objective()) && Objects.equals(this.value, that.value());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      result = 31 * result + this.name.hashCode();
      result = 31 * result + this.objective.hashCode();
      return 31 * result + Objects.hashCode(this.value);
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      builder.put("name", this.name);
      builder.put("objective", this.objective);
      builder.put("value", this.value);
   }

   public ScoreComponent.@NonNull Builder toBuilder() {
      return new ScoreComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl extends AbstractComponentBuilder<ScoreComponent, ScoreComponent.Builder> implements ScoreComponent.Builder {
      private @Nullable String name;
      private @Nullable String objective;
      private @Nullable String value;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull ScoreComponent component) {
         super(component);
         this.name = component.name();
         this.objective = component.objective();
         this.value = component.value();
      }

      @Override
      public ScoreComponent.@NonNull Builder name(final @NonNull String name) {
         this.name = name;
         return this;
      }

      @Override
      public ScoreComponent.@NonNull Builder objective(final @NonNull String objective) {
         this.objective = objective;
         return this;
      }

      @Override
      public ScoreComponent.@NonNull Builder value(final @Nullable String value) {
         this.value = value;
         return this;
      }

      public @NonNull ScoreComponent build() {
         if (this.name == null) {
            throw new IllegalStateException("name must be set");
         } else if (this.objective == null) {
            throw new IllegalStateException("objective must be set");
         } else {
            return new ScoreComponentImpl(this.children, this.buildStyle(), this.name, this.objective, this.value);
         }
      }
   }
}

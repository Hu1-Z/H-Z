package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class TranslatableComponentImpl extends AbstractComponent implements TranslatableComponent {
   private final String key;
   private final List<Component> args;

   TranslatableComponentImpl(
      final @NonNull List<Component> children, final @NonNull Style style, final @NonNull String key, final @NonNull Component @NonNull [] args
   ) {
      this(children, style, key, Arrays.asList(args));
   }

   TranslatableComponentImpl(
      final @NonNull List<Component> children, final @NonNull Style style, final @NonNull String key, final @NonNull List<? extends Component> args
   ) {
      super(children, style);
      this.key = key;
      this.args = unmodifiableCopy(args);
   }

   @Override
   public @NonNull String key() {
      return this.key;
   }

   @Override
   public @NonNull TranslatableComponent key(final @NonNull String key) {
      return Objects.equals(this.key, key) ? this : new TranslatableComponentImpl(this.children, this.style, Objects.requireNonNull(key, "key"), this.args);
   }

   @Override
   public @NonNull List<Component> args() {
      return this.args;
   }

   @Override
   public @NonNull TranslatableComponent args(final @NonNull Component @NonNull ... args) {
      return new TranslatableComponentImpl(this.children, this.style, this.key, args);
   }

   @Override
   public @NonNull TranslatableComponent args(final @NonNull List<? extends Component> args) {
      return new TranslatableComponentImpl(this.children, this.style, this.key, args);
   }

   public @NonNull TranslatableComponent children(final @NonNull List<Component> children) {
      return new TranslatableComponentImpl(children, this.style, this.key, this.args);
   }

   public @NonNull TranslatableComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new TranslatableComponentImpl(this.children, style, this.key, this.args);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof TranslatableComponent)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      TranslatableComponent that = (TranslatableComponent)other;
      return Objects.equals(this.key, that.key()) && Objects.equals(this.args, that.args());
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      result = 31 * result + this.key.hashCode();
      return 31 * result + this.args.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      builder.put("key", this.key);
      builder.put("args", this.args);
   }

   public TranslatableComponent.@NonNull Builder toBuilder() {
      return new TranslatableComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl
      extends AbstractComponentBuilder<TranslatableComponent, TranslatableComponent.Builder>
      implements TranslatableComponent.Builder {
      private @Nullable String key;
      private List<? extends Component> args = AbstractComponent.EMPTY_COMPONENT_LIST;

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull TranslatableComponent component) {
         super(component);
         this.key = component.key();
         this.args = component.args();
      }

      @Override
      public TranslatableComponent.@NonNull Builder key(final @NonNull String key) {
         this.key = key;
         return this;
      }

      @Override
      public TranslatableComponent.@NonNull Builder args(final @NonNull ComponentBuilder<?, ?> arg) {
         return this.args(Collections.singletonList(arg.build()));
      }

      @Override
      public TranslatableComponent.@NonNull Builder args(final @NonNull ComponentBuilder<?, ?>... args) {
         return args.length == 0
            ? this.args(AbstractComponent.EMPTY_COMPONENT_LIST)
            : this.args(Stream.of(args).map(ComponentBuilder::build).collect(Collectors.toList()));
      }

      @Override
      public TranslatableComponent.@NonNull Builder args(final @NonNull Component arg) {
         return this.args(Collections.singletonList(arg));
      }

      @Override
      public TranslatableComponent.@NonNull Builder args(final @NonNull Component... args) {
         return args.length == 0 ? this.args(AbstractComponent.EMPTY_COMPONENT_LIST) : this.args(Arrays.asList(args));
      }

      @Override
      public TranslatableComponent.@NonNull Builder args(final @NonNull List<? extends Component> args) {
         this.args = args;
         return this;
      }

      public @NonNull TranslatableComponentImpl build() {
         if (this.key == null) {
            throw new IllegalStateException("key must be set");
         } else {
            return new TranslatableComponentImpl(this.children, this.buildStyle(), this.key, this.args);
         }
      }
   }
}

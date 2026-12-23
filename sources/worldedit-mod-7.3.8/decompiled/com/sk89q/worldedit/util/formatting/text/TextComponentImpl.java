package com.sk89q.worldedit.util.formatting.text;

import com.sk89q.worldedit.util.formatting.text.format.Style;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

final class TextComponentImpl extends AbstractComponent implements TextComponent {
   static final TextComponent EMPTY = createDirect("");
   static final TextComponent NEWLINE = createDirect("\n");
   static final TextComponent SPACE = createDirect(" ");
   private final String content;

   private static @NonNull TextComponent createDirect(final @NonNull String content) {
      return new TextComponentImpl(EMPTY_COMPONENT_LIST, Style.empty(), content);
   }

   TextComponentImpl(final @NonNull List<Component> children, final @NonNull Style style, final @NonNull String content) {
      super(children, style);
      this.content = content;
   }

   @Override
   public @NonNull String content() {
      return this.content;
   }

   @Override
   public @NonNull TextComponent content(final @NonNull String content) {
      return Objects.equals(this.content, content) ? this : new TextComponentImpl(this.children, this.style, Objects.requireNonNull(content, "content"));
   }

   @Override
   public boolean isEmpty() {
      return this == EMPTY;
   }

   public @NonNull TextComponent children(final @NonNull List<Component> children) {
      return new TextComponentImpl(children, this.style, this.content);
   }

   public @NonNull TextComponent style(final @NonNull Style style) {
      return Objects.equals(this.style, style) ? this : new TextComponentImpl(this.children, style, this.content);
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof TextComponentImpl)) {
         return false;
      }

      if (!super.equals(other)) {
         return false;
      }

      TextComponentImpl that = (TextComponentImpl)other;
      return Objects.equals(this.content, that.content);
   }

   @Override
   public int hashCode() {
      int result = super.hashCode();
      return 31 * result + this.content.hashCode();
   }

   @Override
   protected void populateToString(final @NonNull Map<String, Object> builder) {
      builder.put("content", this.content);
   }

   public TextComponent.@NonNull Builder toBuilder() {
      return new TextComponentImpl.BuilderImpl(this);
   }

   static final class BuilderImpl extends AbstractComponentBuilder<TextComponent, TextComponent.Builder> implements TextComponent.Builder {
      private String content = "";

      BuilderImpl() {
      }

      BuilderImpl(final @NonNull TextComponent component) {
         super(component);
         this.content = component.content();
      }

      @Override
      public TextComponent.@NonNull Builder content(final @NonNull String content) {
         this.content = Objects.requireNonNull(content, "content");
         return this;
      }

      public @NonNull TextComponent build() {
         return this.isEmpty() ? TextComponentImpl.EMPTY : new TextComponentImpl(this.children, this.buildStyle(), this.content);
      }

      private boolean isEmpty() {
         return this.content.isEmpty() && this.children.isEmpty() && !this.hasStyle();
      }
   }
}

package com.sk89q.worldedit.util.formatting.text.format;

import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.event.ClickEvent;
import com.sk89q.worldedit.util.formatting.text.event.HoverEvent;
import com.sk89q.worldedit.util.formatting.text.util.ShadyPines;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public final class Style {
   private static final Style EMPTY = new Style(
      null,
      TextDecoration.State.NOT_SET,
      TextDecoration.State.NOT_SET,
      TextDecoration.State.NOT_SET,
      TextDecoration.State.NOT_SET,
      TextDecoration.State.NOT_SET,
      null,
      null,
      null
   );
   private static final TextDecoration[] DECORATIONS = TextDecoration.values();
   private final @Nullable TextColor color;
   private final TextDecoration.State obfuscated;
   private final TextDecoration.State bold;
   private final TextDecoration.State strikethrough;
   private final TextDecoration.State underlined;
   private final TextDecoration.State italic;
   private final @Nullable ClickEvent clickEvent;
   private final @Nullable HoverEvent hoverEvent;
   private final @Nullable String insertion;

   public static Style.@NonNull Builder builder() {
      return new Style.Builder();
   }

   public static @NonNull Style empty() {
      return EMPTY;
   }

   public static @NonNull Style of(final @Nullable TextColor color) {
      return color == null ? empty() : builder().color(color).build();
   }

   public static @NonNull Style of(final @NonNull TextDecoration decoration) {
      return builder().decoration(decoration, true).build();
   }

   public static @NonNull Style of(final TextDecoration @NonNull ... decorations) {
      if (decorations.length == 0) {
         return empty();
      }

      Style.Builder builder = builder();
      decorate(builder, decorations);
      return builder.build();
   }

   public static @NonNull Style of(final @Nullable TextColor color, final TextDecoration @NonNull ... decorations) {
      Style.Builder builder = builder();
      builder.color(color);
      decorate(builder, decorations);
      return builder.build();
   }

   private static void decorate(final Style.Builder builder, final TextDecoration[] decorations) {
      int i = 0;

      for (int length = decorations.length; i < length; i++) {
         TextDecoration decoration = decorations[i];
         builder.decoration(decoration, true);
      }
   }

   public static @NonNull Style of(final @Nullable TextColor color, final Set<TextDecoration> decorations) {
      Style.Builder builder = builder();
      builder.color(color);
      if (!decorations.isEmpty()) {
         for (TextDecoration decoration : decorations) {
            builder.decoration(decoration, true);
         }
      }

      return builder.build();
   }

   public static @NonNull Style make(final @NonNull Consumer<Style.Builder> consumer) {
      Style.Builder builder = builder();
      consumer.accept(builder);
      return builder.build();
   }

   @Deprecated
   public static @NonNull Style of(final @NonNull Consumer<Style.Builder> consumer) {
      return make(consumer);
   }

   private Style(
      final @Nullable TextColor color,
      final TextDecoration.State obfuscated,
      final TextDecoration.State bold,
      final TextDecoration.State strikethrough,
      final TextDecoration.State underlined,
      final TextDecoration.State italic,
      final @Nullable ClickEvent clickEvent,
      final @Nullable HoverEvent hoverEvent,
      final @Nullable String insertion
   ) {
      this.color = color;
      this.obfuscated = obfuscated;
      this.bold = bold;
      this.strikethrough = strikethrough;
      this.underlined = underlined;
      this.italic = italic;
      this.clickEvent = clickEvent;
      this.hoverEvent = hoverEvent;
      this.insertion = insertion;
   }

   public @NonNull Style edit(final @NonNull Consumer<Style.Builder> consumer) {
      return this.edit(consumer, Style.Merge.Strategy.ALWAYS);
   }

   public @NonNull Style edit(final @NonNull Consumer<Style.Builder> consumer, final Style.Merge.@NonNull Strategy strategy) {
      return make(style -> {
         if (strategy == Style.Merge.Strategy.ALWAYS) {
            style.merge(this, strategy);
         }

         consumer.accept(style);
         if (strategy == Style.Merge.Strategy.IF_ABSENT_ON_TARGET) {
            style.merge(this, strategy);
         }
      });
   }

   public @Nullable TextColor color() {
      return this.color;
   }

   public @NonNull Style colorIfAbsent(final @Nullable TextColor color) {
      return this.color == null ? this.color(color) : this;
   }

   public @NonNull Style color(final @Nullable TextColor color) {
      return Objects.equals(this.color, color)
         ? this
         : new Style(color, this.obfuscated, this.bold, this.strikethrough, this.underlined, this.italic, this.clickEvent, this.hoverEvent, this.insertion);
   }

   public boolean hasDecoration(final @NonNull TextDecoration decoration) {
      return this.decoration(decoration) == TextDecoration.State.TRUE;
   }

   public TextDecoration.@NonNull State decoration(final @NonNull TextDecoration decoration) {
      if (decoration == TextDecoration.BOLD) {
         return this.bold;
      } else if (decoration == TextDecoration.ITALIC) {
         return this.italic;
      } else if (decoration == TextDecoration.UNDERLINED) {
         return this.underlined;
      } else if (decoration == TextDecoration.STRIKETHROUGH) {
         return this.strikethrough;
      } else if (decoration == TextDecoration.OBFUSCATED) {
         return this.obfuscated;
      } else {
         throw new IllegalArgumentException(String.format("unknown decoration '%s'", decoration));
      }
   }

   public @NonNull Style decoration(final @NonNull TextDecoration decoration, final boolean flag) {
      return this.decoration(decoration, TextDecoration.State.byBoolean(flag));
   }

   public @NonNull Style decoration(final @NonNull TextDecoration decoration, final TextDecoration.@NonNull State state) {
      Objects.requireNonNull(state, "state");
      if (decoration == TextDecoration.BOLD) {
         return new Style(
            this.color, this.obfuscated, state, this.strikethrough, this.underlined, this.italic, this.clickEvent, this.hoverEvent, this.insertion
         );
      } else if (decoration == TextDecoration.ITALIC) {
         return new Style(this.color, this.obfuscated, this.bold, this.strikethrough, this.underlined, state, this.clickEvent, this.hoverEvent, this.insertion);
      } else if (decoration == TextDecoration.UNDERLINED) {
         return new Style(this.color, this.obfuscated, this.bold, this.strikethrough, state, this.italic, this.clickEvent, this.hoverEvent, this.insertion);
      } else if (decoration == TextDecoration.STRIKETHROUGH) {
         return new Style(this.color, this.obfuscated, this.bold, state, this.underlined, this.italic, this.clickEvent, this.hoverEvent, this.insertion);
      } else if (decoration == TextDecoration.OBFUSCATED) {
         return new Style(this.color, state, this.bold, this.strikethrough, this.underlined, this.italic, this.clickEvent, this.hoverEvent, this.insertion);
      } else {
         throw new IllegalArgumentException(String.format("unknown decoration '%s'", decoration));
      }
   }

   public @NonNull Set<TextDecoration> decorations() {
      return this.decorations(Collections.emptySet());
   }

   public @NonNull Set<TextDecoration> decorations(final @NonNull Set<TextDecoration> defaultValues) {
      Set<TextDecoration> decorations = EnumSet.noneOf(TextDecoration.class);
      int i = 0;

      for (int length = DECORATIONS.length; i < length; i++) {
         TextDecoration decoration = DECORATIONS[i];
         TextDecoration.State value = this.decoration(decoration);
         if (value == TextDecoration.State.TRUE || value == TextDecoration.State.NOT_SET && defaultValues.contains(decoration)) {
            decorations.add(decoration);
         }
      }

      return decorations;
   }

   public @Nullable ClickEvent clickEvent() {
      return this.clickEvent;
   }

   public @NonNull Style clickEvent(final @Nullable ClickEvent event) {
      return new Style(this.color, this.obfuscated, this.bold, this.strikethrough, this.underlined, this.italic, event, this.hoverEvent, this.insertion);
   }

   public @Nullable HoverEvent hoverEvent() {
      return this.hoverEvent;
   }

   public @NonNull Style hoverEvent(final @Nullable HoverEvent event) {
      return new Style(this.color, this.obfuscated, this.bold, this.strikethrough, this.underlined, this.italic, this.clickEvent, event, this.insertion);
   }

   public @Nullable String insertion() {
      return this.insertion;
   }

   public @NonNull Style insertion(final @Nullable String insertion) {
      return Objects.equals(this.insertion, insertion)
         ? this
         : new Style(this.color, this.obfuscated, this.bold, this.strikethrough, this.underlined, this.italic, this.clickEvent, this.hoverEvent, insertion);
   }

   public @NonNull Style merge(final @NonNull Style that) {
      return this.merge(that, Style.Merge.all());
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy) {
      return this.merge(that, strategy, Style.Merge.all());
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.@NonNull Merge merge) {
      return this.merge(that, Collections.singleton(merge));
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy, final Style.@NonNull Merge merge) {
      return this.merge(that, strategy, Collections.singleton(merge));
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.@NonNull Merge @NonNull ... merges) {
      return this.merge(that, Style.Merge.of(merges));
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy, final Style.@NonNull Merge @NonNull ... merges) {
      return this.merge(that, strategy, Style.Merge.of(merges));
   }

   public @NonNull Style merge(final @NonNull Style that, final @NonNull Set<Style.Merge> merges) {
      return this.merge(that, Style.Merge.Strategy.ALWAYS, merges);
   }

   public @NonNull Style merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy, final @NonNull Set<Style.Merge> merges) {
      if (that.isEmpty() || strategy == Style.Merge.Strategy.NEVER || merges.isEmpty()) {
         return this;
      }

      if (this.isEmpty() && Style.Merge.hasAll(merges)) {
         return that;
      }

      Style.Builder builder = this.toBuilder();
      builder.merge(that, strategy, merges);
      return builder.build();
   }

   @Deprecated
   public @NonNull Style mergeColor(final @NonNull Style that) {
      return this.merge(that, Style.Merge.COLOR);
   }

   @Deprecated
   public @NonNull Style mergeDecorations(final @NonNull Style that) {
      return this.merge(that, Style.Merge.DECORATIONS);
   }

   @Deprecated
   public @NonNull Style mergeEvents(final @NonNull Style that) {
      return this.merge(that, Style.Merge.EVENTS);
   }

   public boolean isEmpty() {
      return this == EMPTY;
   }

   public Style.@NonNull Builder toBuilder() {
      return new Style.Builder(this);
   }

   @Override
   public @NonNull String toString() {
      return ShadyPines.toString(this, map -> {
         map.put("color", this.color);
         map.put("obfuscated", this.obfuscated);
         map.put("bold", this.bold);
         map.put("strikethrough", this.strikethrough);
         map.put("underlined", this.underlined);
         map.put("italic", this.italic);
         map.put("clickEvent", this.clickEvent);
         map.put("hoverEvent", this.hoverEvent);
         map.put("insertion", this.insertion);
      });
   }

   @Override
   public boolean equals(final @Nullable Object other) {
      if (this == other) {
         return true;
      }

      if (!(other instanceof Style)) {
         return false;
      }

      Style that = (Style)other;
      return Objects.equals(this.color, that.color)
         && this.obfuscated == that.obfuscated
         && this.bold == that.bold
         && this.strikethrough == that.strikethrough
         && this.underlined == that.underlined
         && this.italic == that.italic
         && Objects.equals(this.clickEvent, that.clickEvent)
         && Objects.equals(this.hoverEvent, that.hoverEvent)
         && Objects.equals(this.insertion, that.insertion);
   }

   @Override
   public int hashCode() {
      int result = Objects.hashCode(this.color);
      result = 31 * result + this.obfuscated.hashCode();
      result = 31 * result + this.bold.hashCode();
      result = 31 * result + this.strikethrough.hashCode();
      result = 31 * result + this.underlined.hashCode();
      result = 31 * result + this.italic.hashCode();
      result = 31 * result + Objects.hashCode(this.clickEvent);
      result = 31 * result + Objects.hashCode(this.hoverEvent);
      return 31 * result + Objects.hashCode(this.insertion);
   }

   public static class Builder {
      private @Nullable TextColor color;
      private TextDecoration.State obfuscated = TextDecoration.State.NOT_SET;
      private TextDecoration.State bold = TextDecoration.State.NOT_SET;
      private TextDecoration.State strikethrough = TextDecoration.State.NOT_SET;
      private TextDecoration.State underlined = TextDecoration.State.NOT_SET;
      private TextDecoration.State italic = TextDecoration.State.NOT_SET;
      private @Nullable ClickEvent clickEvent;
      private @Nullable HoverEvent hoverEvent;
      private @Nullable String insertion;

      protected Builder() {
      }

      protected Builder(final @NonNull Component component) {
         this(component.style());
      }

      protected Builder(final @NonNull Style style) {
         this.color = style.color;
         this.obfuscated = style.obfuscated;
         this.bold = style.bold;
         this.strikethrough = style.strikethrough;
         this.underlined = style.underlined;
         this.italic = style.italic;
         this.clickEvent = style.clickEvent;
         this.hoverEvent = style.hoverEvent;
         this.insertion = style.insertion;
      }

      public Style.@NonNull Builder color(final @Nullable TextColor color) {
         this.color = color;
         return this;
      }

      public Style.@NonNull Builder colorIfAbsent(final @Nullable TextColor color) {
         if (this.color == null) {
            this.color = color;
         }

         return this;
      }

      public Style.@NonNull Builder decoration(final @NonNull TextDecoration decoration, final boolean flag) {
         return this.decoration(decoration, TextDecoration.State.byBoolean(flag));
      }

      public Style.@NonNull Builder decoration(final @NonNull TextDecoration decoration, final TextDecoration.@NonNull State state) {
         Objects.requireNonNull(state, "state");
         if (decoration == TextDecoration.BOLD) {
            this.bold = state;
            return this;
         } else if (decoration == TextDecoration.ITALIC) {
            this.italic = state;
            return this;
         } else if (decoration == TextDecoration.UNDERLINED) {
            this.underlined = state;
            return this;
         } else if (decoration == TextDecoration.STRIKETHROUGH) {
            this.strikethrough = state;
            return this;
         } else if (decoration == TextDecoration.OBFUSCATED) {
            this.obfuscated = state;
            return this;
         } else {
            throw new IllegalArgumentException(String.format("unknown decoration '%s'", decoration));
         }
      }

      public Style.@NonNull Builder clickEvent(final @Nullable ClickEvent event) {
         this.clickEvent = event;
         return this;
      }

      public Style.@NonNull Builder hoverEvent(final @Nullable HoverEvent event) {
         this.hoverEvent = event;
         return this;
      }

      public Style.@NonNull Builder insertion(final @Nullable String insertion) {
         this.insertion = insertion;
         return this;
      }

      public Style.@NonNull Builder merge(final @NonNull Style that) {
         return this.merge(that, Style.Merge.all());
      }

      public Style.@NonNull Builder merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy) {
         return this.merge(that, strategy, Style.Merge.all());
      }

      public Style.@NonNull Builder merge(final @NonNull Style that, final Style.@NonNull Merge @NonNull ... merges) {
         return merges.length == 0 ? this : this.merge(that, Style.Merge.of(merges));
      }

      public Style.@NonNull Builder merge(
         final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy, final Style.@NonNull Merge @NonNull ... merges
      ) {
         return merges.length == 0 ? this : this.merge(that, strategy, Style.Merge.of(merges));
      }

      public Style.@NonNull Builder merge(final @NonNull Style that, final @NonNull Set<Style.Merge> merges) {
         return this.merge(that, Style.Merge.Strategy.ALWAYS, merges);
      }

      public Style.@NonNull Builder merge(final @NonNull Style that, final Style.Merge.@NonNull Strategy strategy, final @NonNull Set<Style.Merge> merges) {
         if (!that.isEmpty() && strategy != Style.Merge.Strategy.NEVER && !merges.isEmpty()) {
            if (merges.contains(Style.Merge.COLOR)) {
               TextColor color = that.color();
               if (color != null && strategy.mergeColor(this, color)) {
                  this.color(color);
               }
            }

            if (merges.contains(Style.Merge.DECORATIONS)) {
               int i = 0;

               for (int length = Style.DECORATIONS.length; i < length; i++) {
                  TextDecoration decoration = Style.DECORATIONS[i];
                  TextDecoration.State state = that.decoration(decoration);
                  if (state != TextDecoration.State.NOT_SET && strategy.mergeDecoration(this, decoration)) {
                     this.decoration(decoration, state);
                  }
               }
            }

            if (merges.contains(Style.Merge.EVENTS)) {
               ClickEvent clickEvent = that.clickEvent();
               if (clickEvent != null && strategy.mergeClickEvent(this, clickEvent)) {
                  this.clickEvent(clickEvent);
               }

               HoverEvent hoverEvent = that.hoverEvent();
               if (hoverEvent != null && strategy.mergeHoverEvent(this, hoverEvent)) {
                  this.hoverEvent(hoverEvent);
               }
            }

            if (merges.contains(Style.Merge.INSERTION)) {
               String insertion = that.insertion();
               if (insertion != null && strategy.mergeInsertion(this, insertion)) {
                  this.insertion(insertion);
               }
            }

            return this;
         } else {
            return this;
         }
      }

      public @NonNull Style build() {
         return this.isEmpty()
            ? Style.EMPTY
            : new Style(
               this.color, this.obfuscated, this.bold, this.strikethrough, this.underlined, this.italic, this.clickEvent, this.hoverEvent, this.insertion
            );
      }

      private boolean isEmpty() {
         return this.color == null
            && this.obfuscated == TextDecoration.State.NOT_SET
            && this.bold == TextDecoration.State.NOT_SET
            && this.strikethrough == TextDecoration.State.NOT_SET
            && this.underlined == TextDecoration.State.NOT_SET
            && this.italic == TextDecoration.State.NOT_SET
            && this.clickEvent == null
            && this.hoverEvent == null
            && this.insertion == null;
      }
   }

   public enum Merge {
      COLOR,
      DECORATIONS,
      EVENTS,
      INSERTION;

      static final Set<Style.Merge> ALL = of(values());
      static final Set<Style.Merge> COLOR_AND_DECORATIONS = of(COLOR, DECORATIONS);

      public static @NonNull Set<Style.Merge> all() {
         return ALL;
      }

      public static @NonNull Set<Style.Merge> colorAndDecorations() {
         return COLOR_AND_DECORATIONS;
      }

      public static @NonNull Set<Style.Merge> of(final Style.Merge @NonNull ... merges) {
         return ShadyPines.enumSet(Style.Merge.class, merges);
      }

      static boolean hasAll(final @NonNull Set<Style.Merge> merges) {
         return merges.size() == ALL.size();
      }

      public enum Strategy {
         ALWAYS {
            @Override
            boolean mergeColor(final Style.@NonNull Builder target, final @Nullable TextColor color) {
               return true;
            }

            @Override
            boolean mergeDecoration(final Style.@NonNull Builder target, final @NonNull TextDecoration decoration) {
               return true;
            }

            @Override
            boolean mergeClickEvent(final Style.@NonNull Builder target, final @Nullable ClickEvent event) {
               return true;
            }

            @Override
            boolean mergeHoverEvent(final Style.@NonNull Builder target, final @Nullable HoverEvent event) {
               return true;
            }

            @Override
            boolean mergeInsertion(final Style.@NonNull Builder target, final @Nullable String insertion) {
               return true;
            }
         },
         NEVER {
            @Override
            boolean mergeColor(final Style.@NonNull Builder target, final @Nullable TextColor color) {
               return false;
            }

            @Override
            boolean mergeDecoration(final Style.@NonNull Builder target, final @NonNull TextDecoration decoration) {
               return false;
            }

            @Override
            boolean mergeClickEvent(final Style.@NonNull Builder target, final @Nullable ClickEvent event) {
               return false;
            }

            @Override
            boolean mergeHoverEvent(final Style.@NonNull Builder target, final @Nullable HoverEvent event) {
               return false;
            }

            @Override
            boolean mergeInsertion(final Style.@NonNull Builder target, final @Nullable String insertion) {
               return false;
            }
         },
         IF_ABSENT_ON_TARGET {
            @Override
            boolean mergeColor(final Style.@NonNull Builder target, final @Nullable TextColor color) {
               return target.color == null;
            }

            @Override
            boolean mergeDecoration(final Style.@NonNull Builder target, final @NonNull TextDecoration decoration) {
               if (decoration == TextDecoration.OBFUSCATED) {
                  return target.obfuscated == TextDecoration.State.NOT_SET;
               } else if (decoration == TextDecoration.BOLD) {
                  return target.bold == TextDecoration.State.NOT_SET;
               } else if (decoration == TextDecoration.STRIKETHROUGH) {
                  return target.strikethrough == TextDecoration.State.NOT_SET;
               } else if (decoration == TextDecoration.UNDERLINED) {
                  return target.underlined == TextDecoration.State.NOT_SET;
               } else if (decoration == TextDecoration.ITALIC) {
                  return target.italic == TextDecoration.State.NOT_SET;
               } else {
                  throw new IllegalArgumentException();
               }
            }

            @Override
            boolean mergeClickEvent(final Style.@NonNull Builder target, final @Nullable ClickEvent event) {
               return target.clickEvent == null;
            }

            @Override
            boolean mergeHoverEvent(final Style.@NonNull Builder target, final @Nullable HoverEvent event) {
               return target.hoverEvent == null;
            }

            @Override
            boolean mergeInsertion(final Style.@NonNull Builder target, final @Nullable String insertion) {
               return target.insertion == null;
            }
         };

         Strategy() {
         }

         abstract boolean mergeColor(final Style.@NonNull Builder target, final @Nullable TextColor color);

         abstract boolean mergeDecoration(final Style.@NonNull Builder target, final @NonNull TextDecoration decoration);

         abstract boolean mergeClickEvent(final Style.@NonNull Builder target, final @Nullable ClickEvent event);

         abstract boolean mergeHoverEvent(final Style.@NonNull Builder target, final @Nullable HoverEvent event);

         abstract boolean mergeInsertion(final Style.@NonNull Builder target, final @Nullable String insertion);
      }
   }
}

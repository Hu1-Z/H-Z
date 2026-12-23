package com.sk89q.worldedit.util.formatting.text.format;

import com.sk89q.worldedit.util.formatting.text.util.NameMap;
import com.sk89q.worldedit.util.formatting.text.util.ShadyPines;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;

public enum TextDecoration implements TextFormat {
   OBFUSCATED("obfuscated"),
   BOLD("bold"),
   STRIKETHROUGH("strikethrough"),
   UNDERLINED("underlined"),
   ITALIC("italic");

   public static final NameMap<TextDecoration> NAMES = NameMap.create(TextDecoration.class, constant -> constant.name);
   private final String name;

   TextDecoration(final String name) {
      this.name = name;
   }

   @Override
   public @NonNull String toString() {
      return this.name;
   }

   @Deprecated
   public static @NonNull Set<TextDecoration> setOf(final @NonNull TextDecoration... decorations) {
      return ShadyPines.enumSet(TextDecoration.class, decorations);
   }

   public enum State {
      NOT_SET {
         @Override
         public String toString() {
            return "null";
         }
      },
      FALSE,
      TRUE;

      State() {
      }

      @Override
      public String toString() {
         return this.name().toLowerCase();
      }

      public static TextDecoration.@NonNull State byBoolean(final boolean flag) {
         return flag ? TRUE : FALSE;
      }

      public static TextDecoration.@NonNull State byBoolean(final @Nullable Boolean flag) {
         return flag == null ? NOT_SET : byBoolean(flag.booleanValue());
      }
   }
}

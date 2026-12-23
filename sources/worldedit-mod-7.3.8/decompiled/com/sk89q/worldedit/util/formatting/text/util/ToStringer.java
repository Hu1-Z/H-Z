package com.sk89q.worldedit.util.formatting.text.util;

import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;

@Deprecated
public interface ToStringer {
   @Deprecated
   static @NonNull String toString(final @NonNull Object object, final @NonNull Map<String, Object> builder) {
      return ShadyPines.toString(object, builder);
   }
}

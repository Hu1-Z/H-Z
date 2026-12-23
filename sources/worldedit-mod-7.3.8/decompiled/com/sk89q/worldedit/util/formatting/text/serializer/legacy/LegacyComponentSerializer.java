package com.sk89q.worldedit.util.formatting.text.serializer.legacy;

import com.sk89q.worldedit.util.formatting.text.Component;
import com.sk89q.worldedit.util.formatting.text.TextComponent;
import com.sk89q.worldedit.util.formatting.text.format.Style;
import com.sk89q.worldedit.util.formatting.text.serializer.ComponentSerializer;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;

public interface LegacyComponentSerializer extends ComponentSerializer<Component, TextComponent, String> {
   @Deprecated
   LegacyComponentSerializer INSTANCE = LegacyComponentSerializerImpl.INSTANCE;
   char CHARACTER = '§';

   static @NonNull LegacyComponentSerializer legacy() {
      return LegacyComponentSerializerImpl.INSTANCE;
   }

   static @NonNull LegacyComponentSerializer legacyLinking() {
      return LinkingLegacyComponentSerializer.NO_STYLE;
   }

   static @NonNull LegacyComponentSerializer legacyLinking(final @NonNull Style style) {
      return new LinkingLegacyComponentSerializer(Objects.requireNonNull(style));
   }

   default @NonNull TextComponent deserialize(final @NonNull String input) {
      return this.deserialize(input, '§');
   }

   @NonNull TextComponent deserialize(final @NonNull String input, final char character);

   default @NonNull String serialize(final @NonNull Component component) {
      return this.serialize(component, '§');
   }

   @NonNull String serialize(final @NonNull Component component, final char character);
}

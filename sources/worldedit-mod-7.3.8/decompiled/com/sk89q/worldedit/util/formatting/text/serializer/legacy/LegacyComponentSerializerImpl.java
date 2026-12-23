package com.sk89q.worldedit.util.formatting.text.serializer.legacy;

import com.sk89q.worldedit.util.formatting.text.TextComponent;
import org.checkerframework.checker.nullness.qual.NonNull;

final class LegacyComponentSerializerImpl extends AbstractLegacyComponentSerializer {
   static final LegacyComponentSerializer INSTANCE = new LegacyComponentSerializerImpl();

   @Override
   protected @NonNull TextComponent finish(final @NonNull TextComponent component) {
      return component;
   }
}

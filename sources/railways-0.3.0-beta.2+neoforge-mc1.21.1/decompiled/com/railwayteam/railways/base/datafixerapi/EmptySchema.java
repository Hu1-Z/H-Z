package com.railwayteam.railways.base.datafixerapi;

import com.mojang.datafixers.DSL.TypeReference;
import com.mojang.datafixers.types.Type;
import com.mojang.datafixers.types.templates.TypeTemplate;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.Range;

public final class EmptySchema extends FirstSchema {
   public EmptySchema(@Range(from = 0L, to = 2147483647L) int versionKey) {
      super(versionKey);
   }

   public void registerType(boolean recursive, TypeReference type, Supplier<TypeTemplate> template) {
      throw new UnsupportedOperationException();
   }

   protected Map<String, Type<?>> buildTypes() {
      return Object2ObjectMaps.emptyMap();
   }
}

package com.railwayteam.railways.base.datafixerapi;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import org.jetbrains.annotations.Range;

public class FirstSchema extends Schema {
   public FirstSchema(@Range(from = 0L, to = 2147483647L) int versionKey) {
      super(versionKey, null);
   }

   public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> entityTypes, Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
   }

   public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
      return Map.of();
   }

   public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
      return Map.of();
   }
}

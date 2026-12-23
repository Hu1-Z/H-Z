package com.railwayteam.railways.base.datafixers;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFix;
import com.mojang.datafixers.TypeRewriteRule;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.serialization.Dynamic;
import java.util.Optional;
import net.minecraft.util.datafix.fixes.References;

public class StreamlinedSmokeStackFacingFix extends DataFix {
   private final String name;

   public StreamlinedSmokeStackFacingFix(Schema outputSchema, String name) {
      super(outputSchema, false);
      this.name = name;
   }

   public TypeRewriteRule makeRule() {
      return this.fixTypeEverywhereTyped(
         this.name + " for block_state", this.getInputSchema().getType(References.BLOCK_STATE), typed -> typed.update(DSL.remainderFinder(), dynamic -> {
            Optional<String> optional = dynamic.get("Name").asString().result();
            if (optional.isPresent() && optional.get().equals("railways:smokestack_streamlined")) {
               Dynamic<?> axis = dynamic.get("Properties").orElseEmptyMap().get("axis").orElseEmptyMap();
               Dynamic<?> properties = dynamic.get("Properties").orElseEmptyMap();
               String axisString = axis.getValue().toString();
               if (axisString.equals("\"z\"")) {
                  properties = properties.set("facing", dynamic.createString("north"));
               } else if (axisString.equals("\"x\"")) {
                  properties = properties.set("facing", dynamic.createString("east"));
               }

               return dynamic.set("Properties", properties);
            } else {
               return dynamic;
            }
         })
      );
   }
}

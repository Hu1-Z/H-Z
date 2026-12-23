package com.moulberry.axiom.blueprint;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.class_2540;

public record ServerBlueprintRegistry(Map<String, RawBlueprint> blueprints) {
   public void writeManifest(class_2540 friendlyByteBuf) {
      for (Entry<String, RawBlueprint> entry : this.blueprints.entrySet()) {
         friendlyByteBuf.method_10814(entry.getKey());
         RawBlueprint.writeHeader(friendlyByteBuf, entry.getValue());
      }

      friendlyByteBuf.method_10814("");
   }

   public static ServerBlueprintRegistry readManifest(class_2540 friendlyByteBuf) {
      Map<String, RawBlueprint> blueprints = new HashMap<>();

      while (true) {
         String path = friendlyByteBuf.method_19772();
         if (path.isEmpty()) {
            return new ServerBlueprintRegistry(blueprints);
         }

         blueprints.put(path, RawBlueprint.readHeader(friendlyByteBuf));
      }
   }
}

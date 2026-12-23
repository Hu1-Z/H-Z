package com.railwayteam.railways.registry;

import com.mojang.datafixers.DataFixerBuilder;
import com.mojang.datafixers.schemas.Schema;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.base.datafixerapi.DataFixesInternals;
import com.railwayteam.railways.base.datafixers.CompatCherryTrackFix;
import com.railwayteam.railways.base.datafixers.LocoMetalSmokeboxFacingFix;
import com.railwayteam.railways.base.datafixers.StreamlinedSmokeStackFacingFix;
import com.railwayteam.railways.base.datafixers.UpsideDownMonoBogeyFix;
import java.util.function.BiFunction;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class CRDataFixers {
   private static final BiFunction<Integer, Schema, Schema> SAME = Schema::new;
   private static final BiFunction<Integer, Schema, Schema> SAME_NAMESPACED = NamespacedSchema::new;

   public static void register() {
      Railways.LOGGER.info("Registering data fixers");
      DataFixerBuilder builder = new DataFixerBuilder(2);
      addFixers(builder);
      DataFixesInternals.get().registerFixer(2, builder.build().fixer());
   }

   private static void addFixers(DataFixerBuilder builder) {
      builder.addSchema(0, DataFixesInternals.BASE_SCHEMA);
      Schema schemaV1 = builder.addSchema(1, SAME_NAMESPACED);
      builder.addFixer(new UpsideDownMonoBogeyFix(schemaV1, "Merge railways:mono_bogey_upside_down into railways:mono_bogey[upside_down=true]"));
      Schema schemaV2 = builder.addSchema(2, SAME_NAMESPACED);
      builder.addFixer(new CompatCherryTrackFix(schemaV2, "Convert Compat Cherry Tracks to Default Cherry Tracks"));
      builder.addFixer(
         new StreamlinedSmokeStackFacingFix(schemaV2, "Convert railways:smokestack_streamlined[axis=\"*\"] to railways:smokestack_streamlined[facing=\"*\"]")
      );
      builder.addFixer(
         new LocoMetalSmokeboxFacingFix(schemaV2, "Convert railways:${*}_locometal_smokebox[axis=\"*\"] to railways:${*}_locometal_smokebox[facing=\"*\"]")
      );
   }
}

package com.railwayteam.railways.compat.tracks.mods;

import com.google.common.collect.ImmutableMap;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.compat.tracks.GenericTrackCompat;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public class TwilightForestTrackCompat extends GenericTrackCompat {
   private static final Map<String, String> slab_map = ImmutableMap.of("minewood", "mining_slab", "transwood", "transformation_slab");
   private static boolean registered = false;

   TwilightForestTrackCompat() {
      super(Mods.TWILIGHTFOREST);
   }

   @Override
   protected ResourceLocation getSlabLocation(String name) {
      return slab_map.containsKey(name) ? this.asResource(slab_map.get(name)) : this.asResource(name.replaceAll("wood", "") + "_slab");
   }

   public static void register() {
      if (registered) {
         Railways.LOGGER.error("Duplicate registration of Twilight Forest track compat");
      } else {
         registered = true;
         Railways.LOGGER.info("Registering tracks for Twilight Forest");
         new TwilightForestTrackCompat().register("canopy", "darkwood", "mangrove", "minewood", "sortingwood", "timewood", "transwood", "twilight_oak");
      }
   }
}

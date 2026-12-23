package com.railwayteam.railways.compat.tracks.mods;

import com.google.common.collect.ImmutableMap;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.compat.tracks.GenericTrackCompat;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

public class QuarkTrackCompat extends GenericTrackCompat {
   private static final Map<String, String> slab_map = ImmutableMap.of(
      "blossom", "blossom_planks_slab", "ancient", "ancient_planks_slab", "azalea", "azalea_planks_slab"
   );
   private static final Map<String, String> lang_map = ImmutableMap.of("blossom", "Trumpet", "ancient", "Ashen");
   private static boolean registered = false;

   QuarkTrackCompat() {
      super(Mods.QUARK);
   }

   @Override
   protected ResourceLocation getSlabLocation(String name) {
      return slab_map.containsKey(name) ? this.asResource(slab_map.get(name)) : super.getSlabLocation(name);
   }

   @Override
   protected String getLang(String name) {
      return lang_map.containsKey(name) ? lang_map.get(name) : super.getLang(name);
   }

   public static void register() {
      if (registered) {
         Railways.LOGGER.error("Duplicate registration of Quark track compat");
      } else {
         registered = true;
         Railways.LOGGER.info("Registering tracks for Quark");
         new QuarkTrackCompat().register("blossom", "ancient", "azalea");
      }
   }
}

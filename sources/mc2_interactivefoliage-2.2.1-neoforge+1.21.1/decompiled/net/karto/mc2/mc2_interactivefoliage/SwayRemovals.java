package net.karto.mc2.mc2_interactivefoliage;

import com.github.razorplay01.sway.api.SwayAPI;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class SwayRemovals {
   private static boolean initialized;
   private static int removed;

   private SwayRemovals() {
   }

   public static void initialize() {
      if (!initialized) {
         initialized = true;
         vanilla();
         ModTemplate.LOGGER.info("Sway removals: {} blocks taken out of Sway", removed);
      }
   }

   private static void vanilla() {
      remove("minecraft:moss_carpet", "minecraft:glow_lichen", "minecraft:spore_blossom");
      remove("minecraft:chorus_flower", "minecraft:chorus_plant", "minecraft:big_dripleaf", "minecraft:big_dripleaf_stem");
   }

   private static void remove(String... ids) {
      for (String id : ids) {
         ResourceLocation key = ResourceLocation.tryParse(id);
         if (key != null) {
            BuiltInRegistries.BLOCK.getOptional(key).ifPresent(block -> {
               if (SwayAPI.isInteractive(block)) {
                  SwayAPI.getRegistry().remove(block);
                  SwayAPI.setBlockPipeline(block, List.of());
                  removed++;
               }
            });
         }
      }
   }
}

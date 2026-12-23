package com.railwayteam.railways.compat.tracks.mods;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.compat.Mods;
import com.railwayteam.railways.compat.tracks.GenericTrackCompat;
import com.railwayteam.railways.mixin.AccessorIngredient$TagValue;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.crafting.Ingredient;

public class TFCTrackCompat extends GenericTrackCompat {
   private static boolean registered = false;

   TFCTrackCompat() {
      super(Mods.TFC);
   }

   @Override
   protected Ingredient getIngredientForRail() {
      return Ingredient.fromValues(
         Stream.of(
            AccessorIngredient$TagValue.railways$create(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "rods/wrought_iron"))),
            AccessorIngredient$TagValue.railways$create(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "rods/zinc")))
         )
      );
   }

   @Override
   protected ResourceLocation getSlabLocation(String name) {
      return this.asResource("wood/planks/" + name + "_slab");
   }

   public static void register() {
      if (registered) {
         Railways.LOGGER.error("Duplicate registration of TerraFirmaCraft track compat");
      } else {
         registered = true;
         Railways.LOGGER.info("Registering tracks for TerraFirmaCraft");
         new TFCTrackCompat()
            .register(
               "acacia",
               "ash",
               "aspen",
               "birch",
               "blackwood",
               "chestnut",
               "douglas_fir",
               "hickory",
               "kapok",
               "mangrove",
               "maple",
               "oak",
               "palm",
               "pine",
               "rosewood",
               "sequoia",
               "spruce",
               "sycamore",
               "white_cedar",
               "willow"
            );
      }
   }
}

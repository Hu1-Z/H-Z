package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.railwayteam.railways.Railways;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.TrackMaterial;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = TrackMaterial.class, remap = false)
public class MixinTrackMaterial {
   @ModifyExpressionValue(
      method = "deserialize",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;tryParse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;")
   )
   private static ResourceLocation railways$updateCherryCompatTracks(ResourceLocation original) {
      return switch (original.toString()) {
         case "biomesoplenty:cherry", "byg:cherry", "blue_skies:cherry" -> CRTrackMaterials.CHERRY.id;
         case "biomesoplenty:cherry_wide", "byg:cherry_wide", "blue_skies:cherry_wide" -> CRTrackMaterials.getWide(CRTrackMaterials.CHERRY).id;
         case "biomesoplenty:cherry_narrow", "byg:cherry_narrow", "blue_skies:cherry_narrow" -> CRTrackMaterials.getNarrow(CRTrackMaterials.CHERRY).id;
         default -> original;
      };
   }

   @ModifyExpressionValue(
      method = "deserialize",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/resources/ResourceLocation;tryParse(Ljava/lang/String;)Lnet/minecraft/resources/ResourceLocation;",
         remap = true
      )
   )
   private static ResourceLocation railways$deserializeLegacyTracks(ResourceLocation original) {
      if (original.getNamespace().equals("minecraft")) {
         ResourceLocation alternate = Railways.asResource(original.getPath());
         if (TrackMaterial.ALL.containsKey(alternate)) {
            return alternate;
         }
      }

      return original;
   }
}

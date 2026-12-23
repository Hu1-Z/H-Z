package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.BezierConnection;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@OnlyIn(Dist.CLIENT)
@Mixin(targets = "com.simibubi.create.content.trains.track.BezierConnection$SegmentAngles", remap = false)
public class MixinBezierConnection$SegmentAngles {
   private static final double RAIL_OFFSET_STANDARD = 0.965F;
   private static final double RAIL_OFFSET_WIDE_ADD = 0.5;
   private static final double RAIL_OFFSET_NARROW_SUB = 0.4375;

   @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;scale(D)Lnet/minecraft/world/phys/Vec3;"), index = 0)
   private double railways$adjustRailOffset(double scale, @Local(argsOnly = true) BezierConnection bc) {
      if (Math.abs(scale - 0.965F) > 1.0E-6) {
         return scale;
      } else {
         TrackMaterial material = bc.getMaterial();
         TrackType trackType = material.trackType;
         if (trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
            return scale + 0.5;
         } else {
            return (trackType == CRTrackMaterials.CRTrackType.NARROW_GAUGE || trackType == CRTrackMaterials.CRTrackType.UNIVERSAL)
                  && material != CRTrackMaterials.PHANTOM
               ? scale - 0.4375
               : scale;
         }
      }
   }
}

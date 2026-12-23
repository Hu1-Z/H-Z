package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.content.trains.track.TrackMaterial;
import com.simibubi.create.content.trains.track.TrackPlacement;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@OnlyIn(Dist.CLIENT)
@Mixin(value = TrackPlacement.class, remap = false)
public class MixinTrackPlacementClient {
   private static final double RAIL_OFFSET_STANDARD = 0.9375;
   private static final double RAIL_OFFSET_WIDE_ADD = 0.5;
   private static final double RAIL_OFFSET_NARROW_SUB = 0.4375;

   @ModifyArg(method = "clientTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;scale(D)Lnet/minecraft/world/phys/Vec3;"), index = 0)
   private static double railways$adjustPlacementOverlayRailOffset(double scale) {
      if (Math.abs(scale - 0.9375) > 1.0E-6) {
         return scale;
      } else {
         Minecraft mc = Minecraft.getInstance();
         Player player = mc.player;
         if (player == null) {
            return scale;
         } else {
            TrackMaterial material = TrackMaterial.fromItem(player.getMainHandItem().getItem());
            if (material == null) {
               return scale;
            } else {
               TrackType trackType = material.trackType;
               if (trackType == CRTrackMaterials.CRTrackType.WIDE_GAUGE) {
                  return scale + 0.5;
               } else {
                  return trackType != CRTrackMaterials.CRTrackType.NARROW_GAUGE && trackType != CRTrackMaterials.CRTrackType.UNIVERSAL ? scale : scale - 0.4375;
               }
            }
         }
      }
   }
}

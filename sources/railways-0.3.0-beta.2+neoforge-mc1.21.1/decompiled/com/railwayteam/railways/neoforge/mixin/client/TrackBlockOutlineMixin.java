package com.railwayteam.railways.neoforge.mixin.client;

import com.railwayteam.railways.content.custom_tracks.monorail.CustomTrackBlockOutline;
import com.simibubi.create.content.trains.track.TrackBlockOutline;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrackBlockOutline.class)
public class TrackBlockOutlineMixin {
   @Inject(method = "drawCustomBlockSelection", at = @At("HEAD"), cancellable = true, remap = false)
   private static void railways$cancel(Block event, CallbackInfo ci) {
      if (CustomTrackBlockOutline.skipCustomRendering()) {
         ci.cancel();
      }
   }
}

package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.client.BlueprintPreviewCache;
import noppes.npcs.blocks.tiles.TileBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TileBuilder.class, remap = false)
public abstract class MixinTileBuilderPreviewInvalidation {
   @Inject(method = "setDrawSchematic", at = @At("RETURN"))
   private void cnpcplus$changed(CallbackInfo ci) {
      BlueprintPreviewCache.changed();
   }
}

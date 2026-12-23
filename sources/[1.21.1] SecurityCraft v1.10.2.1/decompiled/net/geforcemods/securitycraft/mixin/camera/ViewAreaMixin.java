package net.geforcemods.securitycraft.mixin.camera;

import net.geforcemods.securitycraft.entity.camera.CameraViewAreaExtension;
import net.minecraft.client.renderer.ViewArea;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ViewArea.class)
public class ViewAreaMixin {
   @Inject(method = "setDirty", at = @At("HEAD"))
   private void securitycraft$onSetChunkDirty(int cx, int cy, int cz, boolean reRenderOnMainThread, CallbackInfo ci) {
      CameraViewAreaExtension.setDirty(cx, cy, cz, reRenderOnMainThread);
   }
}

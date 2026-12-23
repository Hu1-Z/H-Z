package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.tacz.guns.client.model.bedrock.BedrockCubePerFace;
import com.tacz.guns.client.model.bedrock.BedrockPolygon;
import net.minecraft.class_4588;
import net.minecraft.class_4587.class_4665;
import org.admany.taczt.platform.fabric.v21.client.BedrockCubeCompiler;
import org.admany.taczt.platform.fabric.v21.client.gpu.GunMesh;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BedrockCubePerFace.class, remap = false)
public abstract class BedrockCubePerFaceMixin {
   @Shadow
   @Final
   private BedrockPolygon[] polygons;
   @Unique
   private BedrockCubeCompiler.CompiledGeometry taczt$geometry;

   @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
   private void taczt$compileGeometry(
      class_4665 pose, class_4588 consumer, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo ci
   ) {
      if (!(consumer instanceof GunMesh.Collector)) {
         if (BedrockCubeCompiler.mode() != BedrockCubeCompiler.Mode.VANILLA) {
            BedrockCubeCompiler.CompiledGeometry geometry = this.taczt$geometry;
            if (geometry == null) {
               geometry = BedrockCubeCompiler.prepare(this.polygons);
               this.taczt$geometry = geometry;
            }

            if (BedrockCubeCompiler.culled(geometry, pose)) {
               ci.cancel();
            } else if (BedrockCubeCompiler.tryPacked(geometry, pose, consumer, light, overlay, red, green, blue, alpha)) {
               ci.cancel();
            } else if (BedrockCubeCompiler.omitsEmptyFaces(geometry, this.polygons)) {
               BedrockCubeCompiler.compile(geometry, pose, consumer, light, overlay, red, green, blue, alpha);
               ci.cancel();
            }
         }
      }
   }
}

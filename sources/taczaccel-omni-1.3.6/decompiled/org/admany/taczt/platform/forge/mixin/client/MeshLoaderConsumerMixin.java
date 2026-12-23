package org.admany.taczt.platform.forge.mixin.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import org.admany.taczt.platform.forge.client.MeshVertexEmitter;
import org.admany.taczt.platform.forge.client.gpu.GpuGunRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.example.taczmeshloader.core.PolyMesh", remap = false)
public abstract class MeshLoaderConsumerMixin {
   @Shadow
   @Final
   private float[] bakedX;
   @Shadow
   @Final
   private float[] bakedY;
   @Shadow
   @Final
   private float[] bakedZ;
   @Shadow
   @Final
   private float[] bakedNX;
   @Shadow
   @Final
   private float[] bakedNY;
   @Shadow
   @Final
   private float[] bakedNZ;
   @Shadow
   @Final
   private float[] bakedU;
   @Shadow
   @Final
   private float[] bakedV;
   @Shadow
   @Final
   private int vertexCount;

   @Inject(method = "compileConsumer", at = @At("HEAD"), cancellable = true)
   private void taczt$emitMesh(Pose pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a, CallbackInfo ci) {
      if (!GpuGunRenderer.useNativeMeshLoaderPath()) {
         MeshVertexEmitter.emit(
            pose,
            consumer,
            this.vertexCount,
            this.bakedX,
            this.bakedY,
            this.bakedZ,
            this.bakedNX,
            this.bakedNY,
            this.bakedNZ,
            this.bakedU,
            this.bakedV,
            light,
            overlay,
            r,
            g,
            b,
            a
         );
         ci.cancel();
      }
   }
}

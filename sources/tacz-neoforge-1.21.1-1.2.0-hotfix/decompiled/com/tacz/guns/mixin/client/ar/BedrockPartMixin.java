package com.tacz.guns.mixin.client.ar;

import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.IAcceleratedVertexConsumer;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.IBufferGraph;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.builders.VertexConsumerExtension;
import com.github.argon4w.acceleratedrendering.core.buffers.accelerated.renderers.IAcceleratedRenderer;
import com.github.argon4w.acceleratedrendering.core.meshes.IMesh;
import com.github.argon4w.acceleratedrendering.core.meshes.collectors.CulledMeshCollector;
import com.github.argon4w.acceleratedrendering.features.entities.AcceleratedEntityRenderingFeature;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.tacz.guns.client.model.bedrock.BedrockCube;
import com.tacz.guns.client.model.bedrock.BedrockPart;
import com.tacz.guns.client.model.bedrock.UnshadedVertexConsumer;
import com.tacz.guns.compat.ar.ARCompat;
import com.tacz.guns.compat.ar.BedrockPartLightingMode;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectList;
import it.unimi.dsi.fastutil.objects.ObjectListIterator;
import java.util.Map;
import net.minecraft.util.FastColor.ARGB32;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BedrockPart.class)
public class BedrockPartMixin implements IAcceleratedRenderer<BedrockPartLightingMode> {
   @Unique
   private static final Pose POSE = new PoseStack().last();
   @Unique
   private final Map<IBufferGraph, IMesh> meshes = new Object2ObjectOpenHashMap();
   @Unique
   private final Map<IBufferGraph, IMesh> unshadedMeshes = new Object2ObjectOpenHashMap();
   @Shadow(remap = false)
   @Final
   public ObjectList<BedrockCube> cubes;

   @Inject(method = "compile", at = @At("HEAD"), cancellable = true, remap = false)
   public void compileFast(Pose pose, VertexConsumer consumer, int texU, int texV, float red, float green, float blue, float alpha, CallbackInfo ci) {
      if (!this.cubes.isEmpty() && ARCompat.shouldAccelerate()) {
         BedrockPartLightingMode lightingMode = BedrockPartLightingMode.SHADED;
         VertexConsumer acceleratedConsumer = consumer;
         Matrix3f normalMatrix = pose.normal();
         if (consumer instanceof UnshadedVertexConsumer unshadedConsumer) {
            lightingMode = BedrockPartLightingMode.UNSHADED;
            acceleratedConsumer = unshadedConsumer.getDelegate();
            normalMatrix = unshadedConsumer.createNormalMatrix();
         }

         if (acceleratedConsumer instanceof IAcceleratedVertexConsumer extension && extension.isAccelerated()) {
            ci.cancel();
            int color = ARGB32.color((int)(alpha * 255.0F), (int)(red * 255.0F), (int)(green * 255.0F), (int)(blue * 255.0F));
            extension.doRender(this, lightingMode, pose.pose(), normalMatrix, texU, texV, color);
         }
      }
   }

   @Unique
   public void render(VertexConsumer consumer, BedrockPartLightingMode lightingMode, Matrix4f transform, Matrix3f normal, int light, int overlay, int color) {
      IAcceleratedVertexConsumer extension = VertexConsumerExtension.getAccelerated(consumer);
      Map<IBufferGraph, IMesh> meshCache = lightingMode == BedrockPartLightingMode.UNSHADED ? this.unshadedMeshes : this.meshes;
      IMesh mesh = meshCache.get(extension);
      extension.beginTransform(transform, normal);
      if (mesh != null) {
         mesh.write(extension, color, light, overlay);
         extension.endTransform();
      } else {
         CulledMeshCollector culledMeshCollector = new CulledMeshCollector(extension);
         VertexConsumer meshBuilder = extension.decorate(culledMeshCollector);
         if (lightingMode == BedrockPartLightingMode.UNSHADED) {
            meshBuilder = UnshadedVertexConsumer.wrapFixedNormal(meshBuilder);
         }

         ObjectListIterator var13 = this.cubes.iterator();

         while (var13.hasNext()) {
            BedrockCube cube = (BedrockCube)var13.next();
            cube.compile(POSE, meshBuilder, 0, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
         }

         culledMeshCollector.flush();
         mesh = AcceleratedEntityRenderingFeature.getMeshType().getBuilder().build(culledMeshCollector);
         meshCache.put(extension, mesh);
         mesh.write(extension, color, light, overlay);
         extension.endTransform();
      }
   }
}

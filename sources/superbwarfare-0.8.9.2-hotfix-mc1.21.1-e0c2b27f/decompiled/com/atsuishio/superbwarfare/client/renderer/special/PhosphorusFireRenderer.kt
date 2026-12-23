package com.atsuishio.superbwarfare.client.renderer.special

import com.atsuishio.superbwarfare.capability.living.PhosphorusFireCapability
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import net.minecraft.client.model.EntityModel
import net.minecraft.client.renderer.Sheets
import net.minecraft.client.renderer.texture.TextureAtlas
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.Material
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.LivingEntity
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RenderLivingEvent.Pre
import org.joml.Quaternionf

@EventBusSubscriber([Dist.CLIENT])
public object PhosphorusFireRenderer {
   @SubscribeEvent
   public fun onRenderCurseFlame(event: Pre<LivingEntity, out EntityModel<LivingEntity>>) {
      val entity: LivingEntity = event.getEntity()
      val var10000: PhosphorusFireCapability.Companion = PhosphorusFireCapability.Companion
      if (var10000.of(entity).isOnFire) {
         val stack: PoseStack = event.getPoseStack()
         val sprite1: TextureAtlasSprite = Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/soul_fire_0")).sprite()
         val sprite2: TextureAtlasSprite = Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.withDefaultNamespace("block/soul_fire_1")).sprite()
         stack.pushPose()
         val size: Float = entity.getBbWidth() * 1.6F
         stack.scale(size, size, size)
         var hwRatio: Float = entity.getBbHeight() / size
         var xOffset: Float = 0.5F
         var yOffset: Float = 0.0F
         var zOffset: Float = 0.0F
         val camera: Quaternionf = mc.getEntityRenderDispatcher().cameraOrientation()
         stack.mulPose(Quaternionf(0.0F, camera.y, 0.0F, camera.w))
         stack.translate(0.0F, 0.0F, 0.3F - (float)((int)hwRatio) * 0.02F)
         var i: Int = 0
         val vertexConsumer: VertexConsumer = event.getMultiBufferSource().getBuffer(Sheets.cutoutBlockSheet())
         val pose: Pose = stack.last()

         while (hwRatio > 0.0F) {
            val sprite: TextureAtlasSprite = if (i % 2 == 0) sprite1 else sprite2
            var u0: Float = (if (i % 2 == 0) sprite1 else sprite2).getU0()
            val v0: Float = (if (i % 2 == 0) sprite1 else sprite2).getV0()
            var u1: Float = sprite.getU1()
            val v1: Float = sprite.getV1()
            if (i / 2 % 2 == 0) {
               val temp: Float = u1
               u1 = u0
               u0 = temp
            }

            this.fireVertex(pose, vertexConsumer, -xOffset - 0.0F, 0.0F - yOffset, zOffset, u1, v1)
            this.fireVertex(pose, vertexConsumer, xOffset - 0.0F, 0.0F - yOffset, zOffset, u0, v1)
            this.fireVertex(pose, vertexConsumer, xOffset - 0.0F, 1.4F - yOffset, zOffset, u0, v0)
            this.fireVertex(pose, vertexConsumer, -xOffset - 0.0F, 1.4F - yOffset, zOffset, u1, v0)
            hwRatio -= 0.45F
            xOffset *= 0.9F
            yOffset -= 0.45F
            zOffset -= 0.03F
            i++
         }

         stack.popPose()
      }
   }

   private fun fireVertex(pMatrixEntry: Pose, pBuffer: VertexConsumer, pX: Float, pY: Float, pZ: Float, pTexU: Float, pTexV: Float) {
      pBuffer.addVertex(pMatrixEntry, pX, pY, pZ)
         .setColor(150, 150, 255, 255)
         .setUv(pTexU, pTexV)
         .setUv1(0, 10)
         .setLight(240)
         .setNormal(pMatrixEntry, 0.0F, 1.0F, 0.0F)
      }
}

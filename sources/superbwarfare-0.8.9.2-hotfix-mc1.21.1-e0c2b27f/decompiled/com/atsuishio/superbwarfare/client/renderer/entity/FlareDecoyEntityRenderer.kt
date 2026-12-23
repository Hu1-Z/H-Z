package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.projectile.FlareDecoyEntity
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation

@SourceDebugExtension(["SMAP\nFlareDecoyEntityRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 FlareDecoyEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/FlareDecoyEntityRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,67:1\n1563#2:68\n1634#2,3:69\n*S KotlinDebug\n*F\n+ 1 FlareDecoyEntityRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/FlareDecoyEntityRenderer\n*L\n64#1:68\n64#1:69,3\n*E\n"])
public class FlareDecoyEntityRenderer(pContext: Context) : EntityRenderer(pContext) {
   protected open fun getBlockLightLevel(pEntity: FlareDecoyEntity, pPos: BlockPos): Int {
      return 15
   }

   public open fun render(
      pEntity: FlareDecoyEntity,
      pEntityYaw: Float,
      pPartialTicks: Float,
      pMatrixStack: PoseStack,
      pBuffer: MultiBufferSource,
      pPackedLight: Int
   ) {
      pMatrixStack.pushPose()
      pMatrixStack.mulPose(this.entityRenderDispatcher.cameraOrientation())
      pMatrixStack.mulPose(Axis.YP.rotationDegrees(180.0F))
      val lastPose: Pose = pMatrixStack.last()
      val consumer: VertexConsumer = pBuffer.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(pEntity)))
      val var10000: FlareDecoyEntityRenderer.Companion = Companion
      var10000.vertex(consumer, lastPose, pPackedLight, -0.75F, -0.75F, 0, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 0.75F, -0.75F, 1, 1)
      Companion.vertex(consumer, lastPose, pPackedLight, 0.75F, 0.75F, 1, 0)
      Companion.vertex(consumer, lastPose, pPackedLight, -0.75F, 0.75F, 0, 0)
      pMatrixStack.popPose()
      super.render(pEntity, pEntityYaw, pPartialTicks, pMatrixStack, pBuffer, pPackedLight)
   }

   public open fun getTextureLocation(entity: FlareDecoyEntity): ResourceLocation {
      return TEXTURES.get(entity.tickCount % 8)
   }

   @JvmStatic
   fun {
      val `$this$map$iv`: java.lang.Iterable = IntRange(0, 7) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var5: java.util.Iterator = `$this$map$iv`.iterator()

      while (var5.hasNext()) {
         `destination$iv$iv`.add(Mod.Companion.loc("textures/particle/fire_star_${(var5 as IntIterator).nextInt()}.png"))
      }

      TEXTURES = ArrayList<>(`destination$iv$iv`)
   }

   public companion object {
      public final val TEXTURES: List<ResourceLocation>

      private fun vertex(pConsumer: VertexConsumer, pPose: Pose, pLightmapUV: Int, pX: Float, pY: Float, pU: Int, pV: Int) {
         pConsumer.addVertex(pPose, pX - 0.5F, pY - 0.25F, 0.0F)
            .setColor(255, 255, 255, 255)
            .setUv((float)pU, (float)pV)
            .setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(pLightmapUV)
            .setNormal(pPose, 0.0F, 1.0F, 0.0F)
         }
   }
}

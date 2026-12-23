package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.animation.entity.DPSGeneratorAnimationInstance
import com.atsuishio.superbwarfare.entity.living.DPSGeneratorEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.maydaymemory.mae.basic.ArrayPoseBuilder
import com.maydaymemory.mae.basic.BoneTransformFactory
import com.maydaymemory.mae.basic.PoseBuilder
import com.maydaymemory.mae.basic.ZYXBoneTransformFactory
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.maydaymemory.mae.blend.SimpleEulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.math.Axis
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation

@SourceDebugExtension(["SMAP\nDPSGeneratorRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DPSGeneratorRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/DPSGeneratorRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,81:1\n1563#2:82\n1634#2,3:83\n*S KotlinDebug\n*F\n+ 1 DPSGeneratorRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/DPSGeneratorRenderer\n*L\n76#1:82\n76#1:83,3\n*E\n"])
public class DPSGeneratorRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   public open fun getTextureLocation(pEntity: DPSGeneratorEntity): ResourceLocation {
      val var10000: Any = TEXTURES.get(RangesKt.coerceIn(pEntity.generatorLevel, 0, 7))
      return var10000 as ResourceLocation
   }

   public open fun render(entity: DPSGeneratorEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: DPSGeneratorAnimationInstance = entity.animationInstance
      if (var10000 != null) {
         val var13: BakedModelInstance = entity.modelInstance
         if (var13 != null) {
            poseStack.pushPose()
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
            poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getViewYRot(partialTick)))
            val vertexConsumer: VertexConsumer = buffer.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entity)))
            var10000.context.setPartialTick(partialTick)
            var10000.tick()
            var13.applyPose(BLENDER.blend(var13.getBindPose(), var10000.getPose()))
            var13.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.pack(0.0F, entity.hurtTime > 0 || entity.deathTime > 0))
            poseStack.pushPose()
            var13.renderSingleBonePass(
               poseStack,
               var13.getIndex("move_ba"),
               buffer.getBuffer(RenderType.eyes(TEXTURE_E)),
               packedLight,
               OverlayTexture.NO_OVERLAY,
               1.0F,
               1.0F,
               1.0F,
               1.0F,
               true,
               false
            )
            poseStack.popPose()
            poseStack.popPose()
         }
      }
   }

   @JvmStatic
   fun {
      val `$this$map$iv`: java.lang.Iterable = IntRange(0, 7) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var5: java.util.Iterator = `$this$map$iv`.iterator()

      while (var5.hasNext()) {
         `destination$iv$iv`.add(Mod.Companion.loc("textures/bedrock/entity/dps_generator_tier_${(var5 as IntIterator).nextInt()}.png"))
      }

      TEXTURES = ArrayList<>(`destination$iv$iv`)
      TEXTURE_E = Mod.Companion.loc("textures/bedrock/entity/dps_generator_e.png")
      BLENDER = SimpleEulerAdditiveBlender(ZYXBoneTransformFactory() as BoneTransformFactory, { 
         ArrayPoseBuilder() as PoseBuilder
      }) as EulerAdditiveBlender
   }

   public companion object {
      public final val TEXTURES: ArrayList<ResourceLocation>
      public final val TEXTURE_E: ResourceLocation
      public final val BLENDER: EulerAdditiveBlender
   }
}

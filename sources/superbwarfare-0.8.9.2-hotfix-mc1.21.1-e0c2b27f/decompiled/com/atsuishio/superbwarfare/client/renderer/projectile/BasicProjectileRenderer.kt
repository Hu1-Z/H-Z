package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.client.animation.entity.BasicProjectileAnimationInstance
import com.atsuishio.superbwarfare.entity.projectile.BasicGeoProjectileEntity
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionfc

public open class BasicProjectileRenderer<T extends Entity & BasicGeoProjectileEntity>(manager: Context) : EntityRenderer(manager) {
   public open fun getTextureLocation(entity: Any): ResourceLocation {
      val var10000: java.lang.String = entity.getType().getDescriptionId()
      val var2: java.util.List = StringsKt.split$default(var10000, arrayOf("."), false, 0, 6, null)
      val var7: ResourceLocation = ResourceLocation.fromNamespaceAndPath(
         var2.get(1) as java.lang.String, "textures/bedrock/projectile/${var2.get(2) as java.lang.String}.png"
      )
      return var7
   }

   protected open fun shouldShowName(pEntity: Any): Boolean {
      return false
   }

   public open fun shouldRender(pLivingEntity: Any, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      return true
   }

   public open fun render(entity: Any, yaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      if (entity is FastThrowableProjectile) {
         if ((entity as FastThrowableProjectile).syncedTick <= (entity as BasicGeoProjectileEntity).getHiddenTicks()) {
            return
         }
      } else if (entity.tickCount <= (entity as BasicGeoProjectileEntity).getHiddenTicks()) {
         return
      }

      val var10000: BakedModelInstance = (entity as BasicGeoProjectileEntity).getModelInstance()
      if (var10000 != null) {
         poseStack.pushPose()
         poseStack.translate(0.0F, entity.getBbHeight() / (float)2, 0.0F)
         var var10001: Axis = Axis.YP
         var var10002: Vec3 = entity.getLookAngle()
         poseStack.mulPose(var10001.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(var10002)))
         var10001 = Axis.XP
         var10002 = entity.getLookAngle()
         poseStack.mulPose(var10001.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(var10002)) + 180.0F))
         poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F))
         if ((entity as BasicGeoProjectileEntity).getAnimationInstance() != null) {
            val var13: BasicProjectileAnimationInstance = (entity as BasicGeoProjectileEntity).getAnimationInstance()
            var13.context.setPartialTick(partialTick)
            var13.tick()
            var10000.applyPose(BLENDER.blend(var10000.getBindPose(), var13.getPose()))
         }

         val var12: BoneState = var10000.getBone("flare")
         val flag: Boolean = var12 != null
         if (var12 != null) {
            var12.visible = false
         }

         var10000.renderToBuffer(
            poseStack,
            buffer,
            RenderType.entityCutout(this.getTextureLocation((T)entity)),
            BedrockModelRenderTypes.polyMeshCutout(this.getTextureLocation((T)entity)),
            packedLight,
            OverlayTexture.NO_OVERLAY
         )
         if ((entity as BasicGeoProjectileEntity).getEmissiveTexture() != null) {
            var10000.renderToBuffer(
               poseStack,
               buffer,
               RenderType.entityCutout(this.getTextureLocation((T)entity)),
               BedrockModelRenderTypes.polyMeshCutout(this.getTextureLocation((T)entity)),
               packedLight,
               OverlayTexture.NO_OVERLAY
            )
         }

         if (flag
            && (
               if (entity is FastThrowableProjectile)
                  (entity as FastThrowableProjectile).syncedTick > (entity as BasicGeoProjectileEntity).getFlareHiddenTicks()
                  else
                  entity.tickCount > (entity as BasicGeoProjectileEntity).getFlareHiddenTicks()
            )) {
            var12.visible = true
            var12.rotation.mul(Axis.ZP.rotationDegrees(2.5F * ((float)Math.random() - 0.5F)) as Quaternionfc)
            var12.xScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
            var12.yScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
            var12.zScale = (float)((2 * Math.random() - 1) * 0.4F + 1.6)
            var10000.renderSingleBonePass(
               poseStack,
               var10000.getIndex("flare"),
               buffer.getBuffer(RenderType.eyes(FLARE_TEXTURE)),
               packedLight,
               OverlayTexture.NO_OVERLAY,
               1.0F,
               1.0F,
               1.0F,
               1.0F,
               true,
               false
            )
         }

         poseStack.popPose()
      }
   }

   public companion object {
      public final val BLENDER: EulerAdditiveBlender
      public final val FLARE_TEXTURE: ResourceLocation
   }
}

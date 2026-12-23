package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.ClientRenderHandler
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.math.Axis
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.core.BlockPos
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.projectile.Projectile
import net.minecraft.world.phys.Vec3

public class SmallCannonShellEntityRenderer(manager: Context) : EntityRenderer(manager) {
   public open fun getTextureLocation(pEntity: SmallCannonShellEntity): ResourceLocation {
      return Mod.Companion.loc("textures/entity/empty.png")
   }

   public open fun shouldRender(pLivingEntity: SmallCannonShellEntity, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      return true
   }

   public open fun render(
      entity: SmallCannonShellEntity,
      entityYaw: Float,
      partialTick: Float,
      poseStack: PoseStack,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      val var10000: BakedModelInstance = entity.modelInstance
      if (var10000 != null) {
         val var16: LocalPlayer = localPlayer
         if (var16 != null) {
            val var17: Vec3 = var16.getEyePosition()
            if (var17 != null) {
               poseStack.pushPose()
               ClientRenderHandler.transformVirtualRenderPosition(poseStack, entity as Projectile, partialTick)
               val distance: Double = entity.getPosition(partialTick).distanceTo(var17)
               val length: Double = 0.7 * entity.getDeltaMovement().length() * Mth.clamp(0.75 * (double)entity.tickCount, 0.0, 1.0)
               var var10001: Axis = Axis.YP
               var var10002: Vec3 = entity.getDeltaMovement()
               poseStack.mulPose(var10001.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(var10002)))
               var10001 = Axis.XP
               var10002 = entity.getDeltaMovement()
               poseStack.mulPose(var10001.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(var10002))))
               poseStack.scale(0.3F, 0.3F, (float)length)
               if (entity.tickCount >= 5 || distance > 5.0) {
                  var10000.renderToBuffer(
                     poseStack,
                     buffer.getBuffer(RenderType.energySwirl(TEXTURE, 15.0F, 15.0F)),
                     packedLight,
                     OverlayTexture.NO_OVERLAY,
                     1.0F,
                     0.87058824F,
                     0.15294118F,
                     1.0F
                  )
               }

               poseStack.popPose()
               return
            }
         }
      }
   }

   protected open fun getBlockLightLevel(pEntity: SmallCannonShellEntity, pPos: BlockPos): Int {
      return 15
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

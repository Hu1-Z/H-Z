package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.client.ClientRenderHandler
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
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
import net.minecraft.world.phys.Vec3

public class ProjectileEntityRenderer(manager: Context) : EntityRenderer(manager) {
   public open fun getTextureLocation(pEntity: ProjectileEntity): ResourceLocation {
      return Mod.Companion.loc("textures/entity/empty.png")
   }

   public open fun shouldRender(pLivingEntity: ProjectileEntity, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      return true
   }

   public open fun render(entity: ProjectileEntity, entityYaw: Float, partialTick: Float, poseStack: PoseStack, buffer: MultiBufferSource, packedLight: Int) {
      val var10000: BakedModelInstance = entity.modelInstance
      if (var10000 != null) {
         val var16: LocalPlayer = localPlayer
         if (var16 != null) {
            val var17: Vec3 = var16.getEyePosition()
            if (var17 != null) {
               poseStack.pushPose()
               ClientRenderHandler.transformVirtualRenderPosition(poseStack, entity, partialTick)
               val distance: Double = entity.getPosition(partialTick).distanceTo(var17)
               val length: Double = 0.7 * entity.getDeltaMovement().length()
               var var10001: Axis = Axis.YP
               var var10002: Vec3 = entity.getDeltaMovement()
               poseStack.mulPose(var10001.rotationDegrees((float)VehicleVecUtils.getYRotFromVector(var10002)))
               var10001 = Axis.XP
               var10002 = entity.getDeltaMovement()
               poseStack.mulPose(var10001.rotationDegrees(-((float)VehicleVecUtils.getXRotFromVector(var10002))))
               poseStack.scale(0.3F, 0.3F, (float)length)
               if (entity.tickCount >= 5 || distance > 6.0) {
                  val var20: VertexConsumer = buffer.getBuffer(RenderType.energySwirl(TEXTURE, 15.0F, 15.0F))
                  val var10004: Int = OverlayTexture.NO_OVERLAY
                  val var10005: Any = entity.getEntityData().get(ProjectileEntity.COLOR_R)
                  val var21: Float = (var10005 as java.lang.Number).floatValue()
                  val var10006: Any = entity.getEntityData().get(ProjectileEntity.COLOR_G)
                  val var22: Float = (var10006 as java.lang.Number).floatValue()
                  val var10007: Any = entity.getEntityData().get(ProjectileEntity.COLOR_B)
                  var10000.renderToBuffer(poseStack, var20, packedLight, var10004, var21, var22, (var10007 as java.lang.Number).floatValue(), 1.0F)
               }

               poseStack.popPose()
               return
            }
         }
      }
   }

   protected open fun getBlockLightLevel(pEntity: ProjectileEntity, pPos: BlockPos): Int {
      return 15
   }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

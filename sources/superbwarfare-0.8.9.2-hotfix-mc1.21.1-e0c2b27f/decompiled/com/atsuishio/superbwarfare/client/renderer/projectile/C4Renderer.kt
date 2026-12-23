package com.atsuishio.superbwarfare.client.renderer.projectile

import com.atsuishio.superbwarfare.entity.projectile.C4Entity
import com.atsuishio.superbwarfare.entity.vehicle.utils.VehicleVecUtils
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BakedModelInstance
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Quaternionfc

public class C4Renderer(renderManager: Context) : EntityRenderer(renderManager) {
   init {
      this.shadowRadius = 0.0F
   }

   public open fun render(entityIn: C4Entity, entityYaw: Float, partialTicks: Float, poseStack: PoseStack, bufferIn: MultiBufferSource, packedLightIn: Int) {
      val var10000: BakedModelInstance = entityIn.modelInstance
      if (var10000 != null) {
         poseStack.pushPose()
         val q: Quaternionf = Quaternionf(entityIn.getQuaternion(partialTicks) as Quaternionfc)
         poseStack.rotateAround(q, 0.0F, 0.0F, 0.0F)
         var10000.renderToBuffer(
            poseStack, bufferIn.getBuffer(RenderType.entityTranslucent(this.getTextureLocation(entityIn))), packedLightIn, OverlayTexture.NO_OVERLAY
         )
         poseStack.popPose()
         if (this.entityRenderDispatcher.shouldRenderHitBoxes() && !entityIn.isInvisible() && !mc.showOnlyReducedInfo()) {
            val pose: Pose = poseStack.last()
            val matrix4f: Matrix4f = poseStack.last().pose()
            val buffer: VertexConsumer = bufferIn.getBuffer(RenderType.lines())
            val frontVec: Vec3 = VehicleVecUtils.getFrontVec(q)
            this.renderAxis(pose, matrix4f, frontVec, buffer, 0, 0, 255)
            this.renderAxis(pose, matrix4f, VehicleVecUtils.getUpVec(q), buffer, 0, 255, 0)
            this.renderAxis(pose, matrix4f, VehicleVecUtils.getRightVec(q), buffer, 255, 0, 0)
         }
      }
   }

   public open fun getTextureLocation(entity: C4Entity): ResourceLocation {
      return if (entity.getUUID().getLeastSignificantBits() % 114 == 0L) TEXTURE_ALTER else TEXTURE
   }

   private fun renderAxis(pose: Pose, matrix4f: Matrix4f, vec3: Vec3, buffer: VertexConsumer, r: Int, g: Int, b: Int) {
      buffer.addVertex(matrix4f, 0.0F, 0.125F, 0.0F).setColor(r, g, b, 255).setNormal(pose, (float)vec3.x, (float)vec3.y, (float)vec3.z)
      buffer.addVertex(matrix4f, (float)(vec3.x * 0.5), (float)(0.125 + vec3.y * 0.5), (float)(vec3.z * 0.5))
         .setColor(r, g, b, 255)
         .setNormal(pose, (float)vec3.x, (float)vec3.y, (float)vec3.z)
      }

   public companion object {
      public final val TEXTURE: ResourceLocation
      public final val TEXTURE_ALTER: ResourceLocation
   }
}

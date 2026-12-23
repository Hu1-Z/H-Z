package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel
import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.TurretWreckEntity
import com.atsuishio.superbwarfare.entity.vehicle.VehicleModelEntry
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.renderer.BedrockModelRenderTypes
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import java.util.Optional
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.entity.EntityRenderer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FastColor.ARGB32
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Quaternionf
import org.joml.Quaternionfc
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.cache.object.BakedGeoModel
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer

public class TurretWreckRenderer(renderManager: Context) : EntityRenderer(renderManager) {
   init {
      this.shadowRadius = 1.0F
   }

   public fun renderWreck(
      poseStack: PoseStack,
      wreckEntity: TurretWreckEntity,
      bufferSource: MultiBufferSource,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int
   ) {
      val type: Optional = EntityType.byString(wreckEntity.vehicleName)
      if (!type.isEmpty()) {
         val var10000: Entity = (type.get() as EntityType).create(wreckEntity.level())
         if (var10000 != null) {
            val renderer: EntityRenderer = mc.getEntityRenderDispatcher().getRenderer(var10000)
            if (var10000 is VehicleEntity) {
               if (var10000 is GeoAnimatable && renderer is GeoEntityRenderer) {
                  val var22: GeoModel = (renderer as GeoEntityRenderer).getGeoModel()
                  if (var22 !is VehicleModel) {
                     return
                  }

                  val var32: ResourceLocation = (var22 as VehicleModel).getPreciseModelResource(var10000 as VehicleEntity)
                  if (var32 == null) {
                     return
                  }

                  val var33: ResourceLocation = (var22 as VehicleModel).getPreciseTextureResource(var10000 as VehicleEntity)
                  if (var33 == null) {
                     return
                  }

                  val var25: BakedGeoModel = (var22 as VehicleModel).getBakedModel(var32)
                  val var26: Optional = var25.getBone("turret")
                  if (var26.isEmpty()) {
                     return
                  }

                  var25.getBone("barrel").ifPresent({ p0: Any ->
                     `$tmp0`(p0)
                  })
                  var25.getBone("passengerWeaponStationPitch").ifPresent({ p0: Any ->
                     `$tmp0`(p0)
                  })
                  var25.getBone("passengerWeaponStationYaw").ifPresent({ p0: Any ->
                     `$tmp0`(p0)
                  })
                  (var26.get() as GeoBone).setHidden(false)
                  val var30: Vec3 = (var10000 as VehicleEntity).turretPos
                  poseStack.pushPose()
                  if (var30 != null && (var10000 as VehicleEntity).isWreck) {
                     poseStack.translate(var30.x, -var30.y, var30.z)
                  }

                  val var34: Any = var26.get()
                  val tBone: GeoBone = var34 as GeoBone
                  val renderType: RenderType = RenderType.entityTranslucent(var33)
                  val source: VertexConsumer = bufferSource.getBuffer(renderType)
                  (renderer as GeoEntityRenderer)
                     .renderCubesOfBone(poseStack, tBone, source, packedLight, packedOverlay, ARGB32.colorFromFloat(1.0F, 0.3F, 0.3F, 0.3F))
                     (renderer as GeoEntityRenderer)
                     .renderChildBones(
                        poseStack,
                        var10000 as GeoAnimatable,
                        tBone,
                        renderType,
                        bufferSource,
                        source,
                        false,
                        partialTick,
                        packedLight,
                        packedOverlay,
                        ARGB32.colorFromFloat(1.0F, 0.3F, 0.3F, 0.3F)
                     )
                     poseStack.popPose()
               } else if (renderer is GeoVehicleRenderer) {
                  val entries: java.util.List = (var10000 as VehicleEntity).getModelEntries()
                  if (entries.isEmpty()) {
                     return
                  }

                  val entry: VehicleModelEntry = CollectionsKt.first(entries) as VehicleModelEntry
                  val instance: VehicleModelInstance = entry.instance
                  val var31: BoneState = instance.getBone("turret")
                  if (var31 == null) {
                     return
                  }

                  val barrelBone: BoneState = instance.getBone("barrel")
                  if (barrelBone != null && barrelBone.rotation != null) {
                     barrelBone.rotation.rotationX(-wreckEntity.xRotO * (float) (Math.PI / 180.0))
                  }

                  val passerWeaponPitch: BoneState = instance.getBone("passengerWeaponStationPitch")
                  if (passerWeaponPitch != null && passerWeaponPitch.rotation != null) {
                     passerWeaponPitch.rotation.rotationX(0.0F)
                  }

                  val passerWeaponYaw: BoneState = instance.getBone("passengerWeaponStationYaw")
                  if (passerWeaponYaw != null && passerWeaponYaw.rotation != null) {
                     passerWeaponYaw.rotation.rotationY(0.0F)
                  }

                  var31.visible = true
                  val turretPos: Vec3 = (var10000 as VehicleEntity).turretPos
                  poseStack.pushPose()
                  if (turretPos != null) {
                     poseStack.translate(-turretPos.x, -turretPos.y, -turretPos.z)
                  }

                  poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
                  instance.renderSingleBone(
                     poseStack,
                     instance.getIndex("turret"),
                     bufferSource,
                     RenderType.entityTranslucent(entry.texture),
                     BedrockModelRenderTypes.polyMeshCutout(entry.texture),
                     packedLight,
                     OverlayTexture.NO_OVERLAY,
                     0.3F,
                     0.3F,
                     0.3F,
                     1.0F,
                     true
                  )
                  poseStack.popPose()
               }
            }
         }
      }
   }

   public open fun render(
      entityIn: TurretWreckEntity,
      entityYaw: Float,
      partialTicks: Float,
      poseStack: PoseStack,
      bufferIn: MultiBufferSource,
      packedLightIn: Int
   ) {
      poseStack.pushPose()
      poseStack.rotateAround(Quaternionf(entityIn.getQuaternion(partialTicks) as Quaternionfc), 0.0F, 0.6F, 0.0F)
      this.renderWreck(poseStack, entityIn, bufferIn, partialTicks, packedLightIn, OverlayTexture.NO_OVERLAY)
      poseStack.popPose()
      if (this.entityRenderDispatcher.shouldRenderHitBoxes() && !entityIn.isInvisible() && !mc.showOnlyReducedInfo()) {
         val matrix4f: Matrix4f = poseStack.last().pose()
         val pose: Pose = poseStack.last()
         val buffer: VertexConsumer = bufferIn.getBuffer(RenderType.lines())
         val frontVec: Vec3 = entityIn.getFrontVec(partialTicks)
         this.renderAxis(entityIn, pose, matrix4f, frontVec, buffer, 0, 0, 255)
         this.renderAxis(entityIn, pose, matrix4f, entityIn.getUpVec(partialTicks), buffer, 0, 255, 0)
         this.renderAxis(entityIn, pose, matrix4f, entityIn.getRightVec(partialTicks), buffer, 255, 0, 0)
      }
   }

   public open fun getTextureLocation(pEntity: TurretWreckEntity): ResourceLocation {
      return TEXTURE
   }

   public fun renderAxis(entityIn: TurretWreckEntity, pose: Pose, matrix4f: Matrix4f, vec3: Vec3, buffer: VertexConsumer, r: Int, g: Int, b: Int) {
      buffer.addVertex(matrix4f, 0.0F, 0.6F, 0.0F).setColor(r, g, b, 255).setNormal(pose, (float)vec3.x, (float)vec3.y, (float)vec3.z)
      buffer.addVertex(matrix4f, (float)(vec3.x * 4.0), (float)((double)entityIn.getEyeHeight() + vec3.y * 4.0), (float)(vec3.z * 4.0))
         .setColor(r, g, b, 255)
         .setNormal(pose, (float)vec3.x, (float)vec3.y, (float)vec3.z)
      }

   public companion object {
      public final val TEXTURE: ResourceLocation
   }
}

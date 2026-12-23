package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.renderer.SmartTextureBrightener
import com.atsuishio.superbwarfare.client.renderer.TextureBrightnessHandler
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.tools.SpritePixelHelper
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.math.Axis
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.RenderType
import net.minecraft.client.renderer.culling.Frustum
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import org.joml.Matrix4f
import org.joml.Quaternionf
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.cache.object.GeoCube
import software.bernie.geckolib.model.GeoModel
import software.bernie.geckolib.renderer.GeoEntityRenderer
import software.bernie.geckolib.util.RenderUtil

/** @deprecated */
@Deprecated(message = "Geckolib will be removed since 0.8.10", replaceWith = @ReplaceWith(expression = "SbmVehicleRenderer", imports = []))
@SourceDebugExtension(["SMAP\nVehicleRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/VehicleRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,216:1\n1740#2,3:217\n*S KotlinDebug\n*F\n+ 1 VehicleRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/VehicleRenderer\n*L\n74#1:217,3\n*E\n"])
public abstract class VehicleRenderer<T extends VehicleEntity & GeoAnimatable> : GeoEntityRenderer<T> {
   open fun VehicleRenderer(renderManager: Context, model: GeoModel<T>) {
      super(renderManager, model)
   }

   public open fun getRenderType(vehicle: Any, texture: ResourceLocation, bufferSource: MultiBufferSource?, partialTick: Float): RenderType? {
      return RenderType.entityTranslucent(this.getTextureLocation((T)vehicle))
   }

   public open fun render(entity: Any, entityYaw: Float, partialTick: Float, poseStack: PoseStack, bufferSource: MultiBufferSource, packedLight: Int) {
      poseStack.pushPose()
      this.vehicleAxis((T)entity, poseStack, entityYaw, partialTick)
      super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight)
      this.renderCustomPart((T)entity, entityYaw, partialTick, poseStack, bufferSource, packedLight)
      poseStack.popPose()
   }

   public open fun renderRecursively(
      poseStack: PoseStack,
      animatable: Any,
      bone: GeoBone,
      renderType: RenderType?,
      bufferSource: MultiBufferSource,
      bufferIn: VertexConsumer?,
      isReRender: Boolean,
      partialTick: Float,
      packedLight: Int,
      packedOverlay: Int,
      color: Int
   ) {
      val name: java.lang.String = bone.getName()
      if (StringsKt.endsWith$default(name, "_dogTag", false, 2, null)) {
         bone.setHidden(true)
         val list: java.util.List = animatable.dogTagIcon
         val pose: java.lang.Iterable = list
         var var33: Boolean
         if (list is java.util.Collection && (list as java.util.Collection).isEmpty()) {
            var33 = true
         } else {
            val vertexConsumer: java.util.Iterator = pose.iterator()

            while (true) {
               if (!vertexConsumer.hasNext()) {
                  var33 = true
                  break
               }

               val `$this$all$ivx`: java.lang.Iterable = vertexConsumer.next() as java.util.List
               if (`$this$all$ivx` is java.util.Collection && (`$this$all$ivx` as java.util.Collection).isEmpty()) {
                  var33 = true
               } else {
                  run label67@{
                     for (`element$iv` in `$this$all$ivx`) {
                        if ((`element$iv` as java.lang.Number).shortValue() != -1) {
                           var33 = false
                           return@label67
                        }
                     }

                     var33 = true
                  }
               }

               if (!var33) {
                  var33 = false
                  break
               }
            }
         }

         if (DisplayConfig.DOG_TAG_ICON_VISIBLE.get() as java.lang.Boolean && !var33) {
            poseStack.pushPose()
            RenderUtil.translateMatrixToBone(poseStack, bone)
            RenderUtil.translateToPivotPoint(poseStack, bone)
            RenderUtil.rotateMatrixAroundBone(poseStack, bone)
            RenderUtil.scaleMatrixForBone(poseStack, bone)
            RenderUtil.translateAwayFromPivotPoint(poseStack, bone)
            poseStack.translate(bone.getPivotX() / (float)16, bone.getPivotY() / (float)16, bone.getPivotZ() / (float)16)
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F))
            poseStack.mulPose(Axis.XP.rotationDegrees(90.0F))
            val var27: Pose = poseStack.last()
            val var28: Matrix4f = var27.pose()
            val var10001: SpritePixelHelper = SpritePixelHelper.INSTANCE
            val var10003: java.lang.String = animatable.getUUID().toString()
            val var29: VertexConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(var10001.getDogTagIcon(list, var10003)))
            val var30: Vec3 = (bone.getCubes().get(0) as GeoCube).size()
            val var31: Float = (float)var30.x / 16
            val var32: Float = (float)var30.y / 16
            this.vertex(var29, var28, var27, packedLight, -0.5F * var31, -0.5F * var32, 0, 1)
            this.vertex(var29, var28, var27, packedLight, 0.5F * var31, -0.5F * var32, 1, 1)
            this.vertex(var29, var28, var27, packedLight, 0.5F * var31, 0.5F * var32, 1, 0)
            this.vertex(var29, var28, var27, packedLight, -0.5F * var31, 0.5F * var32, 0, 0)
            poseStack.popPose()
            bufferSource.getBuffer(RenderType.entityTranslucent(this.getTextureLocation((T)animatable)))
         }
      }

      super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, bufferIn, isReRender, partialTick, packedLight, packedOverlay, color)
   }

   private fun rotateMatrixAroundBone(poseStack: PoseStack, bone: GeoBone) {
      if (bone.getRotZ() != 0.0F || bone.getRotY() != 0.0F || bone.getRotX() != 0.0F) {
         poseStack.mulPose(Quaternionf().rotationZYX(bone.getRotZ(), bone.getRotY(), bone.getRotX()))
      }
   }

   private fun vertex(pConsumer: VertexConsumer, pPose: Matrix4f, pNormal: Pose, pLightmapUV: Int, pX: Float, pZ: Float, pU: Int, pV: Int) {
      pConsumer.addVertex(pPose, pX, 0.0F, -pZ)
         .setColor(255, 255, 255, 255)
         .setUv((float)pU, (float)pV)
         .setOverlay(OverlayTexture.NO_OVERLAY)
         .setLight(pLightmapUV)
         .setNormal(pNormal, 0.0F, 1.0F, 0.0F)
      }

   public open fun vehicleAxis(entityIn: Any, poseStack: PoseStack, entityYaw: Float, partialTicks: Float) {
      val root: Vec3 = Vec3(0.0, entityIn.rotateOffsetHeight, 0.0)
      poseStack.rotateAround(Axis.YP.rotationDegrees(-entityYaw), (float)root.x, (float)root.y, (float)root.z)
      poseStack.rotateAround(
         Axis.XP.rotationDegrees(Mth.lerp(partialTicks, entityIn.xRotO + entityIn.fakePitchO, entityIn.getXRot() + entityIn.fakePitch)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      )
      poseStack.rotateAround(
         Axis.ZP.rotationDegrees(Mth.lerp(partialTicks, entityIn.prevRoll + entityIn.fakeRollO, entityIn.roll + entityIn.fakeRoll)),
         (float)root.x,
         (float)root.y,
         (float)root.z
      )
   }

   public fun renderCustomPart(entityIn: Any, entityYaw: Float, partialTicks: Float, poseStack: PoseStack?, bufferIn: MultiBufferSource, packedLightIn: Int) {
   }

   public open fun shouldRender(vehicle: Any, pCamera: Frustum, pCamX: Double, pCamY: Double, pCamZ: Double): Boolean {
      if (!vehicle.shouldRender(pCamX, pCamY, pCamZ)) {
         return false
      } else if (vehicle.noCulling) {
         return true
      } else {
         var aabb: AABB = vehicle.getBoundingBoxForCulling().inflate(5.0)
         if (aabb.hasNaN() || aabb.getSize() == 0.0) {
            aabb = AABB(vehicle.getX() - 8.0, vehicle.getY() - 6.0, vehicle.getZ() - 8.0, vehicle.getX() + 8.0, vehicle.getY() + 6.0, vehicle.getZ() + 8.0)
         }

         return pCamera.isVisible(aabb)
      }
   }

   public open fun getTextureLocation(animatable: Any): ResourceLocation {
      val res: ResourceLocation = super.getTextureLocation(animatable)
      if (ClientEventHandler.activeThermalImaging) {
         return SmartTextureBrightener.getSmartBrightenedTexture(res, 3.0F)
      } else if (!animatable.isWreck) {
         return res
      } else {
         val var4: ResourceLocation
         if (animatable.vehicleType != VehicleType.AIRPLANE
            && animatable.vehicleType != VehicleType.HELICOPTER
            && animatable.vehicleType != VehicleType.AIRSHIP) {
            val var5: TextureBrightnessHandler = TextureBrightnessHandler.INSTANCE
            var4 = var5.getBrightenedTexture(res, 0.3F)
         } else if (animatable.sympatheticDetonated) {
            val var10000: TextureBrightnessHandler = TextureBrightnessHandler.INSTANCE
            var4 = var10000.getBrightenedTexture(res, 0.3F)
         } else {
            var4 = res
         }

         return var4
      }
   }
}

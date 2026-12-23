package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpRocketEntity
import com.atsuishio.superbwarfare.entity.vehicle.SodayoPickUpTowEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.CameraType
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import org.joml.Quaternionfc

@SourceDebugExtension(["SMAP\nSodayoPickUpRenderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SodayoPickUpRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/SodayoPickUpRenderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,51:1\n1878#2,3:52\n*S KotlinDebug\n*F\n+ 1 SodayoPickUpRenderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/SodayoPickUpRenderer\n*L\n36#1:52,3\n*E\n"])
public class SodayoPickUpRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val control: BoneState = instance.getBone("move_control")
      val head: BoneState = instance.getBone("move_head")
      if (control != null && control.rotation != null) {
         control.rotation.rotationZ((float)8 * Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot))
      }

      val pitch: Float = -5.0F * (float)entity.getAcceleration()
      val roll: Float = 0.5F * Mth.lerp(partialTicks, entity.rudderRotO, entity.rudderRot) * (float)entity.getDeltaMovement().horizontalDistance()
      if (head != null && head.rotation != null) {
         head.rotation.set(head.definition().bindRotation() as Quaternionfc)
      }

      if (head != null && head.rotation != null) {
         head.rotation.rotateX(pitch)
      }

      if (head != null && head.rotation != null) {
         head.rotation.rotateZ(roll)
      }

      if (entity is SodayoPickUpRocketEntity) {
         val guanMiao: java.lang.Iterable = instance.boneGroups.shell
         var `index$iv`: Int = 0

         for (`item$iv` in guanMiao) {
            val var15: Int = `index$iv`++
            if (var15 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            (`item$iv` as BoneState).visible = (((entity as SodayoPickUpRocketEntity).getEntityData().get(SodayoPickUpRocketEntity.LOADED_AMMO) as java.util.List)
                     .get(var15) as java.lang.Number)
                  .intValue()
               != -1
            }
      }

      if (entity is SodayoPickUpTowEntity) {
         val var20: BoneState = instance.getBone("move_guanmiao")
         if (var20 != null) {
            var20.visible = entity.turretControllerIndex != entity.getSeatIndex(localPlayer as Entity)
               || options.getCameraType() != CameraType.FIRST_PERSON && !ClientEventHandler.zoomVehicle
            }
      }
   }
}

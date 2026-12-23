package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.Type63Entity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context

@SourceDebugExtension(["SMAP\nType63Renderer.kt\nKotlin\n*S Kotlin\n*F\n+ 1 Type63Renderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/Type63Renderer\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,27:1\n1878#2,3:28\n*S KotlinDebug\n*F\n+ 1 Type63Renderer.kt\ncom/atsuishio/superbwarfare/client/renderer/entity/Type63Renderer\n*L\n21#1:28,3\n*E\n"])
public class Type63Renderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val shouLunX: BoneState = instance.getBone("move_shoulunx")
      val shouLunY: BoneState = instance.getBone("move_shouluny")
      if (shouLunX != null && shouLunY != null) {
         shouLunX.rotation.rotationX(-this.getTurretXRot() * (float)3)
         shouLunY.rotation.rotationZ(this.getTurretYRot() * (float)6)
      }

      val `$this$forEachIndexed$iv`: java.lang.Iterable = instance.boneGroups.shell
      var `index$iv`: Int = 0

      for (`item$iv` in `$this$forEachIndexed$iv`) {
         val var13: Int = `index$iv`++
         if (var13 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         (`item$iv` as BoneState).visible = ((entity.getEntityData().get(Type63Entity.LOADED_AMMO) as java.util.List).get(var13) as java.lang.Number)
               .intValue()
            != -1
         }
   }
}

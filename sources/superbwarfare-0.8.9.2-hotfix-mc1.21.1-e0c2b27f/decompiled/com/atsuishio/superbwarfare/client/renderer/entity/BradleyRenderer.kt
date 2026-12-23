package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.github.mcmodderanchor.simplebedrockmodel.v2.common.model.runtime.BoneState
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.CameraType
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity

public class BradleyRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public override fun transformCustomModelPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float
   ) {
      super.transformCustomModelPart(entity, instance, poseStack, entityYaw, partialTicks)
      val guangDian: BoneState = instance.getBone("move_guangdian")
      val rot: Float = Mth.clamp(-this.getTurretXRot(), entity.turretMinPitch, entity.turretMaxPitch) * (float) (Math.PI / 180.0)
      if (guangDian != null && guangDian.rotation != null) {
         guangDian.rotation.rotationX(rot)
      }

      val player: LocalPlayer = localPlayer
      val hide: Boolean = player != null
         && entity === player.getVehicle()
         && entity.getFirstPassenger() != player
         && entity.hasWeapon(entity.getSeatIndex(player as Entity))
         && (options.getCameraType() === CameraType.FIRST_PERSON || ClientEventHandler.zoomVehicle)
         val base: BoneState = instance.getBone("base")
      val track: BoneState = instance.getBone("move_Track")
      if (base != null) {
         base.visible = !hide
      }

      if (track != null) {
         track.visible = !hide
      }
   }

   public override fun getBoneRotX(t: Float): Float {
      if (t <= 40.8333) {
         return 0.0F
      } else if (t <= 48.1667) {
         return Mth.lerp((t - 40.8333F) / 7.333397F, 0.0F, -159.5F)
      } else if (t <= 55.25) {
         return -159.5F
      } else if (t <= 57.25) {
         return Mth.lerp((t - 55.25F) / 2.0F, -159.5F, -180.0F)
      } else if (t <= 85.5) {
         return -180.0F
      } else if (t <= 87.0F) {
         return Mth.lerp((t - 85.5F) / 1.5F, -180.0F, -200.0F)
      } else if (t <= 92.4167) {
         return -200.0F
      } else {
         return if (t <= 100.0F) Mth.lerp((t - 92.4167F) / 7.5832977F, -200.0F, -360.0F) else 0.0F
      }
   }

   public override fun getBoneMoveY(t: Float): Float {
      if (t <= 40.8333) {
         return 0.0F
      } else if (t <= 41.4167) {
         return Mth.lerp((t - 40.8333F) / 0.5833969F, 0.0F, -0.215F)
      } else if (t <= 41.9167) {
         return Mth.lerp((t - 41.4167F) / 0.5F, -0.215F, -0.52F)
      } else if (t <= 42.4167) {
         return Mth.lerp((t - 41.9167F) / 0.5F, -0.52F, -0.9F)
      } else if (t <= 42.9167) {
         return Mth.lerp((t - 42.4167F) / 0.5F, -0.9F, -1.44F)
      } else if (t <= 43.4167) {
         return Mth.lerp((t - 42.9167F) / 0.5F, -1.44F, -2.3F)
      } else if (t <= 43.8333) {
         return Mth.lerp((t - 43.4167F) / 0.4166031F, -2.3F, -3.21F)
      } else if (t <= 44.25) {
         return Mth.lerp((t - 43.8333F) / 0.41669846F, -3.21F, -4.22F)
      } else if (t <= 44.75) {
         return Mth.lerp((t - 44.25F) / 0.5F, -4.22F, -5.505F)
      } else if (t <= 45.25) {
         return Mth.lerp((t - 44.75F) / 0.5F, -5.505F, -6.79F)
      } else if (t <= 45.75) {
         return Mth.lerp((t - 45.25F) / 0.5F, -6.79F, -8.08F)
      } else if (t <= 46.1667) {
         return Mth.lerp((t - 45.75F) / 0.41669846F, -8.08F, -9.09F)
      } else if (t <= 46.6667) {
         return Mth.lerp((t - 46.1667F) / 0.5F, -9.09F, -10.305F)
      } else if (t <= 47.0833) {
         return Mth.lerp((t - 46.6667F) / 0.4166031F, -10.305F, -11.025F)
      } else if (t <= 47.5) {
         return Mth.lerp((t - 47.0833F) / 0.41669846F, -11.025F, -11.69F)
      } else if (t <= 47.9167) {
         return Mth.lerp((t - 47.5F) / 0.41669846F, -11.69F, -12.3F)
      } else if (t <= 48.4167) {
         return Mth.lerp((t - 47.9167F) / 0.5F, -12.3F, -12.935F)
      } else if (t <= 49.3333) {
         return Mth.lerp((t - 48.4167F) / 0.9166031F, -12.935F, -13.83F)
      } else if (t <= 55.25) {
         return Mth.lerp((t - 49.3333F) / 5.9166985F, -13.83F, -19.27F)
      } else if (t <= 56.25) {
         return Mth.lerp(t - 55.25F, -19.27F, -19.895F)
      } else if (t <= 57.25) {
         return Mth.lerp(t - 56.25F, -19.895F, -20.2F)
      } else if (t <= 85.5) {
         return -20.2F
      } else if (t <= 86.25) {
         return Mth.lerp((t - 85.5F) / 0.75F, -20.2F, -20.1F)
      } else if (t <= 87.0F) {
         return Mth.lerp((t - 86.25F) / 0.75F, -20.1F, -19.55F)
      } else if (t <= 92.4167) {
         return Mth.lerp((t - 87.0F) / 5.4167023F, -19.55F, -14.75F)
      } else if (t <= 93.3333) {
         return Mth.lerp((t - 92.4167F) / 0.91659546F, -14.75F, -13.475F)
      } else if (t <= 93.9167) {
         return Mth.lerp((t - 93.3333F) / 0.58340454F, -13.475F, -12.24F)
      } else if (t <= 94.4167) {
         return Mth.lerp((t - 93.9167F) / 0.5F, -12.24F, -10.9F)
      } else if (t <= 94.9167) {
         return Mth.lerp((t - 94.4167F) / 0.5F, -10.9F, -9.62F)
      } else if (t <= 95.5) {
         return Mth.lerp((t - 94.9167F) / 0.5832977F, -9.62F, -8.13F)
      } else if (t <= 96.0833) {
         return Mth.lerp((t - 95.5F) / 0.5832977F, -8.13F, -6.56F)
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 96.0833F) / 0.58340454F, -6.56F, -4.99F)
      } else if (t <= 97.25) {
         return Mth.lerp((t - 96.6667F) / 0.5832977F, -4.99F, -3.655F)
      } else if (t <= 97.75) {
         return Mth.lerp((t - 97.25F) / 0.5F, -3.655F, -2.65F)
      } else if (t <= 98.1667) {
         return Mth.lerp((t - 97.75F) / 0.41670227F, -2.65F, -1.655F)
      } else if (t <= 98.5833) {
         return Mth.lerp((t - 98.1667F) / 0.41659546F, -1.655F, -0.93F)
      } else if (t <= 99.0F) {
         return Mth.lerp((t - 98.5833F) / 0.41670227F, -0.93F, -0.415F)
      } else {
         return if (t <= 99.4167) Mth.lerp((t - 99.0F) / 0.41670227F, -0.415F, -0.14F) else Mth.lerp((t - 99.4167F) / 0.5832977F, -0.14F, 0.0F)
      }
   }

   public override fun getBoneMoveZ(t: Float): Float {
      if (t <= 40.8333) {
         return Mth.lerp(t / 40.8333F, 0.0F, 106.0F)
      } else if (t <= 41.4167) {
         return Mth.lerp((t - 40.8333F) / 0.5833969F, 106.0F, 107.3F)
      } else if (t <= 41.9167) {
         return Mth.lerp((t - 41.4167F) / 0.5F, 107.3F, 108.41F)
      } else if (t <= 42.4167) {
         return Mth.lerp((t - 41.9167F) / 0.5F, 108.41F, 109.39F)
      } else if (t <= 42.9167) {
         return Mth.lerp((t - 42.4167F) / 0.5F, 109.39F, 110.36F)
      } else if (t <= 43.4167) {
         return Mth.lerp((t - 42.9167F) / 0.5F, 110.36F, 111.365F)
      } else if (t <= 43.8333) {
         return Mth.lerp((t - 43.4167F) / 0.4166031F, 111.365F, 112.03F)
      } else if (t <= 44.25) {
         return Mth.lerp((t - 43.8333F) / 0.41669846F, 112.03F, 112.58F)
      } else if (t <= 44.75) {
         return Mth.lerp((t - 44.25F) / 0.5F, 112.58F, 112.91F)
      } else if (t <= 45.25) {
         return Mth.lerp((t - 44.75F) / 0.5F, 112.91F, 112.955F)
      } else if (t <= 45.75) {
         return Mth.lerp((t - 45.25F) / 0.5F, 112.955F, 112.795F)
      } else if (t <= 46.1667) {
         return Mth.lerp((t - 45.75F) / 0.41669846F, 112.795F, 112.515F)
      } else if (t <= 46.6667) {
         return Mth.lerp((t - 46.1667F) / 0.5F, 112.515F, 111.885F)
      } else if (t <= 47.0833) {
         return Mth.lerp((t - 46.6667F) / 0.4166031F, 111.885F, 111.2F)
      } else if (t <= 47.5) {
         return Mth.lerp((t - 47.0833F) / 0.41669846F, 111.2F, 110.21F)
      } else if (t <= 47.9167) {
         return Mth.lerp((t - 47.5F) / 0.41669846F, 110.21F, 109.205F)
      } else if (t <= 48.4167) {
         return Mth.lerp((t - 47.9167F) / 0.5F, 109.205F, 107.88F)
      } else if (t <= 49.3333) {
         return Mth.lerp((t - 48.4167F) / 0.9166031F, 107.88F, 105.66F)
      } else if (t <= 55.25) {
         return Mth.lerp((t - 49.3333F) / 5.9166985F, 105.66F, 91.02F)
      } else if (t <= 56.25) {
         return Mth.lerp(t - 55.25F, 91.02F, 88.545F)
      } else if (t <= 57.25) {
         return Mth.lerp(t - 56.25F, 88.545F, 85.93F)
      } else if (t <= 85.5) {
         return Mth.lerp((t - 57.25F) / 28.25F, 85.93F, 11.91F)
      } else if (t <= 86.25) {
         return Mth.lerp((t - 85.5F) / 0.75F, 11.91F, 10.0F)
      } else if (t <= 87.0F) {
         return Mth.lerp((t - 86.25F) / 0.75F, 10.0F, 8.16F)
      } else if (t <= 92.4167) {
         return Mth.lerp((t - 87.0F) / 5.4167023F, 8.16F, -5.15F)
      } else if (t <= 93.3333) {
         return Mth.lerp((t - 92.4167F) / 0.91659546F, -5.15F, -7.4F)
      } else if (t <= 93.9167) {
         return Mth.lerp((t - 93.3333F) / 0.58340454F, -7.4F, -8.41F)
      } else if (t <= 94.4167) {
         return Mth.lerp((t - 93.9167F) / 0.5F, -8.41F, -8.99F)
      } else if (t <= 94.9167) {
         return Mth.lerp((t - 94.4167F) / 0.5F, -8.99F, -9.515F)
      } else if (t <= 95.5) {
         return Mth.lerp((t - 94.9167F) / 0.5832977F, -9.515F, -9.69F)
      } else if (t <= 96.0833) {
         return Mth.lerp((t - 95.5F) / 0.5832977F, -9.69F, -9.515F)
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 96.0833F) / 0.58340454F, -9.515F, -8.99F)
      } else if (t <= 97.25) {
         return Mth.lerp((t - 96.6667F) / 0.5832977F, -8.99F, -8.305F)
      } else if (t <= 97.75) {
         return Mth.lerp((t - 97.25F) / 0.5F, -8.305F, -7.385F)
      } else if (t <= 98.1667) {
         return Mth.lerp((t - 97.75F) / 0.41670227F, -7.385F, -6.19F)
      } else if (t <= 98.5833) {
         return Mth.lerp((t - 98.1667F) / 0.41659546F, -6.19F, -4.79F)
      } else if (t <= 99.0F) {
         return Mth.lerp((t - 98.5833F) / 0.41670227F, -4.79F, -3.39F)
      } else {
         return if (t <= 99.4167) Mth.lerp((t - 99.0F) / 0.41670227F, -3.39F, -1.99F) else Mth.lerp((t - 99.4167F) / 0.5832977F, -1.99F, 0.0F)
      }
   }
}

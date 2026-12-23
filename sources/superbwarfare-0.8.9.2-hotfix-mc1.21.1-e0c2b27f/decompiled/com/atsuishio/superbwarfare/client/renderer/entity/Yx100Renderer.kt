package com.atsuishio.superbwarfare.client.renderer.entity

import com.atsuishio.superbwarfare.client.model.entity.VehicleModelInstance
import com.atsuishio.superbwarfare.client.renderer.ModRenderTypes
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.client.renderer.texture.OverlayTexture
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth

public class Yx100Renderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public override fun renderScale(): Float {
      return 1.25F
   }

   public override fun renderCustomPart(
      entity: VehicleEntity,
      instance: VehicleModelInstance,
      poseStack: PoseStack,
      entityYaw: Float,
      partialTicks: Float,
      buffer: MultiBufferSource,
      packedLight: Int
   ) {
      super.renderCustomPart(entity, instance, poseStack, entityYaw, partialTicks, buffer, packedLight)
      instance.renderToBuffer(poseStack, buffer.getBuffer(ModRenderTypes.LASER.apply(MUZZLE_GLOW)), packedLight, OverlayTexture.NO_OVERLAY)
   }

   public override fun getBoneRotX(t: Float): Float {
      if (t <= 34.75) {
         return 0.0F
      } else if (t <= 35.5) {
         return Mth.lerp((t - 34.75F) / 0.75F, 0.0F, -45.0F)
      } else if (t <= 35.8333) {
         return -45.0F
      } else if (t <= 36.5) {
         return Mth.lerp((t - 35.8333F) / 0.66669846F, -45.0F, -90.0F)
      } else if (t <= 36.6667) {
         return -90.0F
      } else if (t <= 37.0F) {
         return Mth.lerp((t - 36.6667F) / 0.33330154F, -90.0F, -112.5F)
      } else if (t <= 37.3333) {
         return -112.5F
      } else if (t <= 37.5) {
         return -112.5F
      } else if (t <= 38.1667) {
         return Mth.lerp((t - 37.5F) / 0.66669846F, -112.5F, -135.0F)
      } else if (t <= 41.9167) {
         return -135.0F
      } else if (t <= 42.4167) {
         return Mth.lerp((t - 41.9167F) / 0.5F, -135.0F, -157.5F)
      } else if (t <= 43.1667) {
         return -157.5F
      } else if (t <= 43.6667) {
         return Mth.lerp((t - 43.1667F) / 0.5F, -157.5F, -180.0F)
      } else if (t <= 68.0F) {
         return -180.0F
      } else if (t <= 68.5) {
         return Mth.lerp((t - 68.0F) / 0.5F, -180.0F, -202.5F)
      } else if (t <= 69.25) {
         return -202.5F
      } else if (t <= 69.8333) {
         return Mth.lerp((t - 69.25F) / 0.5832977F, -202.5F, -220.0F)
      } else if (t <= 73.5) {
         return -220.0F
      } else if (t <= 74.1667) {
         return Mth.lerp((t - 73.5F) / 0.6667023F, -220.0F, -242.5F)
      } else if (t <= 75.6667) {
         return -242.5F
      } else if (t <= 76.1667) {
         return Mth.lerp((t - 75.6667F) / 0.5F, -242.5F, -295.0F)
      } else if (t <= 76.6667) {
         return -295.0F
      } else if (t <= 77.1667) {
         return Mth.lerp((t - 76.6667F) / 0.5F, -295.0F, -340.0F)
      } else if (t <= 77.8333) {
         return Mth.lerp((t - 77.1667F) / 0.66659546F, -340.0F, -360.0F)
      } else {
         return if (t <= 79.5) -360.0F else 0.0F
      }
   }

   public override fun getBoneMoveY(t: Float): Float {
      if (t <= 35.1667) {
         return 0.0F
      } else if (t <= 36.1667) {
         return Mth.lerp(t - 35.1667F, 0.0F, -2.91F)
      } else if (t <= 37.0F) {
         return Mth.lerp((t - 36.1667F) / 0.83330154F, -2.91F, -6.79F)
      } else if (t <= 37.8333) {
         return Mth.lerp((t - 37.0F) / 0.83330154F, -6.79F, -10.005F)
      } else if (t <= 42.1667) {
         return Mth.lerp((t - 37.8333F) / 4.333397F, -10.005F, -22.38F)
      } else if (t <= 43.4167) {
         return Mth.lerp((t - 42.1667F) / 1.25F, -22.38F, -24.14F)
      } else if (t <= 68.25) {
         return -24.14F
      } else if (t <= 69.5) {
         return Mth.lerp((t - 68.25F) / 1.25F, -24.14F, -22.45F)
      } else if (t <= 73.8333) {
         return Mth.lerp((t - 69.5F) / 4.3332977F, -22.45F, -11.12F)
      } else if (t <= 75.9167) {
         return Mth.lerp((t - 73.8333F) / 2.0834045F, -11.12F, -4.155F)
      } else if (t <= 76.9167) {
         return Mth.lerp(t - 75.9167F, -4.155F, -0.855F)
      } else {
         return if (t <= 78.0833) Mth.lerp((t - 76.9167F) / 1.1665955F, -0.855F, 0.0F) else Mth.lerp((t - 79.25F) / 0.75F, -0.025F, 0.0F)
      }
   }

   public override fun getBoneMoveZ(t: Float): Float {
      if (t <= 35.1667) {
         return Mth.lerp(t / 35.1667F, 0.0F, 121.385F)
      } else if (t <= 36.1667) {
         return Mth.lerp(t - 35.1667F, 121.385F, 124.37F)
      } else if (t <= 37.0F) {
         return 124.37F
      } else if (t <= 37.8333) {
         return Mth.lerp((t - 37.0F) / 0.83330154F, 124.37F, 122.73F)
      } else if (t <= 42.1667) {
         return Mth.lerp((t - 37.8333F) / 4.333397F, 122.73F, 110.455F)
      } else if (t <= 43.4167) {
         return Mth.lerp((t - 42.1667F) / 1.25F, 110.455F, 105.805F)
      } else if (t <= 68.25) {
         return Mth.lerp((t - 43.4167F) / 24.833302F, 105.805F, 10.09F)
      } else if (t <= 69.5) {
         return Mth.lerp((t - 68.25F) / 1.25F, 10.09F, 5.625F)
      } else if (t <= 73.8333) {
         return Mth.lerp((t - 69.5F) / 4.3332977F, 5.625F, -8.025F)
      } else if (t <= 75.9167) {
         return Mth.lerp((t - 73.8333F) / 2.0834045F, -8.025F, -11.175F)
      } else if (t <= 76.9167) {
         return Mth.lerp(t - 75.9167F, -11.175F, -9.35F)
      } else {
         return if (t <= 78.0833) Mth.lerp((t - 76.9167F) / 1.1665955F, -9.35F, -5.38F) else Mth.lerp((t - 79.25F) / 0.75F, -4.12F, 0.0F)
      }
   }

   public override fun getTrackDistance(): Float {
      return 1.96F
   }

   public companion object {
      public final val MUZZLE_GLOW: ResourceLocation
   }
}

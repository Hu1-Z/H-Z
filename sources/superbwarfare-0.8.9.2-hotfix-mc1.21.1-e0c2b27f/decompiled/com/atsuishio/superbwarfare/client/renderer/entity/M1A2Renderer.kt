package com.atsuishio.superbwarfare.client.renderer.entity

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class M1A2Renderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public override fun getBoneRotX(t: Float): Float {
      if (t <= 41.25) {
         return 0.0F
      } else if (t <= 47.25) {
         return Mth.lerp((t - 41.25F) / 6.0F, 0.0F, -147.5F)
      } else if (t <= 53.9167) {
         return -147.5F
      } else if (t <= 54.5833) {
         return Mth.lerp((t - 53.9167F) / 0.6666031F, -147.5F, -180.0F)
      } else if (t <= 85.5) {
         return -180.0F
      } else if (t <= 85.9167) {
         return -180.0F
      } else if (t <= 86.4167) {
         return Mth.lerp((t - 85.9167F) / 0.5F, -180.0F, -205.0F)
      } else if (t <= 93.6667) {
         return -205.0F
      } else {
         return if (t <= 100.0F) Mth.lerp((t - 93.6667F) / 5.8332977F, -205.0F, -360.0F) else 0.0F
      }
   }

   public override fun getBoneMoveY(t: Float): Float {
      if (t <= 41.75) {
         return 0.0F
      } else if (t <= 42.5833) {
         return Mth.lerp((t - 41.75F) / 0.83330154F, 0.0F, -0.72F)
      } else if (t <= 43.5) {
         return Mth.lerp((t - 42.5833F) / 0.91669846F, -0.72F, -2.175F)
      } else if (t <= 44.3333) {
         return Mth.lerp((t - 43.5F) / 0.83330154F, -2.175F, -5.01F)
      } else if (t <= 45.25) {
         return Mth.lerp((t - 44.3333F) / 0.91669846F, -5.01F, -7.8F)
      } else if (t <= 46.0833) {
         return Mth.lerp((t - 45.25F) / 0.83330154F, -7.8F, -10.6F)
      } else if (t <= 46.9167) {
         return Mth.lerp((t - 46.0833F) / 0.8333969F, -10.6F, -13.245F)
      } else if (t <= 47.8333) {
         return Mth.lerp((t - 46.9167F) / 0.9166031F, -13.245F, -14.81F)
      } else if (t <= 53.5833) {
         return Mth.lerp((t - 47.8333F) / 5.75F, -14.81F, -24.64F)
      } else if (t <= 54.25) {
         return Mth.lerp((t - 53.5833F) / 0.66669846F, -24.64F, -25.39F)
      } else if (t <= 54.9167) {
         return Mth.lerp((t - 54.25F) / 0.66669846F, -25.39F, -25.74F)
      } else if (t <= 84.9167) {
         return Mth.lerp((t - 54.9167F) / 30.000004F, -25.74F, -25.73F)
      } else if (t <= 85.6667) {
         return Mth.lerp((t - 84.9167F) / 0.75F, -25.73F, -25.33F)
      } else if (t <= 86.4167) {
         return Mth.lerp((t - 85.6667F) / 0.75F, -25.33F, -24.72F)
      } else if (t <= 93.1667) {
         return Mth.lerp((t - 86.4167F) / 6.75F, -24.72F, -15.75F)
      } else if (t <= 93.9167) {
         return Mth.lerp((t - 93.1667F) / 0.75F, -15.75F, -14.53F)
      } else if (t <= 94.5833) {
         return Mth.lerp((t - 93.9167F) / 0.66659546F, -14.53F, -12.57F)
      } else if (t <= 95.25) {
         return Mth.lerp((t - 94.5833F) / 0.6667023F, -12.57F, -10.62F)
      } else if (t <= 95.9167) {
         return Mth.lerp((t - 95.25F) / 0.6667023F, -10.62F, -8.48F)
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 95.9167F) / 0.75F, -8.48F, -6.2F)
      } else if (t <= 97.25) {
         return Mth.lerp((t - 96.6667F) / 0.5832977F, -6.2F, -4.35F)
      } else if (t <= 97.8333) {
         return Mth.lerp((t - 97.25F) / 0.5832977F, -4.35F, -2.68F)
      } else if (t <= 98.5) {
         return Mth.lerp((t - 97.8333F) / 0.6667023F, -2.68F, -1.26F)
      } else if (t <= 98.8333) {
         return Mth.lerp((t - 98.5F) / 0.33329773F, -1.26F, -0.68F)
      } else if (t <= 99.25) {
         return Mth.lerp((t - 98.8333F) / 0.41670227F, -0.68F, -0.3F)
      } else {
         return if (t <= 99.5833) Mth.lerp((t - 99.25F) / 0.33329773F, -0.3F, 0.0F) else 0.0F
      }
   }

   public override fun getBoneMoveZ(t: Float): Float {
      if (t <= 41.75) {
         return Mth.lerp(t / 41.75F, 0.0F, 126.5F)
      } else if (t <= 42.5833) {
         return Mth.lerp((t - 41.75F) / 0.83330154F, 126.5F, 129.37F)
      } else if (t <= 43.5) {
         return Mth.lerp((t - 42.5833F) / 0.91669846F, 129.37F, 131.74F)
      } else if (t <= 44.3333) {
         return Mth.lerp((t - 43.5F) / 0.83330154F, 131.74F, 133.605F)
      } else if (t <= 45.25) {
         return Mth.lerp((t - 44.3333F) / 0.91669846F, 133.605F, 134.085F)
      } else if (t <= 46.0833) {
         return Mth.lerp((t - 45.25F) / 0.83330154F, 134.085F, 133.565F)
      } else if (t <= 46.9167) {
         return Mth.lerp((t - 46.0833F) / 0.8333969F, 133.565F, 131.6F)
      } else if (t <= 47.8333) {
         return Mth.lerp((t - 46.9167F) / 0.9166031F, 131.6F, 129.55F)
      } else if (t <= 53.5833) {
         return Mth.lerp((t - 47.8333F) / 5.75F, 129.55F, 114.11F)
      } else if (t <= 54.25) {
         return Mth.lerp((t - 53.5833F) / 0.66669846F, 114.11F, 112.38F)
      } else if (t <= 54.9167) {
         return Mth.lerp((t - 54.25F) / 0.66669846F, 112.38F, 110.33F)
      } else if (t <= 84.9167) {
         return Mth.lerp((t - 54.9167F) / 30.000004F, 110.33F, 16.99F)
      } else if (t <= 85.6667) {
         return Mth.lerp((t - 84.9167F) / 0.75F, 16.99F, 14.71F)
      } else if (t <= 86.4167) {
         return Mth.lerp((t - 85.6667F) / 0.75F, 14.71F, 12.51F)
      } else if (t <= 93.1667) {
         return Mth.lerp((t - 86.4167F) / 6.75F, 12.51F, -6.97F)
      } else if (t <= 93.9167) {
         return Mth.lerp((t - 93.1667F) / 0.75F, -6.97F, -8.64F)
      } else if (t <= 94.5833) {
         return Mth.lerp((t - 93.9167F) / 0.66659546F, -8.64F, -10.07F)
      } else if (t <= 95.25) {
         return Mth.lerp((t - 94.5833F) / 0.6667023F, -10.07F, -10.86F)
      } else if (t <= 95.9167) {
         return Mth.lerp((t - 95.25F) / 0.6667023F, -10.86F, -11.18F)
      } else if (t <= 96.6667) {
         return Mth.lerp((t - 95.9167F) / 0.75F, -11.18F, -10.8F)
      } else if (t <= 97.25) {
         return Mth.lerp((t - 96.6667F) / 0.5832977F, -10.8F, -10.05F)
      } else if (t <= 97.8333) {
         return Mth.lerp((t - 97.25F) / 0.5832977F, -10.05F, -8.695F)
      } else if (t <= 98.5) {
         return Mth.lerp((t - 97.8333F) / 0.6667023F, -8.695F, -6.38F)
      } else if (t <= 98.8333) {
         return Mth.lerp((t - 98.5F) / 0.33329773F, -6.38F, -5.01F)
      } else if (t <= 99.25) {
         return Mth.lerp((t - 98.8333F) / 0.41670227F, -5.01F, -3.39F)
      } else {
         return if (t <= 99.5833) Mth.lerp((t - 99.25F) / 0.33329773F, -3.39F, -1.69F) else Mth.lerp((t - 99.5833F) / 0.41670227F, -1.69F, 0.0F)
      }
   }

   public override fun getTrackDistance(): Float {
      return 2.27F
   }
}

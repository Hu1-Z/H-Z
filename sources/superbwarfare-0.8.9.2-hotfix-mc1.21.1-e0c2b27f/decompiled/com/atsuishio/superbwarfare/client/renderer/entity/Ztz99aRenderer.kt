package com.atsuishio.superbwarfare.client.renderer.entity

import net.minecraft.client.renderer.entity.EntityRendererProvider.Context
import net.minecraft.util.Mth

public class Ztz99aRenderer(manager: Context) : BasicVehicleRenderer(manager) {
   public override fun hideForTurretControllerWhileZooming(): Boolean {
      return true
   }

   public override fun getBoneRotX(t: Float): Float {
      if (t <= 0.0833) {
         return 0.0F
      } else if (t <= 0.75) {
         return Mth.lerp((t - 0.0833F) / 0.6667F, 0.0F, -29.21F)
      } else if (t <= 2.8333) {
         return -29.21F
      } else if (t <= 3.5833) {
         return Mth.lerp((t - 2.8333F) / 0.75F, -29.21F, -59.21F)
      } else if (t <= 4.3333) {
         return Mth.lerp((t - 3.5833F) / 0.75F, -59.21F, -83.86F)
      } else if (t <= 5.4167) {
         return -83.86F
      } else if (t <= 6.25) {
         return Mth.lerp((t - 5.4167F) / 0.8333001F, -83.86F, -97.08F)
      } else if (t <= 7.1667) {
         return Mth.lerp((t - 6.25F) / 0.9166999F, -97.08F, -116.69F)
      } else if (t <= 8.3333) {
         return -116.69F
      } else if (t <= 9.1667) {
         return Mth.lerp((t - 8.3333F) / 0.8334007F, -116.69F, -130.97F)
      } else if (t <= 9.9167) {
         return Mth.lerp((t - 9.1667F) / 0.75F, -130.97F, -147.88F)
      } else if (t <= 19.3333) {
         return -147.88F
      } else if (t <= 20.0833) {
         return Mth.lerp((t - 19.3333F) / 0.75F, -147.88F, -157.88F)
      } else if (t <= 20.8333) {
         return Mth.lerp((t - 20.0833F) / 0.75F, -157.88F, -162.0F)
      } else if (t <= 22.9167) {
         return -162.0F
      } else if (t <= 23.6667) {
         return Mth.lerp((t - 22.9167F) / 0.75F, -162.0F, -168.0F)
      } else if (t <= 24.3333) {
         return Mth.lerp((t - 23.6667F) / 0.6665993F, -168.0F, -180.0F)
      } else if (t <= 75.6667) {
         return -180.0F
      } else if (t <= 76.25) {
         return Mth.lerp((t - 75.6667F) / 0.5832977F, -180.0F, -191.0F)
      } else if (t <= 76.8333) {
         return Mth.lerp((t - 76.25F) / 0.5832977F, -191.0F, -197.0F)
      } else if (t <= 79.3333) {
         return -197.0F
      } else if (t <= 79.9167) {
         return Mth.lerp((t - 79.3333F) / 0.58340454F, -197.0F, -207.79F)
      } else if (t <= 80.5833) {
         return Mth.lerp((t - 79.9167F) / 0.66659546F, -207.79F, -210.79F)
      } else if (t <= 90.1667) {
         return -210.79F
      } else if (t <= 90.8333) {
         return Mth.lerp((t - 90.1667F) / 0.66659546F, -210.79F, -228.53F)
      } else if (t <= 91.5833) {
         return Mth.lerp((t - 90.8333F) / 0.75F, -228.53F, -241.53F)
      } else if (t <= 92.8333) {
         return -241.53F
      } else if (t <= 93.5833) {
         return Mth.lerp((t - 92.8333F) / 0.75F, -241.53F, -260.47F)
      } else if (t <= 94.3333) {
         return Mth.lerp((t - 93.5833F) / 0.75F, -260.47F, -277.47F)
      } else if (t <= 95.75) {
         return -277.47F
      } else if (t <= 96.4167) {
         return Mth.lerp((t - 95.75F) / 0.6667023F, -277.47F, -301.92F)
      } else if (t <= 97.0833) {
         return Mth.lerp((t - 96.4167F) / 0.66659546F, -301.92F, -325.58F)
      } else if (t <= 98.6667) {
         return -325.58F
      } else {
         return if (t <= 99.3333) Mth.lerp((t - 98.6667F) / 0.66659546F, -325.58F, -344.19F) else Mth.lerp((t - 99.3333F) / 0.6667023F, -344.19F, -360.0F)
      }
   }

   public override fun getBoneMoveY(t: Float): Float {
      if (t <= 0.0833) {
         return 0.0F
      } else if (t <= 0.75) {
         return Mth.lerp((t - 0.0833F) / 0.6667F, 0.0F, -0.37F)
      } else if (t <= 2.8333) {
         return Mth.lerp((t - 0.75F) / 2.0833F, -0.37F, -2.19F)
      } else if (t <= 3.5833) {
         return Mth.lerp((t - 2.8333F) / 0.75F, -2.19F, -3.25F)
      } else if (t <= 4.4167) {
         return Mth.lerp((t - 3.5833F) / 0.8333998F, -3.25F, -4.77F)
      } else if (t <= 5.4167) {
         return Mth.lerp(t - 4.4167F, -4.77F, -6.59F)
      } else if (t <= 6.3333) {
         return Mth.lerp((t - 5.4167F) / 0.9166002F, -6.59F, -8.25F)
      } else if (t <= 7.1667) {
         return Mth.lerp((t - 6.3333F) / 0.8333998F, -8.25F, -9.66F)
      } else if (t <= 8.3333) {
         return Mth.lerp((t - 7.1667F) / 1.1665998F, -9.66F, -11.34F)
      } else if (t <= 9.1667) {
         return Mth.lerp((t - 8.3333F) / 0.8334007F, -11.34F, -12.75F)
      } else if (t <= 9.9167) {
         return Mth.lerp((t - 9.1667F) / 0.75F, -12.75F, -13.73F)
      } else if (t <= 19.3333) {
         return Mth.lerp((t - 9.9167F) / 9.416599F, -13.73F, -22.14F)
      } else if (t <= 20.0833) {
         return Mth.lerp((t - 19.3333F) / 0.75F, -22.14F, -22.65F)
      } else if (t <= 20.8333) {
         return Mth.lerp((t - 20.0833F) / 0.75F, -22.65F, -23.25F)
      } else if (t <= 22.9167) {
         return Mth.lerp((t - 20.8333F) / 2.0834007F, -23.25F, -24.54F)
      } else if (t <= 23.6667) {
         return Mth.lerp((t - 22.9167F) / 0.75F, -24.54F, -24.7F)
      } else if (t <= 75.6667) {
         return Mth.lerp((t - 23.6667F) / 52.0F, -24.7F, -24.8F)
      } else if (t <= 76.25) {
         return Mth.lerp((t - 75.6667F) / 0.5832977F, -24.8F, -24.65F)
      } else if (t <= 76.8333) {
         return Mth.lerp((t - 76.25F) / 0.5832977F, -24.65F, -24.47F)
      } else if (t <= 79.3333) {
         return Mth.lerp((t - 76.8333F) / 2.5F, -24.47F, -23.18F)
      } else if (t <= 79.9167) {
         return Mth.lerp((t - 79.3333F) / 0.58340454F, -23.18F, -22.7F)
      } else if (t <= 80.5833) {
         return Mth.lerp((t - 79.9167F) / 0.66659546F, -22.7F, -22.19F)
      } else if (t <= 90.1667) {
         return Mth.lerp((t - 80.5833F) / 9.583405F, -22.19F, -13.51F)
      } else if (t <= 90.8333) {
         return Mth.lerp((t - 90.1667F) / 0.66659546F, -13.51F, -12.75F)
      } else if (t <= 91.5833) {
         return Mth.lerp((t - 90.8333F) / 0.75F, -12.75F, -11.69F)
      } else if (t <= 92.8333) {
         return Mth.lerp((t - 91.5833F) / 1.25F, -11.69F, -9.57F)
      } else if (t <= 93.5833) {
         return Mth.lerp((t - 92.8333F) / 0.75F, -9.57F, -8.3F)
      } else if (t <= 94.3333) {
         return Mth.lerp((t - 93.5833F) / 0.75F, -8.3F, -7.03F)
      } else if (t <= 95.75) {
         return Mth.lerp((t - 94.3333F) / 1.4167023F, -7.03F, -4.53F)
      } else if (t <= 96.4167) {
         return Mth.lerp((t - 95.75F) / 0.6667023F, -4.53F, -3.5F)
      } else if (t <= 97.0833) {
         return Mth.lerp((t - 96.4167F) / 0.66659546F, -3.5F, -2.64F)
      } else if (t <= 98.6667) {
         return Mth.lerp((t - 97.0833F) / 1.5834045F, -2.64F, -0.75F)
      } else {
         return if (t <= 99.3333) Mth.lerp((t - 98.6667F) / 0.66659546F, -0.75F, -0.3F) else Mth.lerp((t - 99.3333F) / 0.6667023F, -0.3F, 0.0F)
      }
   }

   public override fun getBoneMoveZ(t: Float): Float {
      if (t <= 0.0833) {
         return Mth.lerp(t / 0.0833F, 0.0F, 125.0F)
      } else if (t <= 0.75) {
         return Mth.lerp((t - 0.0833F) / 0.6667F, 125.0F, 125.715F)
      } else if (t <= 2.8333) {
         return Mth.lerp((t - 0.75F) / 2.0833F, 125.715F, 128.545F)
      } else if (t <= 3.5833) {
         return Mth.lerp((t - 2.8333F) / 0.75F, 128.545F, 129.565F)
      } else if (t <= 4.4167) {
         return Mth.lerp((t - 3.5833F) / 0.8333998F, 129.565F, 130.245F)
      } else if (t <= 5.4167) {
         return Mth.lerp(t - 4.4167F, 130.245F, 130.455F)
      } else if (t <= 6.3333) {
         return Mth.lerp((t - 5.4167F) / 0.9166002F, 130.455F, 130.365F)
      } else if (t <= 7.1667) {
         return Mth.lerp((t - 6.3333F) / 0.8333998F, 130.365F, 129.875F)
      } else if (t <= 8.3333) {
         return Mth.lerp((t - 7.1667F) / 1.1665998F, 129.875F, 129.145F)
      } else if (t <= 9.1667) {
         return Mth.lerp((t - 8.3333F) / 0.8334007F, 129.145F, 128.065F)
      } else if (t <= 9.9167) {
         return Mth.lerp((t - 9.1667F) / 0.75F, 128.065F, 126.985F)
      } else if (t <= 19.3333) {
         return Mth.lerp((t - 9.9167F) / 9.416599F, 126.985F, 113.445F)
      } else if (t <= 20.0833) {
         return Mth.lerp((t - 19.3333F) / 0.75F, 113.445F, 112.365F)
      } else if (t <= 20.8333) {
         return Mth.lerp((t - 20.0833F) / 0.75F, 112.365F, 111.085F)
      } else if (t <= 22.9167) {
         return Mth.lerp((t - 20.8333F) / 2.0834007F, 111.085F, 107.545F)
      } else if (t <= 23.6667) {
         return Mth.lerp((t - 22.9167F) / 0.75F, 107.545F, 106.265F)
      } else if (t <= 75.6667) {
         return Mth.lerp((t - 23.6667F) / 52.0F, 106.265F, 17.69F)
      } else if (t <= 76.25) {
         return Mth.lerp((t - 75.6667F) / 0.5832977F, 17.69F, 16.7F)
      } else if (t <= 76.8333) {
         return Mth.lerp((t - 76.25F) / 0.5832977F, 16.7F, 15.78F)
      } else if (t <= 79.3333) {
         return Mth.lerp((t - 76.8333F) / 2.5F, 15.78F, 11.82F)
      } else if (t <= 79.9167) {
         return Mth.lerp((t - 79.3333F) / 0.58340454F, 11.82F, 10.9F)
      } else if (t <= 80.5833) {
         return Mth.lerp((t - 79.9167F) / 0.66659546F, 10.9F, 9.88F)
      } else if (t <= 90.1667) {
         return Mth.lerp((t - 80.5833F) / 9.583405F, 9.88F, -3.95F)
      } else if (t <= 90.8333) {
         return Mth.lerp((t - 90.1667F) / 0.66659546F, -3.95F, -4.76F)
      } else if (t <= 91.5833) {
         return Mth.lerp((t - 90.8333F) / 0.75F, -4.76F, -5.53F)
      } else if (t <= 92.8333) {
         return Mth.lerp((t - 91.5833F) / 1.25F, -5.53F, -6.61F)
      } else if (t <= 93.5833) {
         return Mth.lerp((t - 92.8333F) / 0.75F, -6.61F, -6.86F)
      } else if (t <= 94.3333) {
         return -6.86F
      } else if (t <= 95.75) {
         return Mth.lerp((t - 94.3333F) / 1.4167023F, -6.86F, -6.49F)
      } else if (t <= 96.4167) {
         return Mth.lerp((t - 95.75F) / 0.6667023F, -6.49F, -6.01F)
      } else if (t <= 97.0833) {
         return Mth.lerp((t - 96.4167F) / 0.66659546F, -6.01F, -5.1F)
      } else if (t <= 98.6667) {
         return Mth.lerp((t - 97.0833F) / 1.5834045F, -5.1F, -2.28F)
      } else {
         return if (t <= 99.3333) Mth.lerp((t - 98.6667F) / 0.66659546F, -2.28F, -1.02F) else Mth.lerp((t - 99.3333F) / 0.6667023F, -1.02F, 0.0F)
      }
   }

   public override fun getTrackDistance(): Float {
      return 2.7F
   }
}

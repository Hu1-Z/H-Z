package frontline.combat.fcp.client.model.Aavp;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import frontline.combat.fcp.entity.vehicle.Aavp.AAVPEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class AAVPModel extends VehicleModel<AAVPEntity> {
   private static final int TRACK_COUNT = 50;
   private static final int MAX_IDX = 50;
   private static final float[][] KEYFRAMES = new float[][]{
      {175.86F, 16.04F, 50.24F},
      {128.32F, 14.3F, 53.97F},
      {79.11F, 10.34F, 55.04F},
      {29.89F, 6.96F, 52.7F},
      {26.76F, 5.09F, 48.89F},
      {26.76F, 3.18F, 45.1F},
      {26.76F, 1.27F, 41.31F},
      {0.0F, 0.59F, 37.19F},
      {0.0F, 0.59F, 32.94F},
      {0.0F, 0.59F, 28.7F},
      {0.0F, 0.59F, 24.46F},
      {0.0F, 0.59F, 20.21F},
      {0.0F, 0.59F, 15.97F},
      {0.0F, 0.59F, 11.72F},
      {0.0F, 0.59F, 7.48F},
      {0.0F, 0.59F, 3.23F},
      {0.0F, 0.59F, -1.01F},
      {0.0F, 0.59F, -5.25F},
      {0.0F, 0.59F, -9.5F},
      {0.0F, 0.59F, -13.74F},
      {0.0F, 0.59F, -17.99F},
      {0.0F, 0.59F, -22.23F},
      {-0.59F, 0.59F, -26.48F},
      {-32.52F, 1.88F, -30.43F},
      {-31.58F, 4.1F, -34.05F},
      {-31.58F, 6.32F, -37.66F},
      {-45.03F, 8.7F, -41.16F},
      {-84.29F, 12.5F, -42.88F},
      {-123.56F, 16.56F, -41.95F},
      {-157.91F, 19.21F, -38.73F},
      {178.45F, 19.55F, -34.54F},
      {177.12F, 19.33F, -30.3F},
      {177.12F, 19.12F, -26.06F},
      {177.12F, 18.91F, -21.83F},
      {177.12F, 18.69F, -17.59F},
      {177.12F, 18.48F, -13.35F},
      {177.12F, 18.27F, -9.11F},
      {177.12F, 18.05F, -4.87F},
      {177.12F, 17.84F, -0.63F},
      {177.12F, 17.63F, 3.61F},
      {179.28F, 17.42F, 7.85F},
      {-180.0F, 17.42F, 12.09F},
      {-180.0F, 17.42F, 16.34F},
      {-180.0F, 17.42F, 20.58F},
      {-180.0F, 17.42F, 24.82F},
      {178.93F, 17.42F, 29.07F},
      {176.8F, 17.3F, 33.31F},
      {175.73F, 16.99F, 37.54F},
      {175.73F, 16.67F, 41.77F},
      {175.73F, 16.36F, 46.01F},
      {175.86F, 16.04F, 50.24F}
   };
   private static final float START_Y = 16.04F;
   private static final float START_Z = 50.24F;

   public ResourceLocation getModelResource(AAVPEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/aavp.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   private float getKeyframeValue(float t, int component) {
      int wrapRange = 100;
      float normalized = t / wrapRange * 50.0F;
      int idx1 = Mth.clamp((int)normalized, 0, 50);
      int idx2 = Mth.clamp(idx1 + 1, 0, 50);
      float frac = normalized - (int)normalized;
      float p1 = KEYFRAMES[idx1][component];
      float p2 = KEYFRAMES[idx2][component];
      if (component == 0) {
         float diff = p2 - p1;
         if (diff > 180.0F) {
            p2 -= 360.0F;
         } else if (diff < -180.0F) {
            p2 += 360.0F;
         }
      }

      return Mth.lerp(frac, p1, p2);
   }

   public float getBoneRotX(float t) {
      return this.getKeyframeValue(t, 0);
   }

   public float getBoneMoveY(float t) {
      return this.getKeyframeValue(t, 1) - 16.04F;
   }

   public float getBoneMoveZ(float t) {
      return this.getKeyframeValue(t, 2) - 50.24F;
   }
}

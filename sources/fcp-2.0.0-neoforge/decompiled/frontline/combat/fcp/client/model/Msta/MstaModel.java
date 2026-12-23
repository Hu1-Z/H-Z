package frontline.combat.fcp.client.model.Msta;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Msta.MstaEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class MstaModel extends VehicleModel<MstaEntity> {
   private static final String CANNON_WEAPON = "Main";
   private static final int TRACK_COUNT = 50;
   private static final int MAX_IDX = 50;
   private static final float[][] KEYFRAMES = new float[][]{
      {176.83F, 16.02F, 48.08F},
      {127.69F, 14.1F, 51.84F},
      {72.89F, 9.93F, 52.5F},
      {33.3F, 6.8F, 49.6F},
      {33.3F, 4.39F, 45.93F},
      {33.3F, 1.98F, 42.27F},
      {2.73F, 0.21F, 38.34F},
      {0.0F, 0.2F, 33.95F},
      {0.0F, 0.2F, 29.56F},
      {0.0F, 0.2F, 25.19F},
      {0.0F, 0.2F, 20.8F},
      {0.0F, 0.2F, 16.41F},
      {0.0F, 0.2F, 12.03F},
      {0.0F, 0.2F, 7.65F},
      {0.0F, 0.2F, 3.26F},
      {0.0F, 0.2F, -1.12F},
      {0.0F, 0.2F, -5.51F},
      {0.0F, 0.2F, -9.89F},
      {0.0F, 0.2F, -14.27F},
      {0.0F, 0.2F, -18.66F},
      {0.0F, 0.2F, -23.04F},
      {0.0F, 0.2F, -27.42F},
      {0.0F, 0.2F, -31.81F},
      {-36.13F, 1.21F, -35.97F},
      {-37.69F, 3.89F, -39.44F},
      {-37.69F, 6.57F, -42.91F},
      {-37.69F, 9.25F, -46.38F},
      {-75.27F, 12.58F, -49.05F},
      {-133.72F, 16.63F, -47.96F},
      {-179.56F, 17.99F, -43.96F},
      {177.84F, 17.84F, -39.58F},
      {177.9F, 17.68F, -35.2F},
      {178.01F, 17.52F, -30.82F},
      {178.13F, 17.37F, -26.44F},
      {178.24F, 17.23F, -22.06F},
      {178.3F, 17.1F, -17.67F},
      {178.41F, 16.97F, -13.29F},
      {178.52F, 16.86F, -8.91F},
      {178.64F, 16.74F, -4.52F},
      {178.7F, 16.64F, -0.14F},
      {178.81F, 16.55F, 4.24F},
      {178.92F, 16.46F, 8.63F},
      {179.04F, 16.38F, 13.01F},
      {179.09F, 16.31F, 17.39F},
      {179.21F, 16.24F, 21.78F},
      {179.32F, 16.19F, 26.15F},
      {179.43F, 16.14F, 30.54F},
      {179.49F, 16.1F, 34.93F},
      {179.6F, 16.06F, 39.3F},
      {179.72F, 16.04F, 43.69F},
      {176.83F, 16.02F, 48.08F}
   };
   private static final float START_Y = 16.02F;
   private static final float START_Z = 48.08F;

   public ResourceLocation getModelResource(MstaEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/msta.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<MstaEntity> collectTransform(String boneName) {
      return "BarrelOccilator".equals(boneName) ? this.barrelRecoil(0) : super.collectTransform(boneName);
   }

   private TransformContext<MstaEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Main".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.MSTA);
            }
         }
      };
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
      return this.getKeyframeValue(t, 1) - 16.02F;
   }

   public float getBoneMoveZ(float t) {
      return this.getKeyframeValue(t, 2) - 48.08F;
   }
}

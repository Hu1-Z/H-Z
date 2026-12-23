package frontline.combat.fcp.client.model.M109;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.M109.M109Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class M109Model extends VehicleModel<M109Entity> {
   private static final String CANNON_WEAPON = "Main";
   private static final int TRACK_COUNT = 50;
   private static final int MAX_IDX = 50;
   private static final float[][] KEYFRAMES = new float[][]{
      {-177.02F, 11.4F, -41.51F},
      {-118.82F, 9.48F, -44.74F},
      {-55.2F, 5.73F, -44.62F},
      {-26.48F, 3.63F, -41.37F},
      {-26.48F, 1.88F, -37.85F},
      {-6.8F, 0.25F, -34.28F},
      {0.0F, 0.2F, -30.35F},
      {0.0F, 0.2F, -26.41F},
      {0.0F, 0.2F, -22.47F},
      {0.0F, 0.2F, -18.53F},
      {0.0F, 0.2F, -14.59F},
      {0.0F, 0.2F, -10.65F},
      {0.0F, 0.2F, -6.71F},
      {0.0F, 0.2F, -2.77F},
      {0.0F, 0.2F, 1.16F},
      {0.0F, 0.2F, 5.1F},
      {0.0F, 0.2F, 9.04F},
      {0.0F, 0.2F, 12.98F},
      {0.0F, 0.2F, 16.92F},
      {0.0F, 0.2F, 20.86F},
      {0.0F, 0.2F, 24.79F},
      {0.0F, 0.2F, 28.74F},
      {17.32F, 0.59F, 32.62F},
      {17.32F, 1.76F, 36.39F},
      {17.32F, 2.93F, 40.15F},
      {17.32F, 4.11F, 43.9F},
      {54.98F, 6.01F, 47.24F},
      {108.91F, 9.76F, 47.81F},
      {162.84F, 12.41F, 45.1F},
      {-178.29F, 12.5F, 41.18F},
      {-178.22F, 12.38F, 37.25F},
      {-178.36F, 12.27F, 33.31F},
      {-178.42F, 12.16F, 29.38F},
      {-178.56F, 12.04F, 25.43F},
      {-178.62F, 11.95F, 21.5F},
      {-178.76F, 11.87F, 17.56F},
      {-178.89F, 11.78F, 13.63F},
      {-178.96F, 11.7F, 9.68F},
      {-179.09F, 11.64F, 5.75F},
      {-179.16F, 11.58F, 1.81F},
      {-179.3F, 11.53F, -2.13F},
      {-179.36F, 11.48F, -6.07F},
      {-179.5F, 11.44F, -10.0F},
      {-179.63F, 11.41F, -13.95F},
      {-179.7F, 11.39F, -17.88F},
      {-179.83F, 11.37F, -21.82F},
      {-179.9F, 11.36F, -25.76F},
      {179.97F, 11.36F, -29.7F},
      {179.9F, 11.36F, -33.63F},
      {179.77F, 11.37F, -37.58F},
      {-177.02F, 11.4F, -41.51F}
   };
   private static final float START_Y = 11.4F;
   private static final float START_Z = -41.51F;

   public ResourceLocation getModelResource(M109Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/m109.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<M109Entity> collectTransform(String boneName) {
      if (boneName.matches("wheelL\\d+")) {
         return (bone, vehicle, state) -> {
            float wheelRot = Mth.lerp(state.getPartialTick(), vehicle.getLeftWheelRotO(), vehicle.getLeftWheelRot());
            bone.setRotX(-1.5F * wheelRot);
         };
      } else if (boneName.matches("wheelR\\d+")) {
         return (bone, vehicle, state) -> {
            float wheelRot = Mth.lerp(state.getPartialTick(), vehicle.getRightWheelRotO(), vehicle.getRightWheelRot());
            bone.setRotX(-1.5F * wheelRot);
         };
      } else {
         return "BarrelOccilator".equals(boneName) ? this.barrelRecoil(0) : super.collectTransform(boneName);
      }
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
      return this.getKeyframeValue(t, 1) - 11.4F;
   }

   public float getBoneMoveZ(float t) {
      return this.getKeyframeValue(t, 2) - -41.51F;
   }

   private TransformContext<M109Entity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Main".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.M109);
            }
         }
      };
   }
}

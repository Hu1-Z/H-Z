package frontline.combat.fcp.client.model.Util;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.cache.object.GeoBone;

public final class CannonRecoilTransforms {
   private static final float REFERENCE_TICKS = 42.0F;

   public static String gunnerGunName(VehicleEntity vehicle) {
      return vehicle.getGunName(vehicle.computed().getTurretControllerIndex());
   }

   private CannonRecoilTransforms() {
   }

   @Nullable
   private static CannonRecoilTransforms.RecoilOffsets computeRecoilOffsets(VehicleEntity vehicle, CannonRecoilTransforms.Profile profile) {
      int recoilTime = vehicle.getCannonRecoilTime();
      if (recoilTime <= 0) {
         return null;
      }

      float force = Mth.clamp(vehicle.getCannonRecoilForce(), 0.0F, 2.0F);
      float progress = recoilTime / 42.0F;
      float slide = force * profile.slideMax * progress * progress;
      float kick = force * profile.kickMaxDeg * progress * progress * (float)Math.sin((Math.PI / 5) * (recoilTime - 2.5)) * (float) (Math.PI / 180.0);
      return new CannonRecoilTransforms.RecoilOffsets(slide, kick);
   }

   public static void apply(GeoBone bone, VehicleEntity vehicle, CannonRecoilTransforms.Profile profile) {
      ModelBoneTransforms.clearRecoilOffsets(bone);
      CannonRecoilTransforms.RecoilOffsets recoil = computeRecoilOffsets(vehicle, profile);
      if (recoil != null) {
         bone.setPosZ(recoil.slide);
         bone.setRotX(recoil.kick);
      }
   }

   public static void applyBarrelPitchAndRecoil(GeoBone bone, VehicleEntity vehicle, float modelTurretXRot, CannonRecoilTransforms.Profile profile) {
      applyBarrelPitchAndRecoil(bone, vehicle, modelTurretXRot, profile, null);
   }

   public static void applyBarrelPitchAndRecoil(
      GeoBone bone, VehicleEntity vehicle, float modelTurretXRot, CannonRecoilTransforms.Profile profile, @Nullable String requiredWeapon
   ) {
      float pitch = Mth.clamp(-modelTurretXRot, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0);
      bone.setRotX(pitch);
      bone.setPosZ(0.0F);
      if (requiredWeapon == null || requiredWeapon.equals(gunnerGunName(vehicle))) {
         CannonRecoilTransforms.RecoilOffsets recoil = computeRecoilOffsets(vehicle, profile);
         if (recoil != null) {
            bone.setPosZ(recoil.slide);
            bone.setRotX(pitch + recoil.kick);
         }
      }
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchBarrel(String boneName) {
      return matchBarrel(boneName, CannonRecoilTransforms.Profile.STANDARD);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchBarrel(String boneName, CannonRecoilTransforms.Profile profile) {
      return matchBarrelForWeapon(boneName, profile, null);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchBarrelForWeapon(
      String boneName, CannonRecoilTransforms.Profile profile, @Nullable String requiredWeapon
   ) {
      return !"barrel".equals(boneName) ? null : (geoBone, vehicle, state) -> {
         float turretXRot = Mth.lerp(state.getPartialTick(), vehicle.getTurretXRotO(), vehicle.getTurretXRot());
         applyBarrelPitchAndRecoil(geoBone, vehicle, turretXRot, profile, requiredWeapon);
      };
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> matchBarrelForWeapon(String boneName, @Nullable String requiredWeapon) {
      return matchBarrelForWeapon(boneName, CannonRecoilTransforms.Profile.STANDARD, requiredWeapon);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> match(String boneName, String bone) {
      return match(boneName, bone, CannonRecoilTransforms.Profile.STANDARD);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> match(String boneName, String bone, CannonRecoilTransforms.Profile profile) {
      return !bone.equals(boneName) ? null : (geoBone, vehicle, state) -> apply(geoBone, vehicle, profile);
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> weaponRecoil(
      String boneName, String bone, String weaponName, CannonRecoilTransforms.Profile profile
   ) {
      return !bone.equals(boneName) ? null : (geoBone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(geoBone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if (weaponName.equals(gunnerGunName(vehicle))) {
               apply(geoBone, vehicle, profile);
            }
         }
      };
   }

   @Nullable
   public static <T extends VehicleEntity & GeoAnimatable> TransformContext<T> weaponRecoil(String boneName, String bone, String weaponName) {
      return weaponRecoil(boneName, bone, weaponName, CannonRecoilTransforms.Profile.STANDARD);
   }

   public enum Profile {
      STANDARD(12.0F, 3.0F),
      HEAVY(40.0F, 3.0F),
      SIDETOSIDE(0.8F, 3.0F),
      FORWARDBACK(12.0F, 0.8F),
      LIGHT(3.0F, 0.8F),
      ARTILLERY(40.0F, 0.0F),
      M109(-40.0F, 0.0F),
      ABRAMS(4.0F, 0.0F),
      MSTA(-20.0F, 0.0F),
      VENA(20.0F, 0.0F);

      private final float slideMax;
      private final float kickMaxDeg;

      Profile(float slideMax, float kickMaxDeg) {
         this.slideMax = slideMax;
         this.kickMaxDeg = kickMaxDeg;
      }
   }

   private record RecoilOffsets(float slide, float kick) {
   }
}

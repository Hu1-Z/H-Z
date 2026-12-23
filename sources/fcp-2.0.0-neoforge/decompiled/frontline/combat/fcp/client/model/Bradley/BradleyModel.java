package frontline.combat.fcp.client.model.Bradley;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.sound.AtgmLauncherAnimation;
import frontline.combat.fcp.entity.vehicle.Bradley.BradleyEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class BradleyModel extends FCPVehicleModel<BradleyEntity> {
   private static final FCPTrackPath TRACK = BradleyTrackPaths.BRADLEY.reversed();
   private static final String CANNON_WEAPON = "Cannon";
   private static final float LAUNCHER_RAISED = -90.0F;

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK;
   }

   public ResourceLocation getModelResource(BradleyEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.variant() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BradleyEntity> collectTransform(String boneName) {
      if (!boneName.startsWith("WHE") && !boneName.startsWith("GUS")) {
         switch (boneName) {
            case "base":
               return null;
            case "BGM_elev":
               return (bone, vehicle, state) -> bone.setRotX(
                  Mth.clamp(-this.getTurretXRot(), vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch())
                     * (float) (Math.PI / 180.0)
                     * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick())
               );
            case "BGM_71":
               return (bone, vehicle, state) -> bone.setRotZ((float) (-Math.PI / 2) * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick()));
            case "dort":
               return (bone, vehicle, state) -> bone.setRotZ(
                  vehicle.isLinebacker() ? 0.0F : (float) (Math.PI / 2) * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick())
               );
            case "BGM_2":
               return (bone, vehicle, state) -> {
                  if (vehicle.isLinebacker()) {
                     bone.setRotZ((float) (-Math.PI / 2) * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick()));
                  } else {
                     bone.setHidden(vehicle.towAtMost(1));
                  }
               };
            case "BGM_3":
               return (bone, vehicle, state) -> bone.setHidden(vehicle.towAtMost(0));
            case "weaponstationturret":
               return super.collectTransform("passengerWeaponStationYaw");
            case "weaponstationbarrel":
               return super.collectTransform("passengerWeaponStationPitch");
            case "GUN":
               return (bone, vehicle, state) -> {
                  ModelBoneTransforms.clearRecoilOffsets(bone);
                  if (vehicle.getCannonRecoilTime() > 0) {
                     if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
                        CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.FORWARDBACK);
                     }
                  }
               };
            default:
               return super.collectTransform(boneName);
         }
      } else {
         return null;
      }
   }
}

package frontline.combat.fcp.client.model.T90M;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.T90M.T90MEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class T90MModel extends FCPVehicleModel<T90MEntity> {
   private static final FCPTrackPath TRACK_PATH = T90MTrackPaths.T90M.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(T90MEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.variant() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<T90MEntity> collectTransform(String boneName) {
      if (!boneName.startsWith("WHELL") && !boneName.matches("wh\\d+")) {
         return switch (boneName) {
            case "GUN" -> (bone, vehicle, state) -> {
               ModelBoneTransforms.clearRecoilOffsets(bone);
               if (vehicle.getCannonRecoilTime() > 0) {
                  if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
                     CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.ABRAMS);
                  }
               }
            };
            case "weaponstationturret" -> super.collectTransform("passengerWeaponStationYaw");
            case "weaponstationbarrel" -> super.collectTransform("passengerWeaponStationPitch");
            default -> super.collectTransform(boneName);
         };
      } else {
         return null;
      }
   }

   public void setCustomAnimations(T90MEntity vehicle, long instanceId, AnimationState<T90MEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

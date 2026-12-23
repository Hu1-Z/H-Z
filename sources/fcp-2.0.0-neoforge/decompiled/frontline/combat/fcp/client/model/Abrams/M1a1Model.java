package frontline.combat.fcp.client.model.Abrams;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Abrams.M1a1Entity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class M1a1Model extends FCPVehicleModel<M1a1Entity> {
   private static final FCPTrackPath TRACK_PATH = M1a1TrackPaths.M1A1.reversed().scaled(0.8F);

   public ResourceLocation getModelResource(M1a1Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.humveeName() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   @Nullable
   public TransformContext<M1a1Entity> collectTransform(String boneName) {
      if (boneName.equals("wheelL") || boneName.equals("wheelR")) {
         return null;
      } else if (boneName.equals("base")) {
         return null;
      } else if (boneName.equals("turret3")) {
         return (bone, vehicle, state) -> bone.setRotY(-vehicle.loaderAim(state.getPartialTick())[0] * (float) (Math.PI / 180.0));
      } else if (boneName.equals("barrel3")) {
         return (bone, vehicle, state) -> bone.setRotX(-vehicle.loaderAim(state.getPartialTick())[1] * (float) (Math.PI / 180.0));
      } else {
         return boneName.equals("STVOL") ? (bone, vehicle, state) -> {
            ModelBoneTransforms.clearRecoilOffsets(bone);
            if (vehicle.getCannonRecoilTime() > 0) {
               if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
                  CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.ABRAMS);
               }
            }
         } : super.collectTransform(boneName);
      }
   }

   public void setCustomAnimations(M1a1Entity vehicle, long instanceId, AnimationState<M1a1Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

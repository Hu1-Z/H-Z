package frontline.combat.fcp.client.model.Puma;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.sound.AtgmLauncherAnimation;
import frontline.combat.fcp.entity.vehicle.Puma.PumaEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class PumaModel extends FCPVehicleModel<PumaEntity> {
   private static final String CANNON_WEAPON = "Cannon";
   private static final float LID_OPEN = -100.0F;
   private static final float LID2_OPEN = 100.0F;
   private static final FCPTrackPath TRACK_PATH = PumaTrackPaths.PUMA.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(PumaEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + HumveeAttachments.vehicleName(animatable.getType()) + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<PumaEntity> collectTransform(String boneName) {
      switch (boneName) {
         case "base":
            return null;
         case "ATGM":
            return super.collectTransform("barrel");
         case "weaponstationturret":
            return super.collectTransform("passengerWeaponStationYaw");
         case "lid":
            return (bone, vehicle, state) -> bone.setRotX((float) (-Math.PI * 5.0 / 9.0) * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick()));
         case "lid2":
            return (bone, vehicle, state) -> bone.setRotX((float) (Math.PI * 5.0 / 9.0) * AtgmLauncherAnimation.openness(vehicle, state.getPartialTick()));
         case "rocket":
            return (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("ATGM", 1));
         case "rocket2":
            return (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("ATGM", 0));
         case "gun2":
            return (bone, vehicle, state) -> {
               ModelBoneTransforms.clearRecoilOffsets(bone);
               if (vehicle.getCannonRecoilTime() > 0) {
                  if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
                     CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.LIGHT);
                  }
               }
            };
         default:
            return super.collectTransform(boneName);
      }
   }
}

package frontline.combat.fcp.client.model.Type10;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Type10.Type10Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Type10Model extends FCPVehicleModel<Type10Entity> {
   public ResourceLocation getModelResource(Type10Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/type10.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return Type10TrackPaths.TYPE10.reversed();
   }

   @Nullable
   public TransformContext<Type10Entity> collectTransform(String boneName) {
      if (boneName.matches("Wheel[LR]\\d+")) {
         return super.collectTransform("w" + boneName.substring(1));
      }

      return switch (boneName) {
         case "GUN" -> (bone, vehicle, state) -> {
            ModelBoneTransforms.clearRecoilOffsets(bone);
            if (vehicle.getCannonRecoilTime() > 0 && "Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.ABRAMS);
            }
         };
         case "STVOlm2" -> {
            TransformContext<Type10Entity> yaw = super.collectTransform("passengerWeaponStationYaw");
            TransformContext<Type10Entity> pitch = super.collectTransform("passengerWeaponStationPitch");
            yield (bone, vehicle, state) -> {
               if (yaw != null) {
                  yaw.transform(bone, vehicle, state);
               }

               if (pitch != null) {
                  pitch.transform(bone, vehicle, state);
               }
            };
         }
         default -> super.collectTransform(boneName);
      };
   }
}

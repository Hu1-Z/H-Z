package frontline.combat.fcp.client.model.T72;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.T72.T72Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.GeoBone;

public class T72Model extends FCPVehicleModel<T72Entity> {
   private static final FCPTrackPath TRACK_PATH = T72TrackPaths.T72.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(T72Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.variant() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<T72Entity> collectTransform(String boneName) {
      return switch (boneName) {
         case "barrel2", "barrel3" -> super.collectTransform("barrel");
         case "GUN" -> this.recoil("Cannon", CannonRecoilTransforms.Profile.ABRAMS);
         case "GUN2" -> this.recoil("Autocannon", CannonRecoilTransforms.Profile.LIGHT);
         case "weaponstationturret" -> {
            TransformContext<T72Entity> yaw = super.collectTransform("passengerWeaponStationYaw");
            yield (bone, vehicle, state) -> {
               if (yaw != null) {
                  yaw.transform(bone, vehicle, state);
               }

               bone.setRotY(bone.getRotY() + bone.getInitialSnapshot().getRotY());
            };
         }
         case "weaponstationbarrel" -> {
            TransformContext<T72Entity> pitch = super.collectTransform("passengerWeaponStationPitch");
            yield (bone, vehicle, state) -> {
               if (pitch != null) {
                  pitch.transform(bone, vehicle, state);
               }

               GeoBone mount = bone.getParent();
               if (mount != null) {
                  bone.setRotX(bone.getRotX() * Mth.cos(mount.getInitialSnapshot().getRotY()));
               }
            };
         }
         default -> super.collectTransform(boneName);
      };
   }

   private TransformContext<T72Entity> recoil(String weapon, CannonRecoilTransforms.Profile profile) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if (weapon.equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, profile);
            }
         }
      };
   }
}

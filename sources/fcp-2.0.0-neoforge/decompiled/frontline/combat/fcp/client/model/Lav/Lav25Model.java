package frontline.combat.fcp.client.model.Lav;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Lav.Lav25Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class Lav25Model extends FCPVehicleModel<Lav25Entity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(Lav25Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + EntityType.getKey(animatable.getType()).getPath() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Lav25Entity> collectTransform(String boneName) {
      if ("BarrelOccilator".equals(boneName)) {
         return this.barrelRecoil(0);
      }

      if ("weaponstationbarrel".equals(boneName)) {
         TransformContext<Lav25Entity> yaw = super.collectTransform("passengerWeaponStationYaw");
         TransformContext<Lav25Entity> pitch = super.collectTransform("passengerWeaponStationPitch");
         return (bone, vehicle, state) -> {
            if (yaw != null) {
               yaw.transform(bone, vehicle, state);
            }

            if (pitch != null) {
               pitch.transform(bone, vehicle, state);
            }
         };
      }

      TransformContext<Lav25Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.534, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<Lav25Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }

   private TransformContext<Lav25Entity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.FORWARDBACK);
            }
         }
      };
   }
}

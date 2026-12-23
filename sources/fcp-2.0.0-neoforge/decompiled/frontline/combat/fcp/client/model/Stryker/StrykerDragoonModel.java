package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerDragoonEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerDragoonModel extends FCPVehicleModel<StrykerDragoonEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(StrykerDragoonEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_dragoon.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerDragoonEntity> collectTransform(String boneName) {
      TransformContext<StrykerDragoonEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.534, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      } else {
         TransformContext<StrykerDragoonEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
         if (wheels != null) {
            return wheels;
         } else {
            return "BarrelOccilator".equals(boneName) ? this.barrelRecoil(0) : super.collectTransform(boneName);
         }
      }
   }

   private TransformContext<StrykerDragoonEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.LIGHT);
            }
         }
      };
   }
}

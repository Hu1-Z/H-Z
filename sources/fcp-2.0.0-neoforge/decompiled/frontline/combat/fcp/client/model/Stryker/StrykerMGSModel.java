package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMGSEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerMGSModel extends FCPVehicleModel<StrykerMGSEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(StrykerMGSEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_mgs.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerMGSEntity> collectTransform(String boneName) {
      TransformContext<StrykerMGSEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.534, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      } else {
         TransformContext<StrykerMGSEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
         if (wheels != null) {
            return wheels;
         } else {
            return "BarrelOccilator".equals(boneName) ? this.barrelRecoil(0) : super.collectTransform(boneName);
         }
      }
   }

   private TransformContext<StrykerMGSEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.STANDARD);
            }
         }
      };
   }
}

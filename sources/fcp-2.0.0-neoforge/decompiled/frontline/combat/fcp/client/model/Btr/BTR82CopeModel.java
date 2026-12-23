package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82CopeEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BTR82CopeModel extends FCPVehicleModel<BTR82CopeEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BTR82CopeEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr82_cope.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR82CopeEntity> collectTransform(String boneName) {
      if ("BarrelOccilator".equals(boneName)) {
         return this.barrelRecoil(0);
      }

      TransformContext<BTR82CopeEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.626, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<BTR82CopeEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.626, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }

   private TransformContext<BTR82CopeEntity> barrelRecoil(int barrelIndex) {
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

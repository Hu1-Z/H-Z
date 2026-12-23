package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR80Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BTR80Model extends FCPVehicleModel<BTR80Entity> {
   public ResourceLocation getModelResource(BTR80Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr80.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR80Entity> collectTransform(String boneName) {
      TransformContext<BTR80Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.626, 30.0F, "WheelTurnL1", "WheelTurnL2", "WheelTurnR1", "WheelTurnR2"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<BTR80Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.626, "WheelL3", "WheelL4", "WheelR3", "WheelR2");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

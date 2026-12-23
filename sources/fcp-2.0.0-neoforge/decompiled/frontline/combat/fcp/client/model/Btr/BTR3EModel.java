package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR3EEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BTR3EModel extends FCPVehicleModel<BTR3EEntity> {
   public ResourceLocation getModelResource(BTR3EEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr3e.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR3EEntity> collectTransform(String boneName) {
      TransformContext<BTR3EEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.626, 30.0F, "WheelTurnL1", "WheelTurnL2", "WheelTurnR1", "WheelTurnR2"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<BTR3EEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.626, "WheelL3", "WheelL4", "WheelR3", "WheelR2");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

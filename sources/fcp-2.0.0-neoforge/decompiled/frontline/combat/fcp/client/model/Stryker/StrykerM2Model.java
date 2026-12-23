package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerM2Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerM2Model extends FCPVehicleModel<StrykerM2Entity> {
   public ResourceLocation getModelResource(StrykerM2Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_m2.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerM2Entity> collectTransform(String boneName) {
      TransformContext<StrykerM2Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.534, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<StrykerM2Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

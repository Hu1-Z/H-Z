package frontline.combat.fcp.client.model.Uaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UAZModel extends VehicleModel<UAZEntity> {
   public ResourceLocation getModelResource(UAZEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uaz.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UAZEntity> collectTransform(String boneName) {
      TransformContext<UAZEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.406, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<UAZEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.406, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

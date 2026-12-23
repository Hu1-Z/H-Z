package frontline.combat.fcp.client.model.Ural;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Ural.UralGradEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UralGradModel extends VehicleModel<UralGradEntity> {
   public ResourceLocation getModelResource(UralGradEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ural_grad.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   @Nullable
   public TransformContext<UralGradEntity> collectTransform(String boneName) {
      TransformContext<UralGradEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.586, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<UralGradEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.586, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.Toyota;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxBMPEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class ToyotaHiluxBMPModel extends VehicleModel<ToyotaHiluxBMPEntity> {
   public ResourceLocation getModelResource(ToyotaHiluxBMPEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/toyota_hilux_bmp.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<ToyotaHiluxBMPEntity> collectTransform(String boneName) {
      TransformContext<ToyotaHiluxBMPEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.392, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<ToyotaHiluxBMPEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.392, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

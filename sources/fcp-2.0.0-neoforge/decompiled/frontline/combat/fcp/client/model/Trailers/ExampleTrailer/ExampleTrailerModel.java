package frontline.combat.fcp.client.model.Trailers.ExampleTrailer;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Trailers.ExampleTrailer.ExampleTrailerEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class ExampleTrailerModel extends FCPVehicleModel<ExampleTrailerEntity> {
   public ResourceLocation getModelResource(ExampleTrailerEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/lav25.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<ExampleTrailerEntity> collectTransform(String boneName) {
      TransformContext<ExampleTrailerEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.534, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<ExampleTrailerEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

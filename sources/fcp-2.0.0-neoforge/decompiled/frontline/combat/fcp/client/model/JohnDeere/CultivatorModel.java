package frontline.combat.fcp.client.model.JohnDeere;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.JohnDeere.CultivatorEntity;
import frontline.combat.fcp.entity.vehicle.Trailers.AbstractTrailerEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class CultivatorModel extends FCPVehicleModel<CultivatorEntity> {
   public ResourceLocation getModelResource(CultivatorEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/cultivator.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<CultivatorEntity> collectTransform(String boneName) {
      TransformContext<CultivatorEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.659, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<CultivatorEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.659, "WheelL0", "WheelR0");
      if (wheels != null) {
         return wheels;
      }

      TransformContext<CultivatorEntity> rotors = WheelRotationTransforms.rollingWhile(
         boneName, 0.406, AbstractTrailerEntity::towedForWork, "animation", "animation2"
      );
      return rotors != null ? rotors : super.collectTransform(boneName);
   }
}

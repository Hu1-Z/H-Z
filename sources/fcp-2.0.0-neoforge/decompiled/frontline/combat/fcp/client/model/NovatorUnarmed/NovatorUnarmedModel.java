package frontline.combat.fcp.client.model.NovatorUnarmed;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.NovatorUnarmed.NovatorUnarmedEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class NovatorUnarmedModel extends FCPVehicleModel<NovatorUnarmedEntity> {
   public ResourceLocation getModelResource(NovatorUnarmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/novator_unarmed.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<NovatorUnarmedEntity> collectTransform(String boneName) {
      TransformContext<NovatorUnarmedEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.621, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<NovatorUnarmedEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.621, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

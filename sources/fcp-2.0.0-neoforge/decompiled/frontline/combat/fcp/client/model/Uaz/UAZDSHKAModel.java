package frontline.combat.fcp.client.model.Uaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZDSHKAEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UAZDSHKAModel extends VehicleModel<UAZDSHKAEntity> {
   public ResourceLocation getModelResource(UAZDSHKAEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uaz_dshka.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UAZDSHKAEntity> collectTransform(String boneName) {
      TransformContext<UAZDSHKAEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.406, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<UAZDSHKAEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.406, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

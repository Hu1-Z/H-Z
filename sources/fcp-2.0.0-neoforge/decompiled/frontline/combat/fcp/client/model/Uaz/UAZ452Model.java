package frontline.combat.fcp.client.model.Uaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZ452Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UAZ452Model extends VehicleModel<UAZ452Entity> {
   public ResourceLocation getModelResource(UAZ452Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uaz_452.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UAZ452Entity> collectTransform(String boneName) {
      TransformContext<UAZ452Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.375, 30.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<UAZ452Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.375, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

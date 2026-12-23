package frontline.combat.fcp.client.model.Gaz66;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Gaz66.Gaz66Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Gaz66Model extends VehicleModel<Gaz66Entity> {
   public ResourceLocation getModelResource(Gaz66Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/gaz66.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Gaz66Entity> collectTransform(String boneName) {
      TransformContext<Gaz66Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.5, 30.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<Gaz66Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.5, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

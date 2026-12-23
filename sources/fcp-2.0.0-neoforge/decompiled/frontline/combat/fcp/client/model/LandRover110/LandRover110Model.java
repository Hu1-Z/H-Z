package frontline.combat.fcp.client.model.LandRover110;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.LandRover110.LandRover110Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class LandRover110Model extends VehicleModel<LandRover110Entity> {
   public ResourceLocation getModelResource(LandRover110Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/landrover_110.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<LandRover110Entity> collectTransform(String boneName) {
      TransformContext<LandRover110Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.425, 30.0F, "WHELL", "WHELL2");
      if (turn != null) {
         return turn;
      }

      TransformContext<LandRover110Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.425, "WHELL3", "WHELL4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.Kozak;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Kozak.Kozak2m1Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Kozak2m1Model extends FCPVehicleModel<Kozak2m1Entity> {
   public ResourceLocation getModelResource(Kozak2m1Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/kozak2m1.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Kozak2m1Entity> collectTransform(String boneName) {
      TransformContext<Kozak2m1Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.43, 30.0F, "whell", "whell2");
      if (steer != null) {
         return steer;
      }

      TransformContext<Kozak2m1Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.43, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

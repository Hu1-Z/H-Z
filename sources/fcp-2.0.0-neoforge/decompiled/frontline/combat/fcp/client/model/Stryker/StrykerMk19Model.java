package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMk19Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerMk19Model extends FCPVehicleModel<StrykerMk19Entity> {
   public ResourceLocation getModelResource(StrykerMk19Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_mk19.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerMk19Entity> collectTransform(String boneName) {
      TransformContext<StrykerMk19Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.534, 30.0F, "wheRR", "wheRR2", "wheRR3", "wheRR4");
      if (steer != null) {
         return steer;
      }

      TransformContext<StrykerMk19Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "wheRR5", "wheRR6", "wheRR7", "wheRR8");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

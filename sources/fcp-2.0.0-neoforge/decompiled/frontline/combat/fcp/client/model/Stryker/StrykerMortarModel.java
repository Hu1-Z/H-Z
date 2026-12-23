package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerMortarEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerMortarModel extends VehicleModel<StrykerMortarEntity> {
   public ResourceLocation getModelResource(StrykerMortarEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_mortar.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerMortarEntity> collectTransform(String boneName) {
      TransformContext<StrykerMortarEntity> wheels = WheelRotationTransforms.matchAny(
         boneName, 0.534, "wheRR", "wheRR2", "wheRR3", "wheRR4", "wheRR5", "wheRR6", "wheRR7", "wheRR8"
      );
      if (wheels != null) {
         return wheels;
      } else if ("turret2".equals(boneName)) {
         return (bone, vehicle, state) -> bone.setRotY(vehicle.mgYawDeg(state.getPartialTick()) * (float) (Math.PI / 180.0));
      } else {
         return "barrel2".equals(boneName)
            ? (bone, vehicle, state) -> bone.setRotX(vehicle.mgPitchDeg(state.getPartialTick()) * (float) (Math.PI / 180.0))
            : super.collectTransform(boneName);
      }
   }
}

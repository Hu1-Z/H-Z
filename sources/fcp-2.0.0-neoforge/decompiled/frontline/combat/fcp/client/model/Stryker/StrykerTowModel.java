package frontline.combat.fcp.client.model.Stryker;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Stryker.StrykerTowEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StrykerTowModel extends VehicleModel<StrykerTowEntity> {
   public ResourceLocation getModelResource(StrykerTowEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stryker_tow.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StrykerTowEntity> collectTransform(String boneName) {
      TransformContext<StrykerTowEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.534, 30.0F, "wheRR", "wheRR2", "wheRR3", "wheRR4");
      if (steer != null) {
         return steer;
      } else {
         TransformContext<StrykerTowEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.534, "wheRR5", "wheRR6", "wheRR7", "wheRR8");
         if (wheels != null) {
            return wheels;
         } else if ("missile1".equals(boneName)) {
            return (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("TOW", 1));
         } else {
            return "missile2".equals(boneName) ? (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("TOW", 0)) : super.collectTransform(boneName);
         }
      }
   }
}

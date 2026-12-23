package frontline.combat.fcp.client.model.Pantsir;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Pantsir.PantsirEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class PantsirModel extends FCPVehicleModel<PantsirEntity> {
   public ResourceLocation getModelResource(PantsirEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/pantsir_s1.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<PantsirEntity> collectTransform(String boneName) {
      TransformContext<PantsirEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.494, 30.0F, "whell2", "whell6", "whell7", "whell8");
      if (steer != null) {
         return steer;
      }

      TransformContext<PantsirEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.494, "whell3", "whell9", "whell4", "whell5");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

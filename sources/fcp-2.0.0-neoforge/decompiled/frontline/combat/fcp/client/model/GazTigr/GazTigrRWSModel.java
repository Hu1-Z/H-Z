package frontline.combat.fcp.client.model.GazTigr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrRWSEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GazTigrRWSModel extends FCPVehicleModel<GazTigrRWSEntity> {
   public ResourceLocation getModelResource(GazTigrRWSEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/gaz_tigr_rws.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<GazTigrRWSEntity> collectTransform(String boneName) {
      TransformContext<GazTigrRWSEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.5155, 30.0F, "wheelL0Turn", "wheelR0Turn");
      if (turn != null) {
         return turn;
      }

      TransformContext<GazTigrRWSEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.5155, "wheelL0", "wheelR0");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

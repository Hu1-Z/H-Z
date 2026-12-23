package frontline.combat.fcp.client.model.GazTigr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrGLEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GazTigrGLModel extends FCPVehicleModel<GazTigrGLEntity> {
   public ResourceLocation getModelResource(GazTigrGLEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/gaz_tigr_gl.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<GazTigrGLEntity> collectTransform(String boneName) {
      TransformContext<GazTigrGLEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.4168, 30.0F, "wheelL0Turn", "wheelR0Turn");
      if (turn != null) {
         return turn;
      }

      TransformContext<GazTigrGLEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.4168, "wheelL0", "wheelR0");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

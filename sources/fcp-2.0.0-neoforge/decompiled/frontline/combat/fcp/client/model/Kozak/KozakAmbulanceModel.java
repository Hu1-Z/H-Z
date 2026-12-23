package frontline.combat.fcp.client.model.Kozak;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Kozak.KozakAmbulanceEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class KozakAmbulanceModel extends FCPVehicleModel<KozakAmbulanceEntity> {
   public ResourceLocation getModelResource(KozakAmbulanceEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/kozak_ambulance.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<KozakAmbulanceEntity> collectTransform(String boneName) {
      TransformContext<KozakAmbulanceEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.43, 30.0F, "whell", "whell2");
      if (steer != null) {
         return steer;
      }

      TransformContext<KozakAmbulanceEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.43, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.JohnDeere;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.JohnDeere.JohnDeereEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class JohnDeereModel extends FCPVehicleModel<JohnDeereEntity> {
   public ResourceLocation getModelResource(JohnDeereEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/john_deere.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<JohnDeereEntity> collectTransform(String boneName) {
      TransformContext<JohnDeereEntity> wheels = WheelRotationTransforms.matchWheels(
         boneName, WheelRotationTransforms.steered(1.081, 30.0F, "WheelL0Turn", "WheelR0Turn"), WheelRotationTransforms.rolling(1.363, "WheelL0", "WheelR0")
      );
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

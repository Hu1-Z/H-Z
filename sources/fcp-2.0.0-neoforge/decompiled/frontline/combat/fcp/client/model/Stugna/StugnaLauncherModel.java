package frontline.combat.fcp.client.model.Stugna;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Stugna.StugnaLauncherEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class StugnaLauncherModel extends FCPVehicleModel<StugnaLauncherEntity> {
   public ResourceLocation getModelResource(StugnaLauncherEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/stugna_launcher.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<StugnaLauncherEntity> collectTransform(String boneName) {
      return "missile".equals(boneName) ? (bone, vehicle, animationState) -> bone.setHidden(!vehicle.isLoaded()) : super.collectTransform(boneName);
   }
}

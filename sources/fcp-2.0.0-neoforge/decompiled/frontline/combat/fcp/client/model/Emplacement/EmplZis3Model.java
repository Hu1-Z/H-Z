package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplZis3Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class EmplZis3Model extends FCPVehicleModel<EmplZis3Entity> {
   public ResourceLocation getModelResource(EmplZis3Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_zis3.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplZis3Entity> collectTransform(String boneName) {
      return "breach".equals(boneName) ? (bone, vehicle, animationState) -> bone.setPosY(vehicle.isLoaded() ? 0.0F : -2.4F) : super.collectTransform(boneName);
   }
}

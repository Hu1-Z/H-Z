package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplTowEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class EmplTowModel extends FCPVehicleModel<EmplTowEntity> {
   public ResourceLocation getModelResource(EmplTowEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_tow.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplTowEntity> collectTransform(String boneName) {
      return "Magazine".equals(boneName) ? (bone, vehicle, animationState) -> bone.setHidden(!vehicle.isLoaded()) : super.collectTransform(boneName);
   }
}

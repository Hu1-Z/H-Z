package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplKornetEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class EmplKornetModel extends FCPVehicleModel<EmplKornetEntity> {
   public ResourceLocation getModelResource(EmplKornetEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_kornet.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplKornetEntity> collectTransform(String boneName) {
      return "Magazine".equals(boneName) ? (bone, vehicle, animationState) -> bone.setHidden(!vehicle.isLoaded()) : super.collectTransform(boneName);
   }
}

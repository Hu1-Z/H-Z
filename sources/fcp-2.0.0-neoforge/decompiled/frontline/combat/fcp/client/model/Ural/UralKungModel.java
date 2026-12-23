package frontline.combat.fcp.client.model.Ural;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Ural.UralKungEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UralKungModel extends FCPVehicleModel<UralKungEntity> {
   public ResourceLocation getModelResource(UralKungEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ural_kung.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UralKungEntity> collectTransform(String boneName) {
      TransformContext<UralKungEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.586, 30.0F, "whell", "whell2");
      if (steer != null) {
         return steer;
      }

      TransformContext<UralKungEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.586, "whell3", "whell4", "whell5", "whell6");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.Kamaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazKungEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class KamazKungModel extends FCPVehicleModel<KamazKungEntity> {
   public ResourceLocation getModelResource(KamazKungEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/kamaz_kung.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<KamazKungEntity> collectTransform(String boneName) {
      TransformContext<KamazKungEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.494, 30.0F, "whell", "whell4");
      if (steer != null) {
         return steer;
      }

      TransformContext<KamazKungEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.494, "whell2", "whell5", "whell3", "whell6");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

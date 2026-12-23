package frontline.combat.fcp.client.model.Brdm;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Brdm.Brdm2Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class Brdm2Model extends FCPVehicleModel<Brdm2Entity> {
   public ResourceLocation getModelResource(Brdm2Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + EntityType.getKey(a.getType()).getPath() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Brdm2Entity> collectTransform(String boneName) {
      TransformContext<Brdm2Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.52, 30.0F, "WheelTurnR2", "WheelTurnR3");
      if (steer != null) {
         return steer;
      }

      TransformContext<Brdm2Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.52, "WheelTurnR1", "WheelTurnR4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

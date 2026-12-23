package frontline.combat.fcp.client.model.Novator;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Novator.NovatorEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class NovatorModel extends FCPVehicleModel<NovatorEntity> {
   public ResourceLocation getModelResource(NovatorEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + EntityType.getKey(animatable.getType()).getPath() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<NovatorEntity> collectTransform(String boneName) {
      TransformContext<NovatorEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.621, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      } else {
         TransformContext<NovatorEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.621, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
         if (wheels != null) {
            return wheels;
         } else {
            return "missile".equals(boneName) ? (bone, vehicle, state) -> bone.setHidden(vehicle.launcherTubeOff()) : super.collectTransform(boneName);
         }
      }
   }
}

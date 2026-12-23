package frontline.combat.fcp.client.model.Toyota;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxSpg9Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class ToyotaHiluxSpg9Model extends VehicleModel<ToyotaHiluxSpg9Entity> {
   public ResourceLocation getModelResource(ToyotaHiluxSpg9Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + EntityType.getKey(animatable.getType()).getPath() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<ToyotaHiluxSpg9Entity> collectTransform(String boneName) {
      TransformContext<ToyotaHiluxSpg9Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.392, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      } else {
         TransformContext<ToyotaHiluxSpg9Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.392, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
         if (wheels != null) {
            return wheels;
         } else {
            return "missile".equals(boneName) ? (bone, vehicle, state) -> bone.setHidden(vehicle.launcherTubeOff()) : super.collectTransform(boneName);
         }
      }
   }
}

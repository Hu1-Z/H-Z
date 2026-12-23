package frontline.combat.fcp.client.model.Komatsu;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Komatsu.KomatsuLavEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class KomatsuLavModel extends FCPVehicleModel<KomatsuLavEntity> {
   private static final double WHEEL_RADIUS = 0.586;

   public ResourceLocation getModelResource(KomatsuLavEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + EntityType.getKey(animatable.getType()).getPath() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<KomatsuLavEntity> collectTransform(String boneName) {
      if (boneName.equals("wheel") || boneName.equals("wheel2")) {
         TransformContext<KomatsuLavEntity> steer = WheelRotationTransforms.matchTurn(boneName, boneName, 0.586, 30.0F);
         TransformContext<KomatsuLavEntity> roll = WheelRotationTransforms.match(boneName, boneName, 0.586, WheelRotationTransforms.SpinAxis.X, false);
         return (bone, vehicle, state) -> {
            steer.transform(bone, vehicle, state);
            roll.transform(bone, vehicle, state);
         };
      } else {
         return !boneName.equals("wheel5") && !boneName.equals("wheel6")
            ? super.collectTransform(boneName)
            : WheelRotationTransforms.match(boneName, boneName, 0.586, WheelRotationTransforms.SpinAxis.X, false);
      }
   }
}

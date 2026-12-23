package frontline.combat.fcp.client.model.Type73;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class Type73Model extends VehicleModel<HumveeUnarmedEntity> {
   private static final double WHEEL_RADIUS = 0.388;

   public ResourceLocation getModelResource(HumveeUnarmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.humveeName() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<HumveeUnarmedEntity> collectTransform(String boneName) {
      TransformContext<HumveeUnarmedEntity> front = WheelRotationTransforms.matchAnyTurn(boneName, 0.388, 30.0F, "wheel_fl", "wheel_fr");
      if (front != null) {
         return front;
      }

      TransformContext<HumveeUnarmedEntity> rear = WheelRotationTransforms.matchAny(boneName, 0.388, "wheel_rl", "wheel_rr");
      return rear != null ? rear : super.collectTransform(boneName);
   }

   public void setCustomAnimations(HumveeUnarmedEntity vehicle, long instanceId, AnimationState<HumveeUnarmedEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

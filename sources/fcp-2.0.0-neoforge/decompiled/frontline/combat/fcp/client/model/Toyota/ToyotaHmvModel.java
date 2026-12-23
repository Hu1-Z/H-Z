package frontline.combat.fcp.client.model.Toyota;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class ToyotaHmvModel extends VehicleModel<HumveeUnarmedEntity> {
   private static final double WHEEL_RADIUS = 0.47;

   public ResourceLocation getModelResource(HumveeUnarmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/toyota_hmv.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<HumveeUnarmedEntity> collectTransform(String boneName) {
      TransformContext<HumveeUnarmedEntity> front = WheelRotationTransforms.matchAnyTurn(boneName, 0.47, 30.0F, "wheel", "wheel3");
      if (front != null) {
         return (bone, vehicle, state) -> {
            front.transform(bone, vehicle, state);
            bone.setRotY(bone.getRotY() + (float) Math.PI);
         };
      }

      TransformContext<HumveeUnarmedEntity> rear = WheelRotationTransforms.matchAny(boneName, 0.47, "wheel2", "wheel4");
      return rear != null ? rear : super.collectTransform(boneName);
   }

   public void setCustomAnimations(HumveeUnarmedEntity vehicle, long instanceId, AnimationState<HumveeUnarmedEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

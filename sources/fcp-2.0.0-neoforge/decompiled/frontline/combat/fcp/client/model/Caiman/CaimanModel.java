package frontline.combat.fcp.client.model.Caiman;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class CaimanModel extends VehicleModel<HumveeUnarmedEntity> {
   private static final double WHEEL_RADIUS = 0.635;

   public ResourceLocation getModelResource(HumveeUnarmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.humveeName() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<HumveeUnarmedEntity> collectTransform(String boneName) {
      TransformContext<HumveeUnarmedEntity> front = WheelRotationTransforms.matchAnyTurn(boneName, 0.635, 30.0F, "whell", "whell2");
      if (front != null) {
         return front;
      }

      TransformContext<HumveeUnarmedEntity> rear = WheelRotationTransforms.matchAny(boneName, 0.635, "whell3", "whell4", "whell5", "whell6");
      return rear != null ? rear : super.collectTransform(boneName);
   }

   public void setCustomAnimations(HumveeUnarmedEntity vehicle, long instanceId, AnimationState<HumveeUnarmedEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

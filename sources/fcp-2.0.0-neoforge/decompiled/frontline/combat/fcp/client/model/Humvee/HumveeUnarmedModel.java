package frontline.combat.fcp.client.model.Humvee;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Humvee.HumveeUnarmedEntity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;

public class HumveeUnarmedModel extends VehicleModel<HumveeUnarmedEntity> {
   public ResourceLocation getModelResource(HumveeUnarmedEntity animatable) {
      String name = animatable.humveeName();
      String path = "hmmwv_asrad".equals(name) ? "geo/" + name + ".json" : "geo/" + name + ".geo.json";
      return ResourceLocation.fromNamespaceAndPath("fcp", path);
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<HumveeUnarmedEntity> collectTransform(String boneName) {
      TransformContext<HumveeUnarmedEntity> front = WheelRotationTransforms.matchAnyTurn(boneName, 0.462, 30.0F, "whell1", "whell2");
      if (front != null) {
         return front;
      }

      TransformContext<HumveeUnarmedEntity> rear = WheelRotationTransforms.matchAny(boneName, 0.462, "whell3", "whell4");
      return rear != null ? rear : super.collectTransform(boneName);
   }

   public void setCustomAnimations(HumveeUnarmedEntity vehicle, long instanceId, AnimationState<HumveeUnarmedEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

package frontline.combat.fcp.client.model.ManHx58;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.ManHx58.ManHx58Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class ManHx58Model extends FCPVehicleModel<ManHx58Entity> {
   public ResourceLocation getModelResource(ManHx58Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/man_hx58.geo.json");
   }

   public void setCustomAnimations(ManHx58Entity vehicle, long instanceId, AnimationState<ManHx58Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("tent2").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTent()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<ManHx58Entity> collectTransform(String boneName) {
      TransformContext<ManHx58Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.6562, 30.0F, "wheel", "wheel4");
      if (steer != null) {
         return steer;
      }

      TransformContext<ManHx58Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.6562, "wheel2", "wheel3", "wheel5", "wheel6");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

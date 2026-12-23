package frontline.combat.fcp.client.model.ManHx60;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.ManHx60.ManHx60Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class ManHx60Model extends FCPVehicleModel<ManHx60Entity> {
   public ResourceLocation getModelResource(ManHx60Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/man_hx60.geo.json");
   }

   public void setCustomAnimations(ManHx60Entity vehicle, long instanceId, AnimationState<ManHx60Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("tent unwear").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTent()));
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
   public TransformContext<ManHx60Entity> collectTransform(String boneName) {
      TransformContext<ManHx60Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.6562, 30.0F, "wheel", "wheel4");
      if (steer != null) {
         return steer;
      }

      TransformContext<ManHx60Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.6562, "wheel3", "wheel6");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

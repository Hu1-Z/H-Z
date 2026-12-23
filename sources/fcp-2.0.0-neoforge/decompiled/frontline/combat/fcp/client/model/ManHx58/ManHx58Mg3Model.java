package frontline.combat.fcp.client.model.ManHx58;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.ManHx58.ManHx58Mg3Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class ManHx58Mg3Model extends FCPVehicleModel<ManHx58Mg3Entity> {
   public ResourceLocation getModelResource(ManHx58Mg3Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/man_hx58_mg3.geo.json");
   }

   public void setCustomAnimations(ManHx58Mg3Entity vehicle, long instanceId, AnimationState<ManHx58Mg3Entity> animationState) {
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
   public TransformContext<ManHx58Mg3Entity> collectTransform(String boneName) {
      TransformContext<ManHx58Mg3Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.6562, 30.0F, "wheel", "wheel4");
      if (steer != null) {
         return steer;
      }

      TransformContext<ManHx58Mg3Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.6562, "wheel2", "wheel3", "wheel5", "wheel6");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

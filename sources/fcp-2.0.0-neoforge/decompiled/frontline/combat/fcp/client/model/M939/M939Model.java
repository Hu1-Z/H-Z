package frontline.combat.fcp.client.model.M939;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.M939.M939Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class M939Model extends FCPVehicleModel<M939Entity> {
   public ResourceLocation getModelResource(M939Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/m939.geo.json");
   }

   public void setCustomAnimations(M939Entity vehicle, long instanceId, AnimationState<M939Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("tent").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTent()));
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
   public TransformContext<M939Entity> collectTransform(String boneName) {
      TransformContext<M939Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.7, 30.0F, "WheelLTurn5", "WheelLTurn6");
      if (steer != null) {
         return steer;
      }

      TransformContext<M939Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.7, "WheelLTurn7", "WheelLTurn2", "WheelLTurn3", "WheelLTurn4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

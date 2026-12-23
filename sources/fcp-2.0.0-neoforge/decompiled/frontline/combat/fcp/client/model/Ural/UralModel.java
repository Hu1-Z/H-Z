package frontline.combat.fcp.client.model.Ural;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Ural.UralEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class UralModel extends VehicleModel<UralEntity> {
   public void setCustomAnimations(UralEntity vehicle, long instanceId, AnimationState<UralEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("TENTY").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTent()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(UralEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ural.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   @Nullable
   public TransformContext<UralEntity> collectTransform(String boneName) {
      TransformContext<UralEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.586, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<UralEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.586, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

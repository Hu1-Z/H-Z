package frontline.combat.fcp.client.model.Fmtv4x4;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Fmtv4x4.FMTV4x4Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class FMTV4x4Model extends VehicleModel<FMTV4x4Entity> {
   public ResourceLocation getModelResource(FMTV4x4Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/fmtv_4x4.geo.json");
   }

   public void setCustomAnimations(FMTV4x4Entity vehicle, long instanceId, AnimationState<FMTV4x4Entity> animationState) {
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
      return true;
   }

   @Nullable
   public TransformContext<FMTV4x4Entity> collectTransform(String boneName) {
      TransformContext<FMTV4x4Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.585, 30.0F, "wheelL0Turn", "wheelR0Turn");
      if (turn != null) {
         return turn;
      }

      TransformContext<FMTV4x4Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.585, "wheelL1", "wheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

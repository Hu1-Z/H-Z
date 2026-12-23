package frontline.combat.fcp.client.model.Fmtv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Fmtv.FMTVEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class FMTVModel extends VehicleModel<FMTVEntity> {
   public ResourceLocation getModelResource(FMTVEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/fmtv.geo.json");
   }

   public void setCustomAnimations(FMTVEntity vehicle, long instanceId, AnimationState<FMTVEntity> animationState) {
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
   public TransformContext<FMTVEntity> collectTransform(String boneName) {
      TransformContext<FMTVEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.585, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<FMTVEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.585, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

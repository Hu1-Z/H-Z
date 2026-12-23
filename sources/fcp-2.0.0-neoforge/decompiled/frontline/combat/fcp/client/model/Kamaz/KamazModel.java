package frontline.combat.fcp.client.model.Kamaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class KamazModel extends FCPVehicleModel<KamazEntity> {
   public ResourceLocation getModelResource(KamazEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/kamaz.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return true;
   }

   public void setCustomAnimations(KamazEntity vehicle, long instanceId, AnimationState<KamazEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("pehota2").ifPresent(b -> setHiddenDeep(b, !vehicle.hasTent()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   @Nullable
   public TransformContext<KamazEntity> collectTransform(String boneName) {
      TransformContext<KamazEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.494, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<KamazEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.494, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.Uaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZ3303Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class UAZ3303Model extends VehicleModel<UAZ3303Entity> {
   public void setCustomAnimations(UAZ3303Entity vehicle, long instanceId, AnimationState<UAZ3303Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("tent").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTent()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(UAZ3303Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uaz_3303.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UAZ3303Entity> collectTransform(String boneName) {
      TransformContext<UAZ3303Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.375, 30.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<UAZ3303Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.375, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

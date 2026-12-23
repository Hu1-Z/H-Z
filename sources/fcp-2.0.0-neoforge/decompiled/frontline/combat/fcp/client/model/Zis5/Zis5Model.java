package frontline.combat.fcp.client.model.Zis5;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Zis5.Zis5Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Zis5Model extends VehicleModel<Zis5Entity> {
   public void setCustomAnimations(Zis5Entity vehicle, long instanceId, AnimationState<Zis5Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("T").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTentFrame()));
      this.getBone("TENT2").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasTentCanvas()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(Zis5Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/zis5.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Zis5Entity> collectTransform(String boneName) {
      TransformContext<Zis5Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.4375, 30.0F, "Whell", "Whell3");
      if (turn != null) {
         return turn;
      }

      TransformContext<Zis5Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.4375, "Whell2", "Whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

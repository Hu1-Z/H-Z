package frontline.combat.fcp.client.model.Littlebird;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class LittlebirdModel extends VehicleModel<LittlebirdEntity> {
   public ResourceLocation getModelResource(LittlebirdEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/littlebird.geo.json");
   }

   public void setCustomAnimations(LittlebirdEntity vehicle, long instanceId, AnimationState<LittlebirdEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("door toggle").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasDoors()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   @Nullable
   public TransformContext<LittlebirdEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

package frontline.combat.fcp.client.model.Littlebird;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdArmedEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class LittlebirdArmedModel extends VehicleModel<LittlebirdArmedEntity> {
   public ResourceLocation getModelResource(LittlebirdArmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/littlebird_armed.geo.json");
   }

   public void setCustomAnimations(LittlebirdArmedEntity vehicle, long instanceId, AnimationState<LittlebirdArmedEntity> animationState) {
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
   public TransformContext<LittlebirdArmedEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         case "BarrelRotationController1", "BarrelRotationController2" -> (bone, vehicle, state) -> bone.setRotZ(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRot0(), vehicle.getBarrelRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

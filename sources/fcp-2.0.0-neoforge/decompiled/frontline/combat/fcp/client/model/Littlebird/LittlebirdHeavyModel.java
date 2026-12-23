package frontline.combat.fcp.client.model.Littlebird;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Littlebird.LittlebirdHeavyEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class LittlebirdHeavyModel extends VehicleModel<LittlebirdHeavyEntity> {
   public ResourceLocation getModelResource(LittlebirdHeavyEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/littlebird_heavy.geo.json");
   }

   public void setCustomAnimations(LittlebirdHeavyEntity vehicle, long instanceId, AnimationState<LittlebirdHeavyEntity> animationState) {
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
   public TransformContext<LittlebirdHeavyEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         case "BarrelRotationController1" -> (bone, vehicle, state) -> bone.setRotZ(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRot0(), vehicle.getBarrelRot())
         );
         case "HELFIRE" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 1));
         case "HELFIRE2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 0));
         default -> super.collectTransform(boneName);
      };
   }
}

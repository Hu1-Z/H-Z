package frontline.combat.fcp.client.model.Mi8;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8AMTShEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class MI8AMTShModel extends VehicleModel<MI8AMTShEntity> {
   public void setCustomAnimations(MI8AMTShEntity vehicle, long instanceId, AnimationState<MI8AMTShEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("toggle6").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle6()));
      this.getBone("toggle4").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle4()));
      this.getBone("toggle5").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle5()));
      this.getBone("toggle2").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle2()));
      this.getBone("Toggle1").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle1()));
      this.getBone("toggle3").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle3()));
      this.getBone("toggle").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(MI8AMTShEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/mi8_amtsh.geo.json");
   }

   @Nullable
   public TransformContext<MI8AMTShEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "vint" -> {
            float BAKED_YAW_DEG = -17.25F;
            yield (bone, vehicle, state) -> bone.setRotY(-0.3010693F - Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         }
         case "vint2" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "FAB_500" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Bomb", 0));
         default -> super.collectTransform(boneName);
      };
   }
}

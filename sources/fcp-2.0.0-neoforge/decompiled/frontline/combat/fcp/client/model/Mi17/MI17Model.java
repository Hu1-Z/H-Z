package frontline.combat.fcp.client.model.Mi17;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Mi17.MI17Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class MI17Model extends VehicleModel<MI17Entity> {
   public void setCustomAnimations(MI17Entity vehicle, long instanceId, AnimationState<MI17Entity> animationState) {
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

   public ResourceLocation getModelResource(MI17Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/mi17.geo.json");
   }

   @Nullable
   public TransformContext<MI17Entity> collectTransform(String boneName) {
      return switch (boneName) {
         case "vint" -> {
            float BAKED_YAW_DEG = -17.25F;
            yield (bone, vehicle, state) -> bone.setRotY(-0.3010693F - Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         }
         case "vint2" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "cameraturret" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getTurretYRot() * (float) (Math.PI / 180.0));
         case "camerabarrel" -> (bone, vehicle, state) -> bone.setRotX(
            Mth.clamp(-vehicle.getTurretXRot(), vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0)
         );
         default -> super.collectTransform(boneName);
      };
   }
}

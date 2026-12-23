package frontline.combat.fcp.client.model.Oh1;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Oh1.Oh1Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class Oh1Model extends VehicleModel<Oh1Entity> {
   public void setCustomAnimations(Oh1Entity vehicle, long instanceId, AnimationState<Oh1Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("toggle1").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle1()));
      this.getBone("toggle2").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle2()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(Oh1Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/oh1.geo.json");
   }

   @Nullable
   public TransformContext<Oh1Entity> collectTransform(String boneName) {
      return switch (boneName) {
         case "MainRotor" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "RearRotor" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

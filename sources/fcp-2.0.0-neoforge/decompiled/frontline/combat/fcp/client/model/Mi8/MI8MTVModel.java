package frontline.combat.fcp.client.model.Mi8;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Mi8.MI8MTVEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class MI8MTVModel extends VehicleModel<MI8MTVEntity> {
   public void setCustomAnimations(MI8MTVEntity vehicle, long instanceId, AnimationState<MI8MTVEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("toggle6").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle6()));
      this.getBone("toggle4").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle4()));
      this.getBone("toggle5").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle5()));
      this.getBone("toggle2").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle2()));
      this.getBone("Toggle1").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle1()));
      this.getBone("toggle3").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle3()));
      this.getBone("toggle").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle()));
      this.getBone("toggle7").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle7()));
      this.getBone("toggle8").ifPresent(bone -> setHiddenDeep(bone, !vehicle.hasToggle8()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   public ResourceLocation getModelResource(MI8MTVEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/mi8_mtv.geo.json");
   }

   @Nullable
   public TransformContext<MI8MTVEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "vint" -> {
            float BAKED_YAW_DEG = -17.25F;
            yield (bone, vehicle, state) -> bone.setRotY(-0.3010693F - Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         }
         case "vint2" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         default -> super.collectTransform(boneName);
      };
   }
}

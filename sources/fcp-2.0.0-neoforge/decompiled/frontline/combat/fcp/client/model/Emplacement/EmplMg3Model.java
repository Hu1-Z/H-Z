package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplMg3Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class EmplMg3Model extends FCPVehicleModel<EmplMg3Entity> {
   public ResourceLocation getModelResource(EmplMg3Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_mg3.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplMg3Entity> collectTransform(String boneName) {
      if ("turret".equals(boneName)) {
         return (bone, vehicle, animationState) -> {
            float pt = animationState.getPartialTick();
            float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
            bone.setRotY(yaw * (float) (Math.PI / 180.0));
         };
      } else {
         return "barrel".equals(boneName) ? (bone, vehicle, animationState) -> {
            float pt = animationState.getPartialTick();
            float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
            bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
         } : super.collectTransform(boneName);
      }
   }
}

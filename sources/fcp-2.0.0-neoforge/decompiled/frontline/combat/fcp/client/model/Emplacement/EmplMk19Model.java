package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplMk19Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class EmplMk19Model extends FCPVehicleModel<EmplMk19Entity> {
   public ResourceLocation getModelResource(EmplMk19Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_mk19.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplMk19Entity> collectTransform(String boneName) {
      return "barrel".equals(boneName) ? (bone, vehicle, animationState) -> {
         float pt = animationState.getPartialTick();
         float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
         float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
         bone.setRotY(yaw * (float) (Math.PI / 180.0));
         bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
      } : super.collectTransform(boneName);
   }
}

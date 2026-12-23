package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplAgs17Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class EmplAgs17Model extends FCPVehicleModel<EmplAgs17Entity> {
   public ResourceLocation getModelResource(EmplAgs17Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_ags17.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplAgs17Entity> collectTransform(String boneName) {
      return "barrel".equals(boneName) ? (bone, vehicle, animationState) -> {
         float pt = animationState.getPartialTick();
         float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
         float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
         bone.setRotY(yaw * (float) (Math.PI / 180.0));
         bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
      } : super.collectTransform(boneName);
   }
}

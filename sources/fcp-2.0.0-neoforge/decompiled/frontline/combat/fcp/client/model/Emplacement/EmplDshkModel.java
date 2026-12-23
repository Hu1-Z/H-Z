package frontline.combat.fcp.client.model.Emplacement;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.Emplacement.EmplDshkEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class EmplDshkModel extends FCPVehicleModel<EmplDshkEntity> {
   public ResourceLocation getModelResource(EmplDshkEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/empl_dshk.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<EmplDshkEntity> collectTransform(String boneName) {
      return "barrel".equals(boneName) ? (bone, vehicle, animationState) -> {
         float pt = animationState.getPartialTick();
         float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
         float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
         bone.setRotY(yaw * (float) (Math.PI / 180.0));
         bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
      } : super.collectTransform(boneName);
   }
}

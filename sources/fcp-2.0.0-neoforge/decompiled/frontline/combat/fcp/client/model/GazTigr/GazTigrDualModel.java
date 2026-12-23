package frontline.combat.fcp.client.model.GazTigr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.GazTigr.GazTigrDualEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class GazTigrDualModel extends FCPVehicleModel<GazTigrDualEntity> {
   public ResourceLocation getModelResource(GazTigrDualEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/gaz_tigr_dual.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<GazTigrDualEntity> collectTransform(String boneName) {
      TransformContext<GazTigrDualEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.417, 30.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      } else {
         TransformContext<GazTigrDualEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.417, "whell3", "whell4");
         if (wheels != null) {
            return wheels;
         } else {
            return "barrel2".equals(boneName) ? (bone, vehicle, state) -> {
               float xRot = Mth.lerp(state.getPartialTick(), vehicle.getTurretXRotO(), vehicle.getTurretXRot());
               bone.setRotX(Mth.clamp(-xRot, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
            } : super.collectTransform(boneName);
         }
      }
   }
}

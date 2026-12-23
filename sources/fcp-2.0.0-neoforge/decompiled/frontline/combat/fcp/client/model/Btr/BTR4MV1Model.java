package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR4MV1Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class BTR4MV1Model extends FCPVehicleModel<BTR4MV1Entity> {
   private static final double WHEEL_RADIUS = 0.5388;

   public ResourceLocation getModelResource(BTR4MV1Entity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr4mv1.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR4MV1Entity> collectTransform(String boneName) {
      if ("basnia".equals(boneName)) {
         return (bone, vehicle, state) -> {
            float yRot = Mth.lerp(state.getPartialTick(), vehicle.getTurretYRotO(), vehicle.getTurretYRot());
            bone.setRotY(yRot * (float) (Math.PI / 180.0));
         };
      }

      if ("GUN".equals(boneName)) {
         return (bone, vehicle, state) -> {
            float xRot = Mth.lerp(state.getPartialTick(), vehicle.getTurretXRotO(), vehicle.getTurretXRot());
            bone.setRotX(Mth.clamp(-xRot, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
         };
      }

      if (!"wheelL".equals(boneName) && !"wheelR".equals(boneName)) {
         TransformContext<BTR4MV1Entity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.5388, 30.0F, "wheelL1", "wheelR1", "wheelL2", "wheelR2");
         if (steer != null) {
            return steer;
         }

         TransformContext<BTR4MV1Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.5388, "wheelL3", "wheelL4", "wheelR3", "wheelR4");
         return wheels != null ? wheels : super.collectTransform(boneName);
      } else {
         return (bone, vehicle, state) -> {};
      }
   }
}

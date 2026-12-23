package frontline.combat.fcp.client.model.Dpv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Dpv.DpvM240Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class DpvM240Model extends VehicleModel<DpvM240Entity> {
   public ResourceLocation getModelResource(DpvM240Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/dpv_m240.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<DpvM240Entity> collectTransform(String boneName) {
      TransformContext<DpvM240Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.726, 30.0F, "wheel1", "wheel3");
      if (turn != null) {
         return turn;
      } else {
         TransformContext<DpvM240Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.726, "wheel2", "wheel4");
         if (wheels != null) {
            return wheels;
         } else {
            return "barrel".equals(boneName) ? (bone, vehicle, state) -> {
               float pt = state.getPartialTick();
               float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
               float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
               bone.setRotY(yaw * (float) (Math.PI / 180.0));
               bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
            } : super.collectTransform(boneName);
         }
      }
   }
}

package frontline.combat.fcp.client.model.Dpv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Dpv.DpvMinigunEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class DpvMinigunModel extends VehicleModel<DpvMinigunEntity> {
   public ResourceLocation getModelResource(DpvMinigunEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/dpv_minigun.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<DpvMinigunEntity> collectTransform(String boneName) {
      TransformContext<DpvMinigunEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.726, 30.0F, "wheel1", "wheel3");
      if (turn != null) {
         return turn;
      } else {
         TransformContext<DpvMinigunEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.726, "wheel2", "wheel4");
         if (wheels != null) {
            return wheels;
         } else if ("barrel".equals(boneName)) {
            return (bone, vehicle, state) -> {
               float pt = state.getPartialTick();
               float yaw = Mth.lerp(pt, vehicle.getTurretYRotO(), vehicle.getTurretYRot());
               float pitch = Mth.lerp(pt, vehicle.getTurretXRotO(), vehicle.getTurretXRot());
               bone.setRotY(yaw * (float) (Math.PI / 180.0));
               bone.setRotX(-Mth.clamp(pitch, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
            };
         } else {
            return "BarrelRotationController".equals(boneName)
               ? (bone, vehicle, state) -> bone.setRotX(-Mth.lerp(state.getPartialTick(), vehicle.getBarrelRot0(), vehicle.getBarrelRot()))
               : super.collectTransform(boneName);
         }
      }
   }
}

package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR4EEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class BTR4EModel extends FCPVehicleModel<BTR4EEntity> {
   private static final double WHEEL_RADIUS = 0.584;

   public ResourceLocation getModelResource(BTR4EEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr4e.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR4EEntity> collectTransform(String boneName) {
      if (!"D".equals(boneName) && !"T".equals(boneName)) {
         TransformContext<BTR4EEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.584, 30.0F, "whell1", "whell2", "whell8", "whell5");
         if (steer != null) {
            return yawFlipped(steer, true);
         }

         TransformContext<BTR4EEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.584, "whell3", "whell4", "whell6", "whell7");
         return wheels != null ? yawFlipped(wheels, false) : super.collectTransform(boneName);
      } else {
         return (bone, vehicle, state) -> {
            float xRot = Mth.lerp(state.getPartialTick(), vehicle.getTurretXRotO(), vehicle.getTurretXRot());
            bone.setRotX(Mth.clamp(-xRot, vehicle.getTurretMinPitch(), vehicle.getTurretMaxPitch()) * (float) (Math.PI / 180.0));
         };
      }
   }

   private static TransformContext<BTR4EEntity> yawFlipped(TransformContext<BTR4EEntity> inner, boolean steered) {
      return (bone, vehicle, state) -> {
         inner.transform(bone, vehicle, state);
         bone.setRotX(-bone.getRotX());
         bone.setRotY((steered ? bone.getRotY() : 0.0F) + (float) Math.PI);
      };
   }
}

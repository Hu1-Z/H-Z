package frontline.combat.fcp.client.model.Toyota;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Toyota.ToyotaHiluxZu23Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ToyotaHiluxZu23Model extends VehicleModel<ToyotaHiluxZu23Entity> {
   private static final float HULL_LURCH = 12.0F;
   private static final float HULL_PITCH = 4.0F;

   public ResourceLocation getModelResource(ToyotaHiluxZu23Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/toyota_hilux_zu23.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<ToyotaHiluxZu23Entity> collectTransform(String boneName) {
      TransformContext<ToyotaHiluxZu23Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.392, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      } else {
         TransformContext<ToyotaHiluxZu23Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.392, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
         if (wheels != null) {
            return wheels;
         } else {
            return "root".equals(boneName) ? (bone, vehicle, state) -> {
               float shake = Mth.lerp(state.getPartialTick(), (float)vehicle.getRecoilShakeO(), (float)vehicle.getRecoilShake());
               float a = vehicle.getYawWhileShoot();
               float r = (Mth.abs(a) - 90.0F) / 90.0F;
               float r2 = Mth.abs(a) <= 90.0F ? a / 90.0F : (a < 0.0F ? -(180.0F + a) / 90.0F : (180.0F - a) / 90.0F);
               float lurch = shake * 12.0F;
               float pitch = shake * 4.0F;
               bone.setPosX(r2 * lurch * 0.5F);
               bone.setPosZ(r * lurch);
               bone.setRotX(r * pitch * (float) (Math.PI / 180.0));
               bone.setRotZ(r2 * pitch * (float) (Math.PI / 180.0));
            } : super.collectTransform(boneName);
         }
      }
   }
}

package frontline.combat.fcp.client.model.MemeVehicles;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.entity.vehicle.MemeVehicles.WolfEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class WolfModel extends FCPVehicleModel<WolfEntity> {
   public ResourceLocation getModelResource(WolfEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/wolf.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<WolfEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "leg1", "leg2" -> (bone, vehicle, state) -> {
            float wheelRot = Mth.lerp(state.getPartialTick(), vehicle.getPrevWheelRotation(), vehicle.getWheelRotation());
            bone.setRotX((float)Math.toRadians(-wheelRot));
         };
         case "leg0", "leg3" -> (bone, vehicle, state) -> {
            float wheelRot = Mth.lerp(state.getPartialTick(), vehicle.getPrevWheelRotation() + 180.0F, vehicle.getWheelRotation() + 180.0F);
            bone.setRotX((float)Math.toRadians(-wheelRot));
         };
         default -> super.collectTransform(boneName);
      };
   }
}

package frontline.combat.fcp.client.model.Rg33;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Rg33.RG33Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class RG33Model extends VehicleModel<RG33Entity> {
   public ResourceLocation getModelResource(RG33Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/rg_33.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<RG33Entity> collectTransform(String boneName) {
      TransformContext<RG33Entity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.5547, 35.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      } else {
         TransformContext<RG33Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.5547, "whell3", "whell4", "whell5", "whell6");
         if (wheels != null) {
            return wheels;
         } else {
            return "turret".equals(boneName) ? (bone, vehicle, state) -> {
               bone.setRotY((float)Math.toRadians(-this.getTurretYRot()));
               bone.setHidden(vehicle.isWreck() && vehicle.hasTurret() && vehicle.getSympatheticDetonated());
            } : super.collectTransform(boneName);
         }
      }
   }
}

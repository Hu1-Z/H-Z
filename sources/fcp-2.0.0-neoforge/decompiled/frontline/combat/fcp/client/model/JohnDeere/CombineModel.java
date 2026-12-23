package frontline.combat.fcp.client.model.JohnDeere;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.JohnDeere.CombineEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class CombineModel extends FCPVehicleModel<CombineEntity> {
   private static final double REEL_DEG_PER_TICK = 12.0;

   public ResourceLocation getModelResource(CombineEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/combine.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   private static float steering(CombineEntity v, float partialTick) {
      return Mth.lerp(partialTick, v.getPrevSteeringAngle(), v.getSteeringAngle());
   }

   @Nullable
   public TransformContext<CombineEntity> collectTransform(String boneName) {
      switch (boneName) {
         case "WheelL0Turn":
         case "WheelR0Turn":
            return WheelRotationTransforms.matchTurn(boneName, boneName, 1.081, 0.0F, (v, pt) -> 0.0F);
         case "WheelL0":
         case "WheelR0":
            return WheelRotationTransforms.matchTurn(boneName, boneName, 0.813, 30.0F, (v, pt) -> -steering(v, pt));
         case "WheelL1":
         case "WheelR1":
            return WheelRotationTransforms.matchTurn(boneName, boneName, 0.432, 30.0F, CombineModel::steering);
         default:
            if (boneName.equals("spout")) {
               return (bone, vehicle, state) -> bone.setRotY(0.87266463F * vehicle.augerOut(state.getPartialTick()));
            } else {
               TransformContext<CombineEntity> reel = WheelRotationTransforms.spinningWhile(boneName, 12.0, CombineEntity::isFarming, "animation");
               return reel != null ? reel : super.collectTransform(boneName);
            }
      }
   }
}

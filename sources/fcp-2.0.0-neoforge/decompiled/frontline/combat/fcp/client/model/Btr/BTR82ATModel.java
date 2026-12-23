package frontline.combat.fcp.client.model.Btr;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Btr.BTR82ATEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BTR82ATModel extends FCPVehicleModel<BTR82ATEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BTR82ATEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/btr82at.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BTR82ATEntity> collectTransform(String boneName) {
      if ("oscillator".equals(boneName)) {
         return this.barrelRecoil();
      } else {
         TransformContext<BTR82ATEntity> turn = WheelRotationTransforms.matchAnyTurn(
            boneName, 0.626, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
         );
         if (turn != null) {
            return turn;
         } else {
            TransformContext<BTR82ATEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.626, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
            if (wheels != null) {
               return wheels;
            } else {
               TransformContext<BTR82ATEntity> base = super.collectTransform(boneName);
               if (base == null) {
                  return null;
               } else if ("turret".equals(boneName)) {
                  return (bone, vehicle, state) -> {
                     base.transform(bone, vehicle, state);
                     bone.setRotY(bone.getRotY() + bone.getInitialSnapshot().getRotY());
                  };
               } else {
                  return "barrel".equals(boneName) ? (bone, vehicle, state) -> {
                     base.transform(bone, vehicle, state);
                     bone.setRotX(-bone.getRotX());
                  } : base;
               }
            }
         }
      }
   }

   private TransformContext<BTR82ATEntity> barrelRecoil() {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.FORWARDBACK);
               bone.setPosZ(-bone.getPosZ());
               bone.setRotX(-bone.getRotX());
            }
         }
      };
   }
}

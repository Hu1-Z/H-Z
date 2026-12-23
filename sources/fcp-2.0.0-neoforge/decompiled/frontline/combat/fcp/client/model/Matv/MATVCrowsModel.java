package frontline.combat.fcp.client.model.Matv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Matv.MATVCrowsEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class MATVCrowsModel extends FCPVehicleModel<MATVCrowsEntity> {
   private static final String CANNON_WEAPON = "PassengerMachineGun";

   public ResourceLocation getModelResource(MATVCrowsEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/matv_crows.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<MATVCrowsEntity> collectTransform(String boneName) {
      TransformContext<MATVCrowsEntity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.631, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<MATVCrowsEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.631, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }

   private TransformContext<MATVCrowsEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("PassengerMachineGun".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.SIDETOSIDE);
            }
         }
      };
   }
}

package frontline.combat.fcp.client.model.Matv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Matv.MATV9In1Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

public class MATV9In1Model extends FCPVehicleModel<MATV9In1Entity> {
   private static final String CANNON_WEAPON = "PassengerMachineGun";

   public ResourceLocation getModelResource(MATV9In1Entity animatable) {
      boolean mk19 = EntityType.getKey(animatable.getType()).getPath().equals("matv_mk19");
      return ResourceLocation.fromNamespaceAndPath("fcp", mk19 ? "geo/matv_mk19.geo.json" : "geo/matv9in1.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<MATV9In1Entity> collectTransform(String boneName) {
      TransformContext<MATV9In1Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.631, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<MATV9In1Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.631, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }

   private TransformContext<MATV9In1Entity> barrelRecoil(int barrelIndex) {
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

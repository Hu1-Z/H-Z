package frontline.combat.fcp.client.model.Bmp.Bmp2;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Bmp.BmpTrackPaths;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2NoAtgmEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class BMP2NoAtgmModel extends FCPVehicleModel<BMP2NoAtgmEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BMP2NoAtgmEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bmp2_noatgm.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BMP2NoAtgmEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "BarrelOccilator" -> this.barrelRecoil(0);
         case "WheelL0", "WheelR0", "WheelL1", "WheelR1", "WheelL2", "WheelR2", "WheelL3", "WheelR3", "WheelL4", "WheelR4", "WheelL5", "WheelR5", "WheelL6", "WheelR6", "WheelL7", "WheelR7" -> (bone, vehicle, state) -> {
            float wheelRot = Mth.lerp(state.getPartialTick(), vehicle.getPrevWheelRotation(), vehicle.getWheelRotation());
            bone.setRotX((float)Math.toRadians(-wheelRot));
         };
         default -> super.collectTransform(boneName);
      };
   }

   private TransformContext<BMP2NoAtgmEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.STANDARD);
            }
         }
      };
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return BmpTrackPaths.BMP.reversed();
   }
}

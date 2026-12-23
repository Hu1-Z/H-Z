package frontline.combat.fcp.client.model.Bmp.Bmp1;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Bmp.BmpTrackPaths;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1UEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BMP1UModel extends FCPVehicleModel<BMP1UEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BMP1UEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bmp1u.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BMP1UEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "BarrelOccilator" -> this.barrelRecoil(0);
         default -> super.collectTransform(boneName);
      };
   }

   private TransformContext<BMP1UEntity> barrelRecoil(int barrelIndex) {
      return (bone, vehicle, state) -> {
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0) {
            if ("Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.SIDETOSIDE);
            }
         }
      };
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return BmpTrackPaths.BMP.reversed();
   }
}

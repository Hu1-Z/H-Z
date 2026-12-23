package frontline.combat.fcp.client.model.Bmp.Bmp2;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Bmp.BmpTrackPaths;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp2.BMP2MDEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BMP2MDModel extends FCPVehicleModel<BMP2MDEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BMP2MDEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bmp2md.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BMP2MDEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "BarrelOccilator" -> this.barrelRecoil(0);
         default -> super.collectTransform(boneName);
      };
   }

   private TransformContext<BMP2MDEntity> barrelRecoil(int barrelIndex) {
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

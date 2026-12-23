package frontline.combat.fcp.client.model.Bmp.Bmp1;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Bmp.BmpTrackPaths;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1AMEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BMP1AMModel extends FCPVehicleModel<BMP1AMEntity> {
   private static final String CANNON_WEAPON = "Cannon";

   public ResourceLocation getModelResource(BMP1AMEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bmp1_am.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BMP1AMEntity> collectTransform(String boneName) {
      return "GUN3".equals(boneName) ? (bone, vehicle, state) -> {
         float bindRotX = bone.getInitialSnapshot().getRotX();
         ModelBoneTransforms.clearRecoilOffsets(bone);
         if (vehicle.getCannonRecoilTime() > 0 && "Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
            CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.FORWARDBACK);
            bone.setRotX(bindRotX + bone.getRotX());
         }
      } : super.collectTransform(boneName);
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return BmpTrackPaths.BMP.reversed();
   }
}

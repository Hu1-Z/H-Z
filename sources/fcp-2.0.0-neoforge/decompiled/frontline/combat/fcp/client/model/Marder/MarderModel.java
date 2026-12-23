package frontline.combat.fcp.client.model.Marder;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Marder.MarderEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class MarderModel extends FCPVehicleModel<MarderEntity> {
   private static final FCPTrackPath TRACK_PATH = MarderTrackPaths.MARDER.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(MarderEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/marder1a3.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<MarderEntity> collectTransform(String boneName) {
      if (boneName.startsWith("wheelR")) {
         TransformContext<MarderEntity> left = super.collectTransform("wheelL");
         TransformContext<MarderEntity> right = super.collectTransform("wheelR");
         return left != null && right != null ? (bone, vehicle, state) -> (bone.getPivotX() < 0.0F ? left : right).transform(bone, vehicle, state) : null;
      }

      return switch (boneName) {
         case "barrel2" -> super.collectTransform("barrel");
         case "missile2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.launcherTubeOff());
         case "dulo2" -> (bone, vehicle, state) -> {
            ModelBoneTransforms.clearRecoilOffsets(bone);
            if (vehicle.getCannonRecoilTime() > 0 && "Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.LIGHT);
            }
         };
         default -> super.collectTransform(boneName);
      };
   }
}

package frontline.combat.fcp.client.model.Bmp.Bmp1;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Bmp.BmpTrackPaths;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.entity.vehicle.Bmp.Bmp1.BMP1PEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class BMP1PModel extends FCPVehicleModel<BMP1PEntity> {
   public ResourceLocation getModelResource(BMP1PEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bmp1p.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<BMP1PEntity> collectTransform(String boneName) {
      return "Malyutka".equals(boneName) ? (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Malyutka", 0)) : super.collectTransform(boneName);
   }

   @Override
   protected FCPTrackPath getTrackPath() {
      return BmpTrackPaths.BMP.reversed();
   }
}

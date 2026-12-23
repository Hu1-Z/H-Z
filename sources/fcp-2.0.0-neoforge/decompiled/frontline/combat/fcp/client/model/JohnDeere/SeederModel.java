package frontline.combat.fcp.client.model.JohnDeere;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.JohnDeere.SeederEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class SeederModel extends FCPVehicleModel<SeederEntity> {
   public ResourceLocation getModelResource(SeederEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/seeder.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<SeederEntity> collectTransform(String boneName) {
      TransformContext<SeederEntity> wheels = WheelRotationTransforms.matchWheels(
         boneName,
         WheelRotationTransforms.rolling(0.813, "WheelL2", "WheelR2"),
         WheelRotationTransforms.rolling(0.659, "WheelL0", "WheelR0", "WheelL1", "WheelR1"),
         WheelRotationTransforms.rolling(
            0.432,
            "RollerL0",
            "RollerR0",
            "RollerL1",
            "RollerR1",
            "RollerL2",
            "RollerR2",
            "RollerL3",
            "RollerR3",
            "RollerL4",
            "RollerR4",
            "RollerL5",
            "RollerR5",
            "RollerL6",
            "RollerR6"
         )
      );
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.GenericSuv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.GenericSuv.GenericSuvEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class GenericSuvModel extends VehicleModel<GenericSuvEntity> {
   public ResourceLocation getModelResource(GenericSuvEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/generic_suv.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<GenericSuvEntity> collectTransform(String boneName) {
      TransformContext<GenericSuvEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.495, 30.0F, "wheel1", "wheel2");
      if (turn != null) {
         return turn;
      }

      TransformContext<GenericSuvEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.495, "wheel3", "wheel4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

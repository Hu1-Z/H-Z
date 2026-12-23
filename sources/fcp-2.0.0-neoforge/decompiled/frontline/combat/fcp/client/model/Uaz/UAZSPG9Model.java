package frontline.combat.fcp.client.model.Uaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Uaz.UAZSPG9Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class UAZSPG9Model extends VehicleModel<UAZSPG9Entity> {
   public ResourceLocation getModelResource(UAZSPG9Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uaz_spg9.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<UAZSPG9Entity> collectTransform(String boneName) {
      TransformContext<UAZSPG9Entity> turn = WheelRotationTransforms.matchAnyTurn(
         boneName, 0.406, 30.0F, "WheelL0Turn", "WheelR0Turn", "WheelL1Turn", "WheelR1Turn"
      );
      if (turn != null) {
         return turn;
      }

      TransformContext<UAZSPG9Entity> wheels = WheelRotationTransforms.matchAny(boneName, 0.406, "WheelL0", "WheelR0", "WheelL1", "WheelR1");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.TyphoonVdv;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.TyphoonVdv.TyphoonVdvEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class TyphoonVdvModel extends VehicleModel<TyphoonVdvEntity> {
   public ResourceLocation getModelResource(TyphoonVdvEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/typhoon_vdv.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<TyphoonVdvEntity> collectTransform(String boneName) {
      TransformContext<TyphoonVdvEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.643, 35.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<TyphoonVdvEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.643, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

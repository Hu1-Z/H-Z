package frontline.combat.fcp.client.model.TyphoonVdvUnarmed;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.TyphoonVdvUnarmed.TyphoonVdvUnarmedEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class TyphoonVdvUnarmedModel extends VehicleModel<TyphoonVdvUnarmedEntity> {
   public ResourceLocation getModelResource(TyphoonVdvUnarmedEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/typhoon_vdv_unarmed.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<TyphoonVdvUnarmedEntity> collectTransform(String boneName) {
      TransformContext<TyphoonVdvUnarmedEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.643, 35.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<TyphoonVdvUnarmedEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.643, "whell3", "whell4");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

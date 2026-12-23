package frontline.combat.fcp.client.model.Himars;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Himars.HimarsEntity;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class HimarsModel extends VehicleModel<HimarsEntity> {
   private static final List<String> TUBES = List.of("group", "group2", "group3", "group4", "group5", "group6");
   private static final double WHEEL_RADIUS = 0.641;

   public ResourceLocation getModelResource(HimarsEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/himars.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<HimarsEntity> collectTransform(String boneName) {
      int tube = TUBES.indexOf(boneName);
      if (tube >= 0) {
         return (bone, vehicle, state) -> bone.setHidden(vehicle.missilesLoaded() <= tube);
      }

      TransformContext<HimarsEntity> turn = WheelRotationTransforms.matchAnyTurn(boneName, 0.641, 30.0F, "whell", "whell2");
      if (turn != null) {
         return turn;
      }

      TransformContext<HimarsEntity> roll = WheelRotationTransforms.matchAny(boneName, 0.641, "whell3", "whell4", "whell5", "whell6");
      return roll != null ? roll : super.collectTransform(boneName);
   }
}

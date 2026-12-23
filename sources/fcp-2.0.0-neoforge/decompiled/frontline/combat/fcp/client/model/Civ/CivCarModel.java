package frontline.combat.fcp.client.model.Civ;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Civ.CivCarEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class CivCarModel extends VehicleModel<CivCarEntity> {
   private static final CivCarModel.Wheels DEFAULT = new CivCarModel.Wheels(0.45, new String[]{"wheel1", "wheel2"}, new String[]{"wheel3", "wheel4"});
   private static final Map<String, CivCarModel.Wheels> WHEELS = Map.of(
      "bmw_e34",
      new CivCarModel.Wheels(0.36, new String[]{"WHEEL2", "WHEEL4"}, new String[]{"WHEEL3", "WHEEL5"}),
      "land_cruiser_80",
      new CivCarModel.Wheels(0.45, DEFAULT.front, DEFAULT.rear),
      "suburban",
      new CivCarModel.Wheels(0.47, DEFAULT.front, DEFAULT.rear),
      "vw_t4",
      new CivCarModel.Wheels(0.37, DEFAULT.front, DEFAULT.rear)
   );

   public ResourceLocation getModelResource(CivCarEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.variant() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<CivCarEntity> collectTransform(String boneName) {
      for (CivCarModel.Wheels w : WHEELS.values()) {
         if (List.of(w.front).contains(boneName)) {
            return this.wheelsFor(boneName, true);
         }

         if (List.of(w.rear).contains(boneName)) {
            return this.wheelsFor(boneName, false);
         }
      }

      return super.collectTransform(boneName);
   }

   private TransformContext<CivCarEntity> wheelsFor(String boneName, boolean front) {
      return (bone, vehicle, state) -> {
         CivCarModel.Wheels w = WHEELS.getOrDefault(vehicle.variant(), DEFAULT);
         TransformContext<CivCarEntity> t = front
            ? WheelRotationTransforms.matchAnyTurn(boneName, w.radius, 30.0F, w.front)
            : WheelRotationTransforms.matchAny(boneName, w.radius, w.rear);
         if (t != null) {
            t.transform(bone, vehicle, state);
         }
      };
   }

   private record Wheels(double radius, String[] front, String[] rear) {
   }
}

package frontline.combat.fcp.client.model.MemeVehicles;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.MemeVehicles.BigBirdEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class BigBirdModel extends VehicleModel<BigBirdEntity> {
   public ResourceLocation getModelResource(BigBirdEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/bigbird.geo.json");
   }

   @Nullable
   public TransformContext<BigBirdEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

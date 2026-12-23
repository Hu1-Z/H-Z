package frontline.combat.fcp.client.model.Huey;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Huey.HueyEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class HueyModel extends VehicleModel<HueyEntity> {
   public ResourceLocation getModelResource(HueyEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/huey.geo.json");
   }

   @Nullable
   public TransformContext<HueyEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

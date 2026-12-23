package frontline.combat.fcp.client.model.Uh60;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Uh60.Uh60Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Uh60Model extends VehicleModel<Uh60Entity> {
   public ResourceLocation getModelResource(Uh60Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uh60.geo.json");
   }

   @Nullable
   public TransformContext<Uh60Entity> collectTransform(String boneName) {
      return switch (boneName) {
         case "vint" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "vint2" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         default -> super.collectTransform(boneName);
      };
   }
}

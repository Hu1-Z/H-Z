package frontline.combat.fcp.client.model.Ch47;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Ch47.Ch47Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Ch47Model extends VehicleModel<Ch47Entity> {
   public ResourceLocation getModelResource(Ch47Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ch47.geo.json");
   }

   @Nullable
   public TransformContext<Ch47Entity> collectTransform(String boneName) {
      return switch (boneName) {
         case "rotorfront" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "rotorback" -> (bone, vehicle, state) -> bone.setRotY(Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         default -> super.collectTransform(boneName);
      };
   }
}

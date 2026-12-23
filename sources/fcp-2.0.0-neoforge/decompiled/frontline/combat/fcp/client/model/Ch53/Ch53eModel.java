package frontline.combat.fcp.client.model.Ch53;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Ch53.Ch53eEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Ch53eModel extends VehicleModel<Ch53eEntity> {
   public ResourceLocation getModelResource(Ch53eEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ch53e.geo.json");
   }

   @Nullable
   public TransformContext<Ch53eEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "MainRotor" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "RearRotor" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         default -> super.collectTransform(boneName);
      };
   }
}

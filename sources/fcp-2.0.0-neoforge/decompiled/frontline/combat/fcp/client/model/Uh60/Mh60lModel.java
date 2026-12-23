package frontline.combat.fcp.client.model.Uh60;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Uh60.Mh60lEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Mh60lModel extends VehicleModel<Mh60lEntity> {
   public ResourceLocation getModelResource(Mh60lEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/mh60l.geo.json");
   }

   @Nullable
   public TransformContext<Mh60lEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "MainRotor" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "RearRotor" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         case "HELFIRE3" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire", 3));
         case "HELFIRE4" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire", 2));
         case "HELFIRE7" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire", 1));
         case "HELFIRE8" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire", 0));
         case "HELFIRE" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 3));
         case "HELFIRE2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 2));
         case "HELFIRE5" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 1));
         case "HELFIRE6" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire2", 0));
         default -> super.collectTransform(boneName);
      };
   }
}

package frontline.combat.fcp.client.model.Huey;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Huey.HueyM60DoorGunsEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class HueyM60DoorGunsModel extends VehicleModel<HueyM60DoorGunsEntity> {
   public ResourceLocation getModelResource(HueyM60DoorGunsEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/huey_m60.geo.json");
   }

   @Nullable
   public TransformContext<HueyM60DoorGunsEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "glav vint" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "vint" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "turret2" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel2" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.getGunPitchDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "turret" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.getGunPitchDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         default -> super.collectTransform(boneName);
      };
   }
}

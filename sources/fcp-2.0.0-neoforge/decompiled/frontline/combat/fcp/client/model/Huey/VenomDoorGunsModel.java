package frontline.combat.fcp.client.model.Huey;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Huey.VenomDoorGunsEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class VenomDoorGunsModel extends VehicleModel<VenomDoorGunsEntity> {
   public ResourceLocation getModelResource(VenomDoorGunsEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/venom_door_guns.geo.json");
   }

   @Nullable
   public TransformContext<VenomDoorGunsEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "glav vint" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "vint" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "turret1" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel1" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.getGunPitchDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "turret2" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel2" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.getGunPitchDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "GUN2" -> (bone, vehicle, state) -> bone.setRotX(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRotLeftOld(), vehicle.getBarrelRotLeft()) * (float) (Math.PI / 180.0)
         );
         case "GUN3" -> (bone, vehicle, state) -> bone.setRotX(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRotRightOld(), vehicle.getBarrelRotRight()) * (float) (Math.PI / 180.0)
         );
         default -> super.collectTransform(boneName);
      };
   }
}

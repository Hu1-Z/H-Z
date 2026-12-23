package frontline.combat.fcp.client.model.Viper;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Viper.ViperEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class ViperModel extends VehicleModel<ViperEntity> {
   public ResourceLocation getModelResource(ViperEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/viper.geo.json");
   }

   @Nullable
   public TransformContext<ViperEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "camera" -> (bone, vehicle, state) -> {
            bone.setRotY(Mth.lerp(state.getPartialTick(), vehicle.getTurretYRotO(), vehicle.getTurretYRot()) * (float) (Math.PI / 180.0));
            bone.setRotX(-Mth.lerp(state.getPartialTick(), vehicle.getTurretXRotO(), vehicle.getTurretXRot()) * (float) (Math.PI / 180.0));
         };
         case "turret" -> (bone, vehicle, state) -> bone.setRotY(vehicle.gunYaw(state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.gunPitch(state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "propeller" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "tailPropeller" -> (bone, vehicle, state) -> bone.setRotX(
            6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot())
         );
         case "BarrelRotationController" -> (bone, vehicle, state) -> bone.setRotZ(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRot0(), vehicle.getBarrelRot()) * (float) (Math.PI / 180.0)
         );
         case "LockOn1" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-LockOn", 3));
         case "LockOn2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-LockOn", 2));
         case "LockOn3" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-LockOn", 1));
         case "LockOn4" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-LockOn", 0));
         case "WireGuided1" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-WireGuided", 3));
         case "WireGuided2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-WireGuided", 2));
         case "WireGuided3" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-WireGuided", 1));
         case "WireGuided4" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Hellfire-WireGuided", 0));
         case "Sidewinder1" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Sidewinder", 1));
         case "Sidewinder2" -> (bone, vehicle, state) -> bone.setHidden(vehicle.GetWeaponState("Sidewinder", 0));
         default -> super.collectTransform(boneName);
      };
   }
}

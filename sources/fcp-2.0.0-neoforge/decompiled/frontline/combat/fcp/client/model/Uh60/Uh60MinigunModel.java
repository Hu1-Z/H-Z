package frontline.combat.fcp.client.model.Uh60;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.entity.vehicle.Uh60.Uh60MinigunEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Uh60MinigunModel extends VehicleModel<Uh60MinigunEntity> {
   public ResourceLocation getModelResource(Uh60MinigunEntity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/uh60_minigun.geo.json");
   }

   @Nullable
   public TransformContext<Uh60MinigunEntity> collectTransform(String boneName) {
      return switch (boneName) {
         case "vint" -> (bone, vehicle, state) -> bone.setRotY(-Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "vint2" -> (bone, vehicle, state) -> bone.setRotX(6.0F * Mth.lerp(state.getPartialTick(), vehicle.getPropellerRotO(), vehicle.getPropellerRot()));
         case "turret" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel" -> (bone, vehicle, state) -> bone.setRotX(vehicle.getGunPitchDeg(3, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "turret2" -> (bone, vehicle, state) -> bone.setRotY(vehicle.getGunYawDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel2" -> (bone, vehicle, state) -> bone.setRotX(vehicle.getGunPitchDeg(2, state.getPartialTick()) * (float) (Math.PI / 180.0));
         case "GUN" -> (bone, vehicle, state) -> bone.setRotX(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRotRightOld(), vehicle.getBarrelRotRight()) * (float) (Math.PI / 180.0)
         );
         case "GUN2" -> (bone, vehicle, state) -> bone.setRotX(
            -Mth.lerp(state.getPartialTick(), vehicle.getBarrelRotLeftOld(), vehicle.getBarrelRotLeft()) * (float) (Math.PI / 180.0)
         );
         default -> super.collectTransform(boneName);
      };
   }
}

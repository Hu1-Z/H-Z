package frontline.combat.fcp.client.model.Leopard2;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Leopard2.Leopard2Entity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Leopard2Model extends FCPVehicleModel<Leopard2Entity> {
   private static final FCPTrackPath TRACK_PATH = Leopard2TrackPaths.LEOPARD2.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(Leopard2Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + animatable.variantName() + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Leopard2Entity> collectTransform(String boneName) {
      if (boneName.startsWith("wheel")) {
         TransformContext<Leopard2Entity> left = super.collectTransform("wheelL");
         TransformContext<Leopard2Entity> right = super.collectTransform("wheelR");
         return left != null && right != null ? (bone, vehicle, state) -> (bone.getPivotX() < 0.0F ? left : right).transform(bone, vehicle, state) : null;
      }

      return switch (boneName) {
         case "camera" -> super.collectTransform("passengerWeaponStationYaw");
         case "weaponstationturret" -> (bone, vehicle, state) -> bone.setRotY(-vehicle.loaderAim(state.getPartialTick())[0] * (float) (Math.PI / 180.0));
         case "weaponstationbarrel" -> (bone, vehicle, state) -> bone.setRotX(-vehicle.loaderAim(state.getPartialTick())[1] * (float) (Math.PI / 180.0));
         case "GUN" -> (bone, vehicle, state) -> {
            ModelBoneTransforms.clearRecoilOffsets(bone);
            if (vehicle.getCannonRecoilTime() > 0 && "Cannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
               CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.ABRAMS);
            }
         };
         default -> super.collectTransform(boneName);
      };
   }
}

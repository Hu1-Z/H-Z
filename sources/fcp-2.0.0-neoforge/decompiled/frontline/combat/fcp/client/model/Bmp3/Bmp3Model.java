package frontline.combat.fcp.client.model.Bmp3;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Bmp3.Bmp3Entity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class Bmp3Model extends FCPVehicleModel<Bmp3Entity> {
   private static final FCPTrackPath TRACK_PATH = Bmp3TrackPaths.BMP3.reversed();

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(Bmp3Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/" + HumveeAttachments.vehicleName(animatable.getType()) + ".geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   @Nullable
   public TransformContext<Bmp3Entity> collectTransform(String boneName) {
      switch (boneName) {
         case "GUN2":
         case "GUN3":
            return (bone, vehicle, state) -> {
               ModelBoneTransforms.clearRecoilOffsets(bone);
               if (vehicle.getCannonRecoilTime() > 0) {
                  if ("Autocannon".equals(CannonRecoilTransforms.gunnerGunName(vehicle))) {
                     CannonRecoilTransforms.apply(bone, vehicle, CannonRecoilTransforms.Profile.LIGHT);
                  }
               }
            };
         case "pkt":
            return (bone, v, s) -> {
               bone.setRotY(v.pktYaw(2, s.getPartialTick()) * (float) (Math.PI / 180.0));
               bone.setRotX(v.pktPitch(2, s.getPartialTick()) * (float) (Math.PI / 180.0));
            };
         case "pkt2":
            return (bone, v, s) -> {
               bone.setRotY(v.pktYaw(3, s.getPartialTick()) * (float) (Math.PI / 180.0));
               bone.setRotX(v.pktPitch(3, s.getPartialTick()) * (float) (Math.PI / 180.0));
            };
         default:
            return super.collectTransform(boneName);
      }
   }
}

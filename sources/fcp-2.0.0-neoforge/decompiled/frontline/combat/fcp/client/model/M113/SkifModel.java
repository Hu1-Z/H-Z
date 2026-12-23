package frontline.combat.fcp.client.model.M113;

import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.entity.vehicle.M113.M113Entity;
import frontline.combat.fcp.vehicle.humvee.HumveeAttachments;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.animation.AnimationState;

public class SkifModel extends FCPVehicleModel<M113Entity> {
   private static final FCPTrackPath TRACK_PATH = SkifTrackPaths.SKIF.reversed();
   private static final ResourceLocation MODEL = ResourceLocation.fromNamespaceAndPath("fcp", "geo/skif.geo.json");

   @Override
   protected FCPTrackPath getTrackPath() {
      return TRACK_PATH;
   }

   public ResourceLocation getModelResource(M113Entity animatable) {
      return MODEL;
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   public void setCustomAnimations(M113Entity vehicle, long instanceId, AnimationState<M113Entity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      HumveeAttachments.applyVisibility(this, vehicle);
   }
}

package frontline.combat.fcp.client.model;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.client.model.Util.FCPTrackPath;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import java.util.List;
import org.jetbrains.annotations.Nullable;
import oshi.util.tuples.Pair;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public abstract class FCPVehicleModel<T extends VehicleEntity & GeoAnimatable> extends VehicleModel<T> {
   private int lastRenderedEntityId = Integer.MIN_VALUE;

   public void setCustomAnimations(T vehicle, long instanceId, AnimationState<T> animationState) {
      int entityId = vehicle.getId();
      if (entityId != this.lastRenderedEntityId) {
         this.lastRenderedEntityId = entityId;
         this.resetSharedTransformBones();
      }

      super.setCustomAnimations(vehicle, instanceId, animationState);
   }

   private void resetSharedTransformBones() {
      List<Pair<String, TransformContext<T>>> transforms = this.getTRANSFORMS();
      if (!transforms.isEmpty()) {
         for (Pair<String, TransformContext<T>> pair : transforms) {
            GeoBone bone = this.getAnimationProcessor().getBone((String)pair.getA());
            if (bone != null) {
               ModelBoneTransforms.resetForVehicleRender(bone);
            }
         }
      }
   }

   @Nullable
   protected FCPTrackPath getTrackPath() {
      return null;
   }

   public float getBoneRotX(float t) {
      FCPTrackPath path = this.getTrackPath();
      return path == null ? super.getBoneRotX(t) : path.rotX(t);
   }

   public float getBoneMoveY(float t) {
      FCPTrackPath path = this.getTrackPath();
      return path == null ? super.getBoneMoveY(t) : path.moveY(t);
   }

   public float getBoneMoveZ(float t) {
      FCPTrackPath path = this.getTrackPath();
      return path == null ? super.getBoneMoveZ(t) : path.moveZ(t);
   }

   public float getTrackDistance() {
      FCPTrackPath path = this.getTrackPath();
      return path == null ? super.getTrackDistance() : path.trackDistance();
   }
}

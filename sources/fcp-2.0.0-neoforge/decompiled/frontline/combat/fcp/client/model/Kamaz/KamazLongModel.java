package frontline.combat.fcp.client.model.Kamaz;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.FCPVehicleModel;
import frontline.combat.fcp.client.model.Util.WheelRotationTransforms;
import frontline.combat.fcp.entity.vehicle.Kamaz.KamazLongEntity;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;

public class KamazLongModel extends FCPVehicleModel<KamazLongEntity> {
   public ResourceLocation getModelResource(KamazLongEntity a) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/kamaz_long.geo.json");
   }

   public boolean hideForTurretControllerWhileZooming() {
      return false;
   }

   public void setCustomAnimations(KamazLongEntity vehicle, long instanceId, AnimationState<KamazLongEntity> animationState) {
      super.setCustomAnimations(vehicle, instanceId, animationState);
      this.getBone("pehota4").ifPresent(b -> setHiddenDeep(b, !vehicle.hasTent()));
   }

   private static void setHiddenDeep(GeoBone bone, boolean hidden) {
      bone.setHidden(hidden);

      for (GeoBone child : bone.getChildBones()) {
         setHiddenDeep(child, hidden);
      }
   }

   @Nullable
   public TransformContext<KamazLongEntity> collectTransform(String boneName) {
      TransformContext<KamazLongEntity> steer = WheelRotationTransforms.matchAnyTurn(boneName, 0.494, 30.0F, "whell2", "whell6", "whell7", "whell8");
      if (steer != null) {
         return steer;
      }

      TransformContext<KamazLongEntity> wheels = WheelRotationTransforms.matchAny(boneName, 0.494, "whell3", "whell9", "whell4", "whell5");
      return wheels != null ? wheels : super.collectTransform(boneName);
   }
}

package frontline.combat.fcp.client.model.Util;

import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.object.GeoBone;

public final class ModelBoneTransforms {
   private ModelBoneTransforms() {
   }

   public static void resetForVehicleRender(GeoBone bone) {
      BoneSnapshot rest = bone.getInitialSnapshot();
      bone.setHidden(false);
      bone.setPosX(rest.getOffsetX());
      bone.setPosY(rest.getOffsetY());
      bone.setPosZ(rest.getOffsetZ());
      bone.setRotX(rest.getRotX());
      bone.setRotY(rest.getRotY());
      bone.setRotZ(rest.getRotZ());
      bone.setScaleX(rest.getScaleX());
      bone.setScaleY(rest.getScaleY());
      bone.setScaleZ(rest.getScaleZ());
   }

   public static void clearRecoilOffsets(GeoBone bone) {
      BoneSnapshot rest = bone.getInitialSnapshot();
      bone.setPosZ(rest.getOffsetZ());
      bone.setRotX(rest.getRotX());
   }
}

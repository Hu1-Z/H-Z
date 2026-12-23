package frontline.combat.fcp.client.model.Ka52;

import com.atsuishio.superbwarfare.client.model.entity.VehicleModel;
import com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext;
import frontline.combat.fcp.client.model.Util.CannonRecoilTransforms;
import frontline.combat.fcp.client.model.Util.ModelBoneTransforms;
import frontline.combat.fcp.entity.vehicle.Ka52.Ka52Entity;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class Ka52Model extends VehicleModel<Ka52Entity> {
   private static final List<String> PILOT_ATGM = List.of("pilotatgm3", "pilotatgm", "pilotatgm4", "pilotatgm2");
   private static final List<String> COPILOT_ATGM = List.of("copilotatgm4", "copilotatgm2", "copilotatgm5", "copilotatgm", "pexot_raket4", "copilotatgm3");
   private static final List<String> IGLA = List.of("igla", "igla2");

   public ResourceLocation getModelResource(Ka52Entity animatable) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/ka52.geo.json");
   }

   @Nullable
   public TransformContext<Ka52Entity> collectTransform(String boneName) {
      TransformContext<Ka52Entity> missile = missile(boneName, "ATGM", PILOT_ATGM);
      if (missile == null) {
         missile = missile(boneName, "ATGM-Wire", COPILOT_ATGM);
      }

      if (missile == null) {
         missile = missile(boneName, "Igla", IGLA);
      }

      if (missile != null) {
         return missile;
      }

      return switch (boneName) {
         case "rotor1" -> (bone, v, s) -> bone.setRotY(-Mth.lerp(s.getPartialTick(), v.getPropellerRotO(), v.getPropellerRot()));
         case "rotor2" -> (bone, v, s) -> bone.setRotY(Mth.lerp(s.getPartialTick(), v.getPropellerRotO(), v.getPropellerRot()));
         case "gearleft" -> (bone, v, s) -> {
            float g = v.gear(s.getPartialTick());
            bone.setRotY(10.0F * g * (float) (Math.PI / 180.0));
            bone.setRotX(-70.0F * g * (float) (Math.PI / 180.0));
            bone.setPosX(-10.0F * g);
         };
         case "gearright" -> (bone, v, s) -> {
            float g = v.gear(s.getPartialTick());
            bone.setRotY(-10.0F * g * (float) (Math.PI / 180.0));
            bone.setRotX(-70.0F * g * (float) (Math.PI / 180.0));
            bone.setPosX(10.0F * g);
         };
         case "gearfront" -> (bone, v, s) -> bone.setRotX(-55.0F * v.gear(s.getPartialTick()) * (float) (Math.PI / 180.0));
         case "barrel2" -> (bone, v, s) -> {
            bone.setRotY(v.cannonYaw(s.getPartialTick()) * (float) (Math.PI / 180.0));
            bone.setRotX(-v.cannonPitch(s.getPartialTick()) * (float) (Math.PI / 180.0));
         };
         case "GUN" -> (bone, v, s) -> {
            ModelBoneTransforms.clearRecoilOffsets(bone);
            if (v.getCannonRecoilTime() > 0 && "Cannon".equals(CannonRecoilTransforms.gunnerGunName(v))) {
               CannonRecoilTransforms.apply(bone, v, CannonRecoilTransforms.Profile.ABRAMS);
            }
         };
         default -> super.collectTransform(boneName);
      };
   }

   @Nullable
   private static TransformContext<Ka52Entity> missile(String boneName, String weapon, List<String> order) {
      int k = order.indexOf(boneName);
      if (k < 0) {
         return null;
      }

      int count = order.size() - 1 - k;
      return (bone, v, s) -> bone.setHidden(v.fired(weapon, count));
   }
}

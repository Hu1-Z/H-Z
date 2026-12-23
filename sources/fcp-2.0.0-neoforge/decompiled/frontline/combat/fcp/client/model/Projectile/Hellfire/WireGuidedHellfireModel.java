package frontline.combat.fcp.client.model.Projectile.Hellfire;

import com.atsuishio.superbwarfare.Mod;
import frontline.combat.fcp.entity.projectile.Hellfire.WireGuidedHellfireEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class WireGuidedHellfireModel extends GeoModel<WireGuidedHellfireEntity> {
   public ResourceLocation getAnimationResource(WireGuidedHellfireEntity entity) {
      return Mod.loc("animations/javelin.animation.json");
   }

   public ResourceLocation getModelResource(WireGuidedHellfireEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/hellfire.geo.json");
   }

   public ResourceLocation getTextureResource(WireGuidedHellfireEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/hellfire/hellfire.png");
   }
}

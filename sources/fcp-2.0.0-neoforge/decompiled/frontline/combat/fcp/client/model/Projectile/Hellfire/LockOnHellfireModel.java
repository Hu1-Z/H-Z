package frontline.combat.fcp.client.model.Projectile.Hellfire;

import frontline.combat.fcp.entity.projectile.Hellfire.LockOnHellfireEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class LockOnHellfireModel extends GeoModel<LockOnHellfireEntity> {
   public ResourceLocation getAnimationResource(LockOnHellfireEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("superbwarfare", "animations/javelin.animation.json");
   }

   public ResourceLocation getModelResource(LockOnHellfireEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/hellfire.geo.json");
   }

   public ResourceLocation getTextureResource(LockOnHellfireEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/hellfire/hellfire.png");
   }
}

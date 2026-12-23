package frontline.combat.fcp.client.model.Projectile.Himars;

import frontline.combat.fcp.entity.projectile.Himars.HimarsMissileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HimarsMissileModel extends GeoModel<HimarsMissileEntity> {
   public ResourceLocation getAnimationResource(HimarsMissileEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("superbwarfare", "animations/javelin.animation.json");
   }

   public ResourceLocation getModelResource(HimarsMissileEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/himars_missile.geo.json");
   }

   public ResourceLocation getTextureResource(HimarsMissileEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/himars/dark_grey.png");
   }
}

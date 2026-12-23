package frontline.combat.fcp.client.model.Projectile.Sidewinder;

import com.atsuishio.superbwarfare.Mod;
import frontline.combat.fcp.entity.projectile.Sidewinder.SidewinderEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SidewinderModel extends GeoModel<SidewinderEntity> {
   public ResourceLocation getAnimationResource(SidewinderEntity entity) {
      return Mod.loc("animations/javelin.animation.json");
   }

   public ResourceLocation getModelResource(SidewinderEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/sidewinder.geo.json");
   }

   public ResourceLocation getTextureResource(SidewinderEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/sidewinder/sidewinder.png");
   }
}

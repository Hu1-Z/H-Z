package frontline.combat.fcp.client.model.Projectile.Malyutka;

import com.atsuishio.superbwarfare.Mod;
import frontline.combat.fcp.entity.projectile.Malyutka.MalyutkaEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MalyutkaModel extends GeoModel<MalyutkaEntity> {
   public ResourceLocation getAnimationResource(MalyutkaEntity entity) {
      return Mod.loc("animations/javelin.animation.json");
   }

   public ResourceLocation getModelResource(MalyutkaEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "geo/malyutka.geo.json");
   }

   public ResourceLocation getTextureResource(MalyutkaEntity entity) {
      return ResourceLocation.fromNamespaceAndPath("fcp", "textures/entity/malyutka/malyutka.png");
   }
}

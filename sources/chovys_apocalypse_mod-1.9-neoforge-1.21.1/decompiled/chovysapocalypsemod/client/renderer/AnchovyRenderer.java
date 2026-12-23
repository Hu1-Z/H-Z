package chovysapocalypsemod.client.renderer;

import chovysapocalypsemod.client.model.Modelanchovy;
import chovysapocalypsemod.entity.AnchovyEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class AnchovyRenderer extends MobRenderer<AnchovyEntity, Modelanchovy<AnchovyEntity>> {
   public AnchovyRenderer(Context context) {
      super(context, new Modelanchovy(context.bakeLayer(Modelanchovy.LAYER_LOCATION)), 0.5F);
   }

   public ResourceLocation getTextureLocation(AnchovyEntity entity) {
      return ResourceLocation.parse("chovys_apocalypse_mod:textures/entities/anchovymob.png");
   }
}

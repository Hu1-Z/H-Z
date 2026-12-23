package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modelbrass_cube;
import net.mcreator.createstuffadditions.entity.BrassCubeREntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BrassCubeRRenderer extends MobRenderer<BrassCubeREntity, Modelbrass_cube<BrassCubeREntity>> {
   public BrassCubeRRenderer(Context context) {
      super(context, new Modelbrass_cube(context.bakeLayer(Modelbrass_cube.LAYER_LOCATION)), 0.0F);
   }

   public ResourceLocation getTextureLocation(BrassCubeREntity entity) {
      return entity.getPersistentData().getBoolean("tagBall")
         ? ResourceLocation.parse("create_sa:textures/entities/balloon.png")
         : ResourceLocation.parse("create_sa:textures/entities/brass_cube.png");
   }
}

package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modelmagnet_module;
import net.mcreator.createstuffadditions.entity.MagnetModuleEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class MagnetModuleRenderer extends MobRenderer<MagnetModuleEntity, Modelmagnet_module<MagnetModuleEntity>> {
   public MagnetModuleRenderer(Context context) {
      super(context, new Modelmagnet_module(context.bakeLayer(Modelmagnet_module.LAYER_LOCATION)), 0.0F);
   }

   public ResourceLocation getTextureLocation(MagnetModuleEntity entity) {
      return ResourceLocation.parse("create_sa:textures/entities/magnet_module.png");
   }
}

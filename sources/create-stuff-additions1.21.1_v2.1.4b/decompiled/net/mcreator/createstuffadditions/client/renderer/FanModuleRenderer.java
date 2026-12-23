package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modelfan_module;
import net.mcreator.createstuffadditions.entity.FanModuleEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class FanModuleRenderer extends MobRenderer<FanModuleEntity, Modelfan_module<FanModuleEntity>> {
   public FanModuleRenderer(Context context) {
      super(context, new Modelfan_module(context.bakeLayer(Modelfan_module.LAYER_LOCATION)), 0.1F);
   }

   public ResourceLocation getTextureLocation(FanModuleEntity entity) {
      return entity.getPersistentData().getBoolean("tagActive")
         ? ResourceLocation.parse("create_sa:textures/entities/fan_module_on.png")
         : ResourceLocation.parse("create_sa:textures/entities/fan_module_off.png");
   }
}

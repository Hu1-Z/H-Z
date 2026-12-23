package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modeldrill_module;
import net.mcreator.createstuffadditions.entity.DrillModuleEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class DrillModuleRenderer extends MobRenderer<DrillModuleEntity, Modeldrill_module<DrillModuleEntity>> {
   public DrillModuleRenderer(Context context) {
      super(context, new Modeldrill_module(context.bakeLayer(Modeldrill_module.LAYER_LOCATION)), 0.0F);
   }

   public ResourceLocation getTextureLocation(DrillModuleEntity entity) {
      return entity.getPersistentData().getBoolean("tagActive")
         ? ResourceLocation.parse("create_sa:textures/entities/moving_drill_module.png")
         : ResourceLocation.parse("create_sa:textures/entities/static_drill_module.png");
   }
}

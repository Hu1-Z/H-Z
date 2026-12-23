package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modelbrass_drone;
import net.mcreator.createstuffadditions.entity.BrassDroneEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class BrassDroneRenderer extends MobRenderer<BrassDroneEntity, Modelbrass_drone<BrassDroneEntity>> {
   public BrassDroneRenderer(Context context) {
      super(context, new Modelbrass_drone(context.bakeLayer(Modelbrass_drone.LAYER_LOCATION)), 0.4F);
   }

   public ResourceLocation getTextureLocation(BrassDroneEntity entity) {
      if (!entity.getPersistentData().getBoolean("tagStatic")) {
         return ResourceLocation.parse("create_sa:textures/entities/brass_drone/active_drone_1.png");
      } else {
         return entity.getPersistentData().getDouble("tagRotate") == 2.0
            ? ResourceLocation.parse("create_sa:textures/entities/brass_drone/active_drone_2.png")
            : ResourceLocation.parse("create_sa:textures/entities/brass_drone/static_drone.png");
      }
   }
}

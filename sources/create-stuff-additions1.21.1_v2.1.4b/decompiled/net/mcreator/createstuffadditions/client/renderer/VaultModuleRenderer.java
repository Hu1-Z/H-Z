package net.mcreator.createstuffadditions.client.renderer;

import net.mcreator.createstuffadditions.client.model.Modelvault_module;
import net.mcreator.createstuffadditions.entity.VaultModuleEntity;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.resources.ResourceLocation;

public class VaultModuleRenderer extends MobRenderer<VaultModuleEntity, Modelvault_module<VaultModuleEntity>> {
   public VaultModuleRenderer(Context context) {
      super(context, new Modelvault_module(context.bakeLayer(Modelvault_module.LAYER_LOCATION)), 0.0F);
   }

   public ResourceLocation getTextureLocation(VaultModuleEntity entity) {
      return ResourceLocation.parse("create_sa:textures/entities/vault_module.png");
   }
}

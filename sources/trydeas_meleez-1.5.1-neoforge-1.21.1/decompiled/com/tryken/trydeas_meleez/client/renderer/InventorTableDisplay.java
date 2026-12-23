package com.tryken.trydeas_meleez.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class InventorTableDisplay {
   public static BakedModel getPreviewModel(ItemStack stack) {
      ModelManager modelManager = Minecraft.getInstance().getModelManager();
      ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
      if (itemId == null) {
         return getFallback(stack);
      }

      ResourceLocation previewId = ResourceLocation.fromNamespaceAndPath("trydeas_meleez", "item/inventor_table_display/" + itemId.getPath());
      BakedModel model = modelManager.getModel(new ModelResourceLocation(previewId, "standalone"));
      BakedModel missingModel = modelManager.getMissingModel();
      return model == missingModel ? getFallback(stack) : model;
   }

   private static BakedModel getFallback(ItemStack stack) {
      return Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0);
   }
}

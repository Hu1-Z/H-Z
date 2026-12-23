package com.mrcrayfish.framework.platform.services;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;

public interface IClientHelper {
   BlockElement deserializeBlockElement(JsonElement var1, JsonDeserializationContext var2);

   BakedModel getBakedModel(ModelResourceLocation var1);

   String getStandaloneModelVariant();

   void setScrollingState(AbstractSelectionList<?> var1, boolean var2);
}

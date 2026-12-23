package com.tacz.guns.client.resource.pojo.display.block;

import com.google.gson.annotations.SerializedName;
import com.tacz.guns.client.resource.pojo.display.IDisplay;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.resources.ResourceLocation;

public class BlockDisplay implements IDisplay {
   @SerializedName("model")
   private ResourceLocation modelLocation;
   @SerializedName("texture")
   private ResourceLocation modelTexture;
   @SerializedName("transforms")
   private ItemTransforms transforms;

   public ResourceLocation getModelLocation() {
      return this.modelLocation;
   }

   public ResourceLocation getModelTexture() {
      return this.modelTexture;
   }

   public ItemTransforms getTransforms() {
      return this.transforms;
   }

   @Override
   public void init() {
      if (this.modelTexture != null) {
         this.modelTexture = converter.idToFile(this.modelTexture);
      }
   }
}

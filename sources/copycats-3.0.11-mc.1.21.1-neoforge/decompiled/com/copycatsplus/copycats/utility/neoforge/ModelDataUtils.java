package com.copycatsplus.copycats.utility.neoforge;

import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import net.neoforged.neoforge.client.model.data.ModelData.Builder;

public class ModelDataUtils {
   public static Builder mergeData(ModelData data1, ModelData data2) {
      Builder builder = ModelData.builder();
      copyModelData(data1, builder);
      copyModelData(data2, builder);
      return builder;
   }

   public static void copyModelData(ModelData from, Builder to) {
      for (ModelProperty<?> property : from.getProperties()) {
         copyModelProperty(to, from, property);
      }
   }

   static <T> void copyModelProperty(Builder to, ModelData from, ModelProperty<T> property) {
      to.with(property, from.get(property));
   }
}

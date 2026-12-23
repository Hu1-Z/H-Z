package net.conczin.immersive_furniture.client.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockModel;

public class CompositeBlockModel {
   public final Map<Integer, FurnitureData.Element> indexToElement;
   public final Map<Integer, Map<RenderType, BlockModel>> models = new LinkedHashMap<>();

   public CompositeBlockModel(Map<Integer, FurnitureData.Element> indexToElement) {
      this.indexToElement = indexToElement;
   }

   public void addModel(RenderType type, Map<Integer, BlockModel> model) {
      for (Entry<Integer, BlockModel> entry : model.entrySet()) {
         if (!entry.getValue().getElements().isEmpty()) {
            this.models.computeIfAbsent(entry.getKey(), k -> new LinkedHashMap<>()).put(type, entry.getValue());
         }
      }
   }

   public FurnitureData.Element getElement(int index) {
      return this.indexToElement.get(index);
   }
}

package net.mehvahdjukaar.supplementaries.client.renderers.entities.models;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;

public class LazyModelPart implements Supplier<ModelPart> {
   private final ModelLayerLocation location;
   private final String partName;
   private ModelPart instance;

   public LazyModelPart(ModelLayerLocation location, String partName) {
      this.location = location;
      this.partName = partName;
   }

   public static LazyModelPart of(ModelLayerLocation location, String partName) {
      return new LazyModelPart(location, partName);
   }

   public ModelPart get() {
      if (this.instance == null) {
         this.instance = Minecraft.getInstance().getEntityModels().bakeLayer(this.location).getChild(this.partName);
      }

      return this.instance;
   }
}

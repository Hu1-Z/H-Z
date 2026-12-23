package com.railwayteam.railways.content.custom_tracks.casing;

import com.railwayteam.railways.mixin.client.AccessorPartialModel;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.time.Clock;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

public class RuntimeFakePartialModel {
   private static ResourceLocation runtime_ify(ResourceLocation loc, BakedModel model) {
      return ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), "runtime/" + Clock.systemUTC().millis() + "/" + model.hashCode() + "/" + loc.getPath());
   }

   public static PartialModel make(ResourceLocation loc, BakedModel bakedModel) {
      boolean tooLate = AccessorPartialModel.railways$getPopulateOnInit();
      AccessorPartialModel.railways$setPopulateOnInit(false);
      ResourceLocation id = runtime_ify(loc, bakedModel);
      PartialModel partialModel = PartialModel.of(id);
      ((AccessorPartialModel)partialModel).railways$setBakedModel(bakedModel);
      AccessorPartialModel.railways$getALL().remove(id);
      AccessorPartialModel.railways$setPopulateOnInit(tooLate);
      return partialModel;
   }
}

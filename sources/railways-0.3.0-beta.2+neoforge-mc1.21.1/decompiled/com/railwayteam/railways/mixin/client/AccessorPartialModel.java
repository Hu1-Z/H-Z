package com.railwayteam.railways.mixin.client;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import java.util.concurrent.ConcurrentMap;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PartialModel.class)
public interface AccessorPartialModel {
   @Accessor(value = "ALL", remap = false)
   static ConcurrentMap<ResourceLocation, PartialModel> railways$getALL() {
      throw new AssertionError();
   }

   @Accessor(value = "populateOnInit", remap = false)
   static void railways$setPopulateOnInit(boolean tooLate) {
      throw new AssertionError();
   }

   @Accessor(value = "populateOnInit", remap = false)
   static boolean railways$getPopulateOnInit() {
      throw new AssertionError();
   }

   @Accessor(value = "bakedModel", remap = false)
   void railways$setBakedModel(BakedModel var1);

   @Accessor(value = "bakedModel", remap = false)
   BakedModel railways$getBakedModel();
}

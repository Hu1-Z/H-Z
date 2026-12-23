package signplates.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;
import net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional;

@EventBusSubscriber(modid = "sign_plates", bus = Bus.MOD, value = Dist.CLIENT)
public final class PlateModels {
   @SubscribeEvent
   public static void register(RegisterAdditional event) {
      for (ResourceLocation id : PlateBakedModel.componentIds()) {
         event.register(ModelResourceLocation.standalone(id));
      }
   }

   @SubscribeEvent
   public static void bake(ModifyBakingResult event) {
      Map<ModelResourceLocation, BakedModel> parts = new HashMap<>();

      for (ResourceLocation id : PlateBakedModel.componentIds()) {
         ModelResourceLocation key = ModelResourceLocation.standalone(id);
         BakedModel model = (BakedModel)event.getModels().get(key);
         if (model != null) {
            parts.put(key, model);
         }
      }

      PlateBakedModel.Caches caches = new PlateBakedModel.Caches();
      Map<ModelResourceLocation, BakedModel> immutableParts = Map.copyOf(parts);
      event.getModels()
         .replaceAll(
            (id, modelx) -> (BakedModel)(id.id().getNamespace().equals("sign_plates") && id.id().getPath().equals("sign_plate")
               ? new PlateBakedModel(modelx, immutableParts, caches)
               : modelx)
         );
   }
}

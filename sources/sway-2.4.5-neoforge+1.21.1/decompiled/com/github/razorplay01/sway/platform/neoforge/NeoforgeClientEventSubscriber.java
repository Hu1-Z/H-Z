package com.github.razorplay01.sway.platform.neoforge;

import com.github.razorplay01.sway.ModTemplate;
import com.github.razorplay01.sway.api.SwayAPI;
import com.github.razorplay01.sway.platform.neoforge.util.SwayModel;
import java.util.Map.Entry;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult;

@EventBusSubscriber(modid = "sway", value = Dist.CLIENT)
public class NeoforgeClientEventSubscriber {
   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      ModTemplate.onInitializeClient();
   }

   @SubscribeEvent
   public static void onModelBaking(ModifyBakingResult event) {
      for (Entry<ModelResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
         ModelResourceLocation location = entry.getKey();
         Block block = (Block)BuiltInRegistries.BLOCK.get(location.id());
         if (block != null && SwayAPI.isInteractive(block.defaultBlockState().getBlock())) {
            event.getModels().put(location, new SwayModel(entry.getValue()));
         }
      }
   }
}

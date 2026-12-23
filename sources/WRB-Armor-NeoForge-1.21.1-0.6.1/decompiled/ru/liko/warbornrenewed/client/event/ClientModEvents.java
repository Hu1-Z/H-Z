package ru.liko.warbornrenewed.client.event;

import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;
import ru.liko.warbornrenewed.client.renderer.WarbornCuriosArmorLayer;

@EventBusSubscriber(modid = "warbornrenewed", bus = Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
   @SubscribeEvent
   public static void registerEntityLayers(AddLayers event) {
      if (event != null) {
         for (Model model : event.getSkins()) {
            PlayerRenderer playerRenderer = (PlayerRenderer)event.getSkin(model);
            if (playerRenderer != null) {
               playerRenderer.addLayer(new WarbornCuriosArmorLayer(playerRenderer));
            }
         }
      }
   }
}

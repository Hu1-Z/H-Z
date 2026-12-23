package com.concorddeco.client.binoculars;

import com.concorddeco.init.ModItems;
import com.concorddeco.item.BinocularsItem;
import com.concorddeco.platform.Hud;
import com.concorddeco.platform.Ids;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;

@EventBusSubscriber(modid = "concord_deco", bus = Bus.MOD, value = Dist.CLIENT)
public final class BinocularsSetup {
   private BinocularsSetup() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(
         () -> ItemProperties.register(
            ModItems.BINOCULARS.get(),
            Ids.of("concord_deco", "scoping"),
            (stack, level, entity, seed) -> entity != null
                  && BinocularsItem.isLookingThrough(entity)
                  && entity.getItemInHand(entity.getUsedItemHand()) == stack
               ? 1.0F
               : 0.0F
         )
      );
   }

   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
      event.registerShader(
         new ShaderInstance(event.getResourceProvider(), Ids.of("concord_deco", "binoculars_blur"), DefaultVertexFormat.POSITION_TEX),
         BinocularsBlur::setShader
      );
   }

   @SubscribeEvent
   public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
      event.registerBelowAll(Hud.id("binoculars"), Hud.overlay(BinocularsOverlay.INSTANCE));
   }

   @SubscribeEvent
   public static void onAddLayers(AddLayers event) {
      for (Model skin : event.getSkins()) {
         LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer = (LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>)event.getSkin(
            skin
         );
         if (renderer != null) {
            renderer.addLayer(new BinocularsLayer(renderer));
         }
      }
   }
}

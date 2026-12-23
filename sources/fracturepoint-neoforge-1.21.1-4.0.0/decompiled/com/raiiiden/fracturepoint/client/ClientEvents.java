package com.raiiiden.fracturepoint.client;

import com.raiiiden.fracturepoint.client.fx.HitSparks;
import com.raiiiden.fracturepoint.client.gui.GearRadialScreen;
import com.raiiiden.fracturepoint.client.gui.VisionFade;
import com.raiiiden.fracturepoint.client.gui.VisorWeather;
import com.raiiiden.fracturepoint.client.hand.PhantomHand;
import com.raiiiden.fracturepoint.client.render.GearMotion;
import com.raiiiden.fracturepoint.client.render.HelmetBeams;
import com.raiiiden.fracturepoint.client.vision.VisionClient;
import com.raiiiden.fracturepoint.gear.FilterActions;
import com.raiiiden.fracturepoint.gear.GearTooltips;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.pack.PackContent;
import com.raiiiden.fracturepoint.pack.PlateMaterial;
import com.raiiiden.fracturepoint.pack.PlateTier;
import com.raiiiden.fracturepoint.plate.PlateActions;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent.Stage;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.GAME, value = Dist.CLIENT)
public final class ClientEvents {
   private ClientEvents() {
   }

   private static void handleKeys() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.player != null && minecraft.screen == null) {
         while (Keys.GEAR_MENU.consumeClick()) {
            if (minecraft.screen == null) {
               GearRadialScreen.open();
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      handleKeys();
      VisionClient.tick();
      PhantomHand.tick();
      GearMotion.tick();
      VisionFade.tick();
      VisorWeather.tick();
   }

   @SubscribeEvent
   public static void onRenderStage(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_SKY) {
         HelmetBeams.level(true);
      }

      if (event.getStage() == Stage.AFTER_ENTITIES) {
         HelmetBeams.level(false);
      }

      if (event.getStage() == Stage.AFTER_PARTICLES) {
         HitSparks.afterParticles();
      }

      if (event.getStage() == Stage.AFTER_LEVEL) {
         VisionClient.process();
      }
   }

   @SubscribeEvent(receiveCanceled = true)
   public static void onRenderHand(RenderHandEvent event) {
      PhantomHand.render(event);
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      VisionClient.reset();
      PhantomHand.clear();
      VisorWeather.reset();
   }

   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      List<Component> tooltip = event.getToolTip();
      PlateActions.InsertPlate plate = PlateActions.plateOf(stack);
      if (plate != null) {
         PlateTier tier = PackContent.tier(plate.tier());
         PlateMaterial material = PackContent.material(plate.material());
         if (tier != null) {
            tooltip.add(Component.translatable("tooltip.fracturepoint.plate.rating", new Object[]{tier.name()}).withStyle(ChatFormatting.GRAY));
         }

         if (material != null) {
            tooltip.add(Component.translatable("tooltip.fracturepoint.plate.material", new Object[]{material.name()}).withStyle(ChatFormatting.GRAY));
            tooltip.add(
               Component.translatable(
                     "tooltip.fracturepoint.plate.durability",
                     new Object[]{Math.round(PlateActions.durability(stack, material)), Math.round(material.durability())}
                  )
                  .withStyle(ChatFormatting.GRAY)
            );
            if (material.weight() > 0.0F) {
               tooltip.add(
                  Component.translatable("tooltip.fracturepoint.plate.weight", new Object[]{Math.round(material.weight() * 10.0F) / 10.0F})
                     .withStyle(ChatFormatting.GRAY)
               );
            }

            if (material.speedModifier() != 0.0F) {
               tooltip.add(
                  Component.translatable("tooltip.fracturepoint.plate.movement", new Object[]{Math.round(material.speedModifier() * 1000.0F) / 10.0F + "%"})
                     .withStyle(ChatFormatting.DARK_GRAY)
               );
            }
         }
      } else if (FilterActions.filterOf(stack) != null) {
         tooltip.add(Component.translatable("tooltip.fracturepoint.filter.item").withStyle(ChatFormatting.GRAY));
      } else {
         if (!Gear.is(stack)) {
            GearTooltips.appendPlates(stack, tooltip);
            GearTooltips.appendGoggles(stack, tooltip);
         }
      }
   }
}

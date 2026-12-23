package net.mcreator.createstuffadditions.events;

import net.mcreator.createstuffadditions.client.renderer.exoskeleton.AndesiteExoskeletonArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.AndesiteExoskeletonFirstPersonRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.BrassExoskeletonArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.BrassExoskeletonFirstPersonRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.CopperExoskeletonArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.CopperExoskeletonFirstPersonRenderer;
import net.mcreator.createstuffadditions.client.renderer.exoskeleton.NetheriteExoskeletonArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.jetpack.AndesiteJetpackArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.jetpack.BrassJetpackArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.jetpack.CopperJetpackArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.jetpack.NetheriteJetpackArmorRenderer;
import net.mcreator.createstuffadditions.client.renderer.jetpack.NetheriteJetpackFirstPersonRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {
   @SubscribeEvent
   public static void onTickPre(Pre event) {
      onTick(true);
   }

   @SubscribeEvent
   public static void onTickPost(Post event) {
      onTick(false);
   }

   public static void onTick(boolean isPreEvent) {
      if (isGameActive()) {
         Level world = Minecraft.getInstance().level;
         if (!isPreEvent) {
            NetheriteJetpackFirstPersonRenderer.clientTick();
            BrassExoskeletonFirstPersonRenderer.clientTick();
            AndesiteExoskeletonFirstPersonRenderer.clientTick();
            CopperExoskeletonFirstPersonRenderer.clientTick();
         }
      }
   }

   protected static boolean isGameActive() {
      return Minecraft.getInstance().level != null && Minecraft.getInstance().player != null;
   }

   @EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
   public static class ModBusEvents {
      @SubscribeEvent
      public static void addEntityRendererLayers(AddLayers event) {
         EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
         BrassJetpackArmorRenderer.registerOnAll(dispatcher);
         AndesiteJetpackArmorRenderer.registerOnAll(dispatcher);
         CopperJetpackArmorRenderer.registerOnAll(dispatcher);
         NetheriteJetpackArmorRenderer.registerOnAll(dispatcher);
         BrassExoskeletonArmorRenderer.registerOnAll(dispatcher);
         AndesiteExoskeletonArmorRenderer.registerOnAll(dispatcher);
         CopperExoskeletonArmorRenderer.registerOnAll(dispatcher);
         NetheriteExoskeletonArmorRenderer.registerOnAll(dispatcher);
      }
   }
}

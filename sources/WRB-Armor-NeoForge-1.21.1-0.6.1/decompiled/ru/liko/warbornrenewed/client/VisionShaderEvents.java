package ru.liko.warbornrenewed.client;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import ru.liko.warbornrenewed.client.shader.VisionShaderManager;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(modid = "warbornrenewed", value = Dist.CLIENT)
public final class VisionShaderEvents {
   private VisionShaderEvents() {
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc != null) {
         if ((mc.player == null || mc.level == null) && VisionShaderManager.isShaderActive()) {
            VisionShaderManager.disableShader();
         }
      }
   }

   @SubscribeEvent
   public static void onClientLogout(LoggingOut event) {
      VisionShaderManager.disableShader();
   }

   @EventBusSubscriber(modid = "warbornrenewed", value = Dist.CLIENT, bus = Bus.MOD)
   public static final class ClientInit {
      private ClientInit() {
      }

      @SubscribeEvent
      public static void onClientSetup(FMLClientSetupEvent event) {
         event.enqueueWork(VisionShaderManager::registerShaders);
      }

      @SubscribeEvent
      public static void registerReloadListener(RegisterClientReloadListenersEvent event) {
         event.registerReloadListener(new SimplePreparableReloadListener<Void>() {
            protected Void prepare(ResourceManager resourceManager, ProfilerFiller profilerFiller) {
               return null;
            }

            protected void apply(Void object, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
               VisionShaderManager.onResourceReload();
            }
         });
      }
   }
}

package org.admany.quantified.core.forge.wide;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.forge.commands.QuantifiedCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class QuantifiedForgeWideBootstrap {
   private static final Logger LOGGER = LoggerFactory.getLogger(QuantifiedForgeWideBootstrap.class);
   private static volatile boolean installed;

   private QuantifiedForgeWideBootstrap() {
   }

   public static void install(FMLJavaModLoadingContext context) {
      if (!installed) {
         synchronized (QuantifiedForgeWideBootstrap.class) {
            if (!installed) {
               IEventBus modBus = context.getModEventBus();
               modBus.addListener(QuantifiedForgeWideBootstrap::onCommonSetup);
               modBus.addListener(QuantifiedForgeWideBootstrap::onClientSetup);
               MinecraftForge.EVENT_BUS.register(QuantifiedForgeWideBootstrap.LegacyForgeEvents.INSTANCE);
               bootstrapCore();
               installed = true;
            }
         }
      }
   }

   private static void onCommonSetup(FMLCommonSetupEvent event) {
      bootstrapCore();
   }

   private static void onClientSetup(FMLClientSetupEvent event) {
      QuantifiedCoreRuntime.onClientSetup(LOGGER);
      MinecraftForge.EVENT_BUS.addListener(renderEvent -> {
         if (renderEvent.phase == Phase.START) {
            QuantifiedCoreRuntime.onRenderTickStart(LOGGER);
         }
      });
   }

   private static void bootstrapCore() {
      QuantifiedCoreRuntime.bootstrap(LOGGER, new QuantifiedCoreRuntime.PlatformPaths(FMLPaths.GAMEDIR.get(), FMLPaths.CONFIGDIR.get()));
   }

   private static final class LegacyForgeEvents {
      private static final QuantifiedForgeWideBootstrap.LegacyForgeEvents INSTANCE = new QuantifiedForgeWideBootstrap.LegacyForgeEvents();

      @SubscribeEvent
      public void onServerStarting(ServerStartingEvent event) {
         QuantifiedCoreRuntime.onServerStarting(event.getServer());
      }

      @SubscribeEvent
      public void onRegisterCommands(RegisterCommandsEvent event) {
         QuantifiedCommand.register(event.getDispatcher());
         QuantifiedForgeWideBootstrap.LOGGER.debug("Quantified commands registered.");
      }

      @SubscribeEvent
      public void onServerStopping(ServerStoppingEvent event) {
         QuantifiedCoreRuntime.onServerStopping();
      }
   }
}

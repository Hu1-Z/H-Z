package org.admany.quantified.core.fabric.legacy;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.loader.api.FabricLoader;
import org.admany.quantified.core.common.platform.QuantifiedCoreRuntime;
import org.admany.quantified.core.common.util.LwjglRuntimeTuning;
import org.admany.quantified.core.fabric.commands.QuantifiedFabricCommand;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FabricLegacyEntrypoint {
   private static final Logger LOGGER = LoggerFactory.getLogger(FabricLegacyEntrypoint.class);

   private FabricLegacyEntrypoint() {
   }

   public static void startMain() {
      LwjglRuntimeTuning.ensureConfigured();
      FabricLoader loader = FabricLoader.getInstance();
      QuantifiedCoreRuntime.bootstrap(LOGGER, new QuantifiedCoreRuntime.PlatformPaths(loader.getGameDir(), loader.getConfigDir()));
      CommandRegistrationCallback.EVENT.register((CommandRegistrationCallback)(dispatcher, dedicated) -> {
         QuantifiedFabricCommand.register(dispatcher);
         LOGGER.debug("Quantified Fabric legacy commands registered.");
      });
      ServerLifecycleEvents.SERVER_STARTING.register(QuantifiedCoreRuntime::onServerStarting);
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)server -> QuantifiedCoreRuntime.onServerStopping());
   }

   public static void startClient() {
      QuantifiedCoreRuntime.onClientSetup(LOGGER);
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)client -> QuantifiedCoreRuntime.onRenderTickStart(LOGGER));
   }
}

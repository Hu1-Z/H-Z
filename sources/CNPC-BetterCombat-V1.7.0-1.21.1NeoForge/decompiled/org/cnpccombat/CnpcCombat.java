package org.cnpccombat;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.cnpccombat.config.CnpcCombatConfig;
import org.cnpccombat.logic.AnimationGroupRegistry;
import org.cnpccombat.network.CnpcNetwork;
import org.slf4j.Logger;

@Mod("cnpccombat")
public final class CnpcCombat {
   public static final String MOD_ID = "cnpccombat";
   public static final Logger LOGGER = LogUtils.getLogger();

   public CnpcCombat(IEventBus modBus, ModContainer container) {
      modBus.addListener(CnpcNetwork::registerPayloads);
      container.registerConfig(Type.COMMON, CnpcCombatConfig.SPEC);
      IEventBus gameBus = NeoForge.EVENT_BUS;
      gameBus.addListener(CnpcCombat::onServerStarted);
      gameBus.addListener(CnpcCombat::onDatapackSync);
      LOGGER.info("CNPC BetterCombat loaded");
   }

   private static void onServerStarted(ServerStartedEvent event) {
      MinecraftServer server = event.getServer();

      try {
         AnimationGroupRegistry.reload(server.getResourceManager());
      } catch (Throwable t) {
         LOGGER.error("Failed to scan Better Combat weapon_attributes", t);
      }
   }

   private static void onDatapackSync(OnDatapackSyncEvent event) {
      ServerPlayer player = event.getPlayer();
      if (player == null) {
         MinecraftServer server = event.getPlayerList().getServer();

         try {
            AnimationGroupRegistry.reload(server.getResourceManager());
         } catch (Throwable t) {
            LOGGER.error("Failed to reload Better Combat weapon_attributes", t);
         }

         CnpcNetwork.broadcastAnimGroups();
      } else {
         CnpcNetwork.sendAnimGroups(player);
      }
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("cnpccombat", path);
   }
}

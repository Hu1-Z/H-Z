package net.conczin.immersive_furniture.neoforge;

import java.util.concurrent.CompletableFuture;
import net.conczin.immersive_furniture.Client;
import net.conczin.immersive_furniture.block.entity.BlockEntityTypes;
import net.conczin.immersive_furniture.client.model.FurnitureBakedModelWrapper;
import net.conczin.immersive_furniture.client.renderer.FurnitureBlockEntityRenderer;
import net.conczin.immersive_furniture.client.renderer.SittingEntityRenderer;
import net.conczin.immersive_furniture.data.FurnitureDataManager;
import net.conczin.immersive_furniture.entity.Entities;
import net.conczin.immersive_furniture.neoforge.client.NeoForgeFurnitureBakedModelWrapper;
import net.conczin.immersive_furniture.network.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

@Mod(value = "immersive_furniture", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "immersive_furniture", value = Dist.CLIENT)
public final class ClientNeoForge {
   @SubscribeEvent
   public static void onEntityRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer(BlockEntityTypes.FURNITURE, FurnitureBlockEntityRenderer::new);
      event.registerEntityRenderer(Entities.SITTING, SittingEntityRenderer::new);
   }

   @SubscribeEvent
   public static void registerNetwork(RegisterPayloadHandlersEvent event) {
      Network.registerClientSender(x$0 -> PacketDistributor.sendToServer(x$0, new CustomPacketPayload[0]));
   }

   @SubscribeEvent
   public static void onClientConnected(LoggingIn event) {
      if (!Minecraft.getInstance().isLocalServer()) {
         FurnitureDataManager.setWorldRoot();
      }
   }

   @SubscribeEvent
   public static void onReload(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(
         (preparationBarrier, resourceManager, profilerFiller, profilerFiller1, backgroundExecutor, gameExecutor) -> CompletableFuture.supplyAsync(
               () -> null, backgroundExecutor
            )
            .thenCompose(preparationBarrier::wait)
            .thenRunAsync(Client::onResourceReload, gameExecutor)
      );
   }

   static {
      FurnitureBakedModelWrapper.model = new NeoForgeFurnitureBakedModelWrapper();
   }
}

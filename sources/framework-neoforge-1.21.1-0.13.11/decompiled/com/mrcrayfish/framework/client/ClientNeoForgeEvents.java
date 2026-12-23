package com.mrcrayfish.framework.client;

import com.mrcrayfish.framework.api.event.ClientConnectionEvents;
import com.mrcrayfish.framework.api.event.ClientEvents;
import com.mrcrayfish.framework.api.event.InputEvents;
import com.mrcrayfish.framework.api.event.ScreenEvents;
import com.mrcrayfish.framework.api.event.TickEvents;
import com.mrcrayfish.framework.config.FrameworkConfigManager;
import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.ClientTickEvent.Pre;
import net.neoforged.neoforge.client.event.ContainerScreenEvent.Render.Background;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.ScreenEvent.Closing;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;

public class ClientNeoForgeEvents {
   @SubscribeEvent
   public void onClientPlayerLoggingIn(LoggingIn event) {
      FrameworkConfigManager.getInstance().loadDefaultSyncConfigsIfUnloaded();
      ClientConnectionEvents.LOGGING_IN.post().handle(event.getPlayer(), event.getMultiPlayerGameMode(), event.getConnection());
   }

   @SubscribeEvent
   public void onClientPlayerLoggingOut(LoggingOut event) {
      ClientConnectionEvents.LOGGING_OUT.post().handle(event.getConnection());
   }

   @SubscribeEvent
   public void onAfterDrawBackground(Background event) {
      ScreenEvents.AFTER_DRAW_CONTAINER_BACKGROUND.post().handle(event.getContainerScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY());
   }

   @SubscribeEvent
   public void onClientTickPre(Pre event) {
      TickEvents.START_CLIENT.post().handle();
   }

   @SubscribeEvent
   public void onClientTickPost(Post event) {
      TickEvents.END_CLIENT.post().handle();
   }

   @SubscribeEvent
   public void onKey(Key event) {
      InputEvents.KEY.post().handle(event.getKey(), event.getScanCode(), event.getAction(), event.getModifiers());
   }

   @SubscribeEvent
   public void onInteraction(InteractionKeyMappingTriggered event) {
      if (InputEvents.CLICK.post().handle(event.isAttack(), event.isUseItem(), event.isPickBlock(), event.getHand())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public void onScreenInit(net.neoforged.neoforge.client.event.ScreenEvent.Init.Post event) {
      ScreenEvents.INIT.post().handle(event.getScreen());
      List<AbstractWidget> widgets = event.getListenersList()
         .stream()
         .filter(listener -> listener instanceof AbstractWidget)
         .map(listener -> (AbstractWidget)listener)
         .toList();
      ScreenEvents.MODIFY_WIDGETS.post().handle(event.getScreen(), widgets, event::addListener, event::removeListener);
   }

   @SubscribeEvent
   public void onRenderFramePre(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
      TickEvents.START_RENDER.post().handle(event.getPartialTick());
   }

   @SubscribeEvent
   public void onRenderFramePost(net.neoforged.neoforge.client.event.RenderFrameEvent.Post event) {
      TickEvents.END_RENDER.post().handle(event.getPartialTick());
   }

   @SubscribeEvent
   public void onScreenRenderPre(net.neoforged.neoforge.client.event.ScreenEvent.Render.Pre event) {
      ScreenEvents.BEFORE_DRAW.post().handle(event.getScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
   }

   @SubscribeEvent
   public void onScreenRenderPost(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post event) {
      ScreenEvents.AFTER_DRAW.post().handle(event.getScreen(), event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick());
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onScreenOpen(Opening event) {
      ScreenEvents.OPENED.post().handle(event.getNewScreen());
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public void onScreenOpen(Closing event) {
      ScreenEvents.CLOSED.post().handle(event.getScreen());
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public void onInputUpdate(MovementInputUpdateEvent event) {
      ClientEvents.PLAYER_INPUT_UPDATE.post().handle(event.getEntity(), event.getInput());
   }
}

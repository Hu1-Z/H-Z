package net.mehvahdjukaar.supplementaries.common.events.platform;

import com.mojang.datafixers.util.Either;
import net.mehvahdjukaar.supplementaries.client.cannon.CannonController;
import net.mehvahdjukaar.supplementaries.client.hud.SelectableContainerItemHud;
import net.mehvahdjukaar.supplementaries.common.events.ClientEvents;
import net.mehvahdjukaar.supplementaries.common.items.SelectableContainerItem;
import net.mehvahdjukaar.supplementaries.common.items.components.SelectableContainerContent;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.PaintingTooltip;
import net.mehvahdjukaar.supplementaries.common.items.tooltip_components.SherdTooltip;
import net.mehvahdjukaar.supplementaries.common.misc.songs.SongsManager;
import net.mehvahdjukaar.supplementaries.common.utils.IQuiverPlayer;
import net.mehvahdjukaar.supplementaries.common.utils.SlotReference;
import net.mehvahdjukaar.supplementaries.configs.ClientConfigs;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.HangingEntityItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.block.entity.DecoratedPotPatterns;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre;
import net.neoforged.neoforge.client.event.RenderHighlightEvent.Block;
import net.neoforged.neoforge.client.event.RenderTooltipEvent.GatherComponents;
import net.neoforged.neoforge.client.event.ScreenEvent.Opening;
import net.neoforged.neoforge.client.event.ScreenEvent.Init.Post;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

public class ClientEventsForge {
   static boolean mutex = false;
   private static boolean firstScreenShown;

   public static void init() {
      NeoForge.EVENT_BUS.register(ClientEventsForge.class);
   }

   @SubscribeEvent
   public static void onScreenDrawPost(Post event) {
      if (!firstScreenShown && event.getScreen() instanceof TitleScreen) {
         ClientEvents.onFirstScreen(event.getScreen());
         firstScreenShown = true;
      }
   }

   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      if (event.getEntity() != null) {
         ClientEvents.onItemTooltip(event.getItemStack(), event.getContext(), event.getFlags(), event.getToolTip());
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onScreenInit(Post event) {
      ClientEvents.addConfigButton(event.getScreen(), event.getListenersList(), event::addListener, event::removeListener);
   }

   @SubscribeEvent
   public static void onClientEndTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post event) {
      ClientEvents.onClientTick(Minecraft.getInstance());
   }

   @SubscribeEvent
   public static void onLoggingOut(LoggingOut event) {
      ClientEvents.onDisconnect();
   }

   @SubscribeEvent
   public static void onKeyPress(Key event) {
      Minecraft mc = Minecraft.getInstance();
      int action = event.getAction();
      if (mc.screen == null && ClientRegistry.QUIVER_KEYBIND.matches(event.getKey(), event.getScanCode()) && mc.player instanceof IQuiverPlayer qe) {
         if (action == 2 || action == 1) {
            SelectableContainerItemHud.getInstance().setUsingKeybind(qe.supplementaries$getQuiverSlot(), mc.player);
         } else if (action == 0) {
            SelectableContainerItemHud.getInstance().setUsingKeybind(SlotReference.EMPTY, mc.player);
         }
      }
   }

   @SubscribeEvent
   public static void onMouseScrolled(MouseScrollingEvent event) {
      if (ClientEvents.onMouseScrolled(event.getScrollDeltaY())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onClickInput(InteractionKeyMappingTriggered event) {
      if (event.isAttack() && CannonController.onPlayerAttack()) {
         event.setCanceled(true);
         event.setSwingHand(false);
      } else if (event.isUseItem() && CannonController.onPlayerUse()) {
         event.setCanceled(true);
         event.setSwingHand(false);
      }
   }

   @SubscribeEvent
   public static void renderHandEvent(RenderHandEvent event) {
      if (CannonController.isActive()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderGuiOverlayPre(Pre event) {
      if (CannonController.cancelsXPBar()) {
         ResourceLocation overlay = event.getName();
         if (overlay == VanillaGuiLayers.EXPERIENCE_BAR || overlay == VanillaGuiLayers.EXPERIENCE_LEVEL) {
            event.setCanceled(true);
         }
      }

      if (CannonController.cancelsHotBar()) {
         ResourceLocation overlay = event.getName();
         if (overlay == VanillaGuiLayers.HOTBAR) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void onCameraSetup(ComputeCameraAngles event) {
      double wobble = ClientEvents.getRopeWobble(event.getPartialTick());
      if (wobble != 0.0) {
         event.setRoll((float)(event.getRoll() + wobble));
      }
   }

   @SubscribeEvent
   public static void onPlayerDeath(Opening event) {
      if (!mutex && event.getNewScreen() instanceof DeathScreen && event.getCurrentScreen() instanceof ChatScreen cs && ClientConfigs.Tweaks.DEATH_CHAT.get()) {
         mutex = true;
         cs.charTyped('-', 0);
         cs.keyPressed(257, 0, 0);
         mutex = false;
      }
   }

   @SubscribeEvent
   public static void onSoundPlay(PlaySoundSourceEvent event) {
      SongsManager.recordNoteFromSound(event.getSound(), event.getName());
   }

   @SubscribeEvent
   public static void onGatherTooltipComponents(GatherComponents event) {
      ItemStack stack = event.getItemStack();
      if (!stack.isEmpty()) {
         Item i = stack.getItem();
         if (ClientConfigs.Tweaks.SHERDS_TOOLTIPS.get()) {
            ResourceKey<DecoratedPotPattern> pattern = DecoratedPotPatterns.getPatternFromItem(i);
            if (pattern != null && i != Items.BRICK) {
               event.getTooltipElements().add(Either.right(new SherdTooltip(pattern)));
            }
         }

         if (ClientConfigs.Tweaks.PAINTINGS_TOOLTIPS.get() && i instanceof HangingEntityItem) {
            CustomData customData = (CustomData)stack.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY);
            if (!customData.isEmpty() && customData.contains("variant")) {
               PaintingTooltip paintingTooltip = PaintingTooltip.create(customData);
               if (paintingTooltip != null) {
                  event.getTooltipElements().add(Either.right(paintingTooltip));
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRenderOutline(Block event) {
      if (CannonController.isActive()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onAddTooltips(GatherComponents event) {
      ItemStack stack = event.getItemStack();
      if (stack.getItem() instanceof SelectableContainerItem<?, ?> si) {
         SelectableContainerContent<?> data = (SelectableContainerContent<?>)stack.get(si.getComponentType());
         if (data == null) {
            return;
         }

         ItemStack selected = data.getSelected();
         if (selected.getItem() instanceof SelectableContainerItem) {
            return;
         }

         GatherComponents newEvent = new GatherComponents(
            selected, event.getScreenWidth(), event.getScreenHeight(), event.getTooltipElements(), event.getMaxWidth()
         );
         NeoForge.EVENT_BUS.post(newEvent);
      }
   }
}

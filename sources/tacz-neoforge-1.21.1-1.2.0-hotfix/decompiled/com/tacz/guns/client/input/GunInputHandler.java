package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.client.gui.GunRefitScreen;
import com.tacz.guns.util.InputExtraCheck;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Post;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;

@EventBusSubscriber(value = Dist.CLIENT, modid = "tacz")
public final class GunInputHandler {
   private static final List<GunInputHandler.PressBinding> PRESS_BINDINGS = List.of(
      new GunInputHandler.PressBinding(UnloadKey.UNLOAD_KEY, UnloadKey::onUnloadPress),
      new GunInputHandler.PressBinding(AimKey.AIM_KEY, AimKey::onAimPress),
      new GunInputHandler.PressBinding(CrawlKey.CRAWL_KEY, CrawlKey::onCrawlPress),
      new GunInputHandler.PressBinding(ReloadKey.RELOAD_KEY, ReloadKey::onReloadPress),
      new GunInputHandler.PressBinding(InspectKey.INSPECT_KEY, InspectKey::onInspectPress),
      new GunInputHandler.PressBinding(FireSelectKey.FIRE_SELECT_KEY, FireSelectKey::onFireSelectPress),
      new GunInputHandler.PressBinding(MeleeKey.MELEE_KEY, MeleeKey::onMeleePress),
      new GunInputHandler.PressBinding(ZoomKey.ZOOM_KEY, ZoomKey::onZoomPress),
      new GunInputHandler.PressBinding(InteractKey.INTERACT_KEY, InteractKey::onInteractPress),
      new GunInputHandler.PressBinding(RefitKey.REFIT_KEY, RefitKey::onRefitPress),
      new GunInputHandler.PressBinding(ConfigKey.OPEN_CONFIG_KEY, ConfigKey::onOpenConfig)
   );

   private GunInputHandler() {
   }

   public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
      for (GunInputHandler.PressBinding binding : PRESS_BINDINGS) {
         event.register(binding.keyMapping());
      }

      event.register(ShootKey.SHOOT_KEY);
   }

   @SubscribeEvent
   public static void onKeyPress(Key event) {
      com.mojang.blaze3d.platform.InputConstants.Key key = InputConstants.getKey(event.getKey(), event.getScanCode());
      if (event.getAction() == 0) {
         onRelease(key);
      }

      if (event.getAction() == 1) {
         if (!closeRefitScreen(key)) {
            onPress(key);
         }
      }
   }

   @SubscribeEvent
   public static void onMousePress(Post event) {
      com.mojang.blaze3d.platform.InputConstants.Key key = Type.MOUSE.getOrCreate(event.getButton());
      if (event.getAction() == 0) {
         onRelease(key);
      }

      if (event.getAction() == 1) {
         onPress(key);
      }
   }

   @SubscribeEvent
   public static void onMousePressPre(Pre event) {
      if (event.getAction() == 1 && closeRefitScreen(Type.MOUSE.getOrCreate(event.getButton()))) {
         event.setCanceled(true);
      }
   }

   private static void onPress(com.mojang.blaze3d.platform.InputConstants.Key key) {
      for (GunInputHandler.PressBinding binding : PRESS_BINDINGS) {
         if (!InputExtraCheck.isInGame()) {
            return;
         }

         if (binding.keyMapping().isActiveAndMatches(key)) {
            binding.action().run();
            if (binding.keyMapping() == UnloadKey.UNLOAD_KEY) {
               return;
            }
         }
      }
   }

   private static boolean closeRefitScreen(com.mojang.blaze3d.platform.InputConstants.Key key) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.getOverlay() == null && mc.isWindowActive() && mc.screen instanceof GunRefitScreen refitScreen) {
         KeyMapping var4 = RefitKey.REFIT_KEY;
         if (key != InputConstants.UNKNOWN && key.equals(var4.getKey()) && var4.getKeyModifier().isActive(var4.getKeyConflictContext())) {
            refitScreen.onClose();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static void onRelease(com.mojang.blaze3d.platform.InputConstants.Key key) {
      for (GunInputHandler.PressBinding binding : PRESS_BINDINGS) {
         if (key.equals(binding.keyMapping().getKey())) {
            binding.keyMapping().setDown(false);
         }
      }

      if (key.equals(ShootKey.SHOOT_KEY.getKey())) {
         ShootKey.SHOOT_KEY.setDown(false);
      }
   }

   private record PressBinding(KeyMapping keyMapping, Runnable action) {
   }
}

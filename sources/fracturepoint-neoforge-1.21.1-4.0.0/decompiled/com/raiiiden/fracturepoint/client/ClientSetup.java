package com.raiiiden.fracturepoint.client;

import com.raiiiden.fracturepoint.FracturePoint;
import com.raiiiden.fracturepoint.client.compat.LambentHelmetLights;
import com.raiiiden.fracturepoint.client.compat.LambentShieldLights;
import com.raiiiden.fracturepoint.client.gui.BallisticsBenchScreen;
import com.raiiiden.fracturepoint.client.gui.GearDecorations;
import com.raiiiden.fracturepoint.client.gui.GearHud;
import com.raiiiden.fracturepoint.client.gui.GearScreen;
import com.raiiiden.fracturepoint.client.gui.PlateHitFeedback;
import com.raiiiden.fracturepoint.client.gui.StoredItemsTooltipComponent;
import com.raiiiden.fracturepoint.client.gui.VisionFade;
import com.raiiiden.fracturepoint.client.gui.WorkstationScreen;
import com.raiiiden.fracturepoint.client.render.FaceLight;
import com.raiiiden.fracturepoint.client.render.GearCurioRenderer;
import com.raiiiden.fracturepoint.client.render.GearRenderHook;
import com.raiiiden.fracturepoint.client.render.ShieldLayer;
import com.raiiiden.fracturepoint.gear.GearTooltips;
import com.raiiiden.fracturepoint.init.FPMenus;
import com.raiiiden.fracturepoint.pack.ArmorDefinition;
import com.raiiiden.fracturepoint.pack.Gear;
import com.raiiiden.fracturepoint.plate.PlateActions;
import com.raiiiden.fracturepoint.workstation.WorkstationBlock;
import com.raiiiden.packengine.common.armor.PackEngineArmorItem;
import com.raiiiden.packengine.common.init.PackEngineItems;
import com.raiiiden.packengine.common.item.PackEngineItem;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin.Model;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

@EventBusSubscriber(modid = "fracturepoint", bus = Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
   private ClientSetup() {
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      GearRenderHook.register();
      if (ModList.get().isLoaded("lambent")) {
         LambentHelmetLights.register();
      }

      if (ModList.get().isLoaded("lambent")) {
         LambentShieldLights.register();
      }

      event.enqueueWork(() -> {
         for (PackEngineArmorItem armor : PackEngineItems.getArmorItems()) {
            ArmorDefinition gear = Gear.of(armor);
            if (gear != null && gear.wornInCurios()) {
               CuriosRendererRegistry.register(armor, () -> new GearCurioRenderer(armor));
            }
         }
      });
   }

   @SubscribeEvent
   public static void onRegisterScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)FPMenus.GEAR.get(), GearScreen::new);
      event.register(
         (MenuType)FPMenus.WORKSTATION.get(),
         (menu, inventory, title) -> (AbstractContainerScreen)(menu.getKind() == WorkstationBlock.WorkstationKind.BALLISTICS_BENCH
            ? new BallisticsBenchScreen(menu, inventory, title)
            : new WorkstationScreen(menu, inventory, title))
      );
   }

   @SubscribeEvent
   public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
      event.register(Keys.GEAR_MENU);
   }

   @SubscribeEvent
   public static void onRegisterOverlays(RegisterGuiLayersEvent event) {
      event.registerBelow(VanillaGuiLayers.CAMERA_OVERLAYS, FracturePoint.id("gear_overlay"), GearHud.GEAR_OVERLAY);
      event.registerAbove(VanillaGuiLayers.ARMOR_LEVEL, FracturePoint.id("plates"), GearHud.PLATES);
      event.registerBelow(VanillaGuiLayers.CAMERA_OVERLAYS, FracturePoint.id("plate_hit"), PlateHitFeedback.OVERLAY);
      event.registerAboveAll(FracturePoint.id("vision_fade"), VisionFade.OVERLAY);
   }

   @SubscribeEvent
   public static void onRegisterDecorations(RegisterItemDecorationsEvent event) {
      for (PackEngineArmorItem armor : PackEngineItems.getArmorItems()) {
         ArmorDefinition gear = Gear.of(armor);
         if (gear != null) {
            if (gear.goggles() != null) {
               event.register(armor, GearDecorations.BATTERY);
            }

            if (gear.storage() != null) {
               event.register(armor, GearDecorations.STORAGE);
            }
         }
      }

      for (PackEngineItem item : PackEngineItems.getPackItems()) {
         if (PlateActions.plateOf(new ItemStack(item)) != null) {
            event.register(item, GearDecorations.PLATE);
         }
      }
   }

   @SubscribeEvent
   public static void onRegisterTooltips(RegisterClientTooltipComponentFactoriesEvent event) {
      event.register(GearTooltips.StoredItemsTooltip.class, StoredItemsTooltipComponent::new);
   }

   @SubscribeEvent
   public static void onAddLayers(AddLayers event) {
      for (Model skin : event.getSkins()) {
         if (event.getSkin(skin) instanceof PlayerRenderer renderer) {
            renderer.addLayer(new FaceLight(renderer));
            renderer.addLayer(new ShieldLayer(renderer));
         }
      }
   }
}

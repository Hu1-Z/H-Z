package com.tacz.guns.client.init;

import com.tacz.guns.api.client.other.ThirdPersonManager;
import com.tacz.guns.client.gui.overlay.DisplayCaseLockHintOverlay;
import com.tacz.guns.client.gui.overlay.GunHudOverlay;
import com.tacz.guns.client.gui.overlay.HeatBarOverlay;
import com.tacz.guns.client.gui.overlay.InteractKeyTextOverlay;
import com.tacz.guns.client.gui.overlay.KillAmountOverlay;
import com.tacz.guns.client.input.GunInputHandler;
import com.tacz.guns.client.renderer.item.AmmoItemRenderer;
import com.tacz.guns.client.renderer.item.AttachmentItemRenderer;
import com.tacz.guns.client.renderer.item.GunSmithTableItemRenderer;
import com.tacz.guns.client.renderer.scope.ScopeLensRenderer;
import com.tacz.guns.client.resource.ClientAssetsManager;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.client.tooltip.ClientAmmoBoxTooltip;
import com.tacz.guns.client.tooltip.ClientAmmoStorageTooltip;
import com.tacz.guns.client.tooltip.ClientAttachmentItemTooltip;
import com.tacz.guns.client.tooltip.ClientBlockItemTooltip;
import com.tacz.guns.client.tooltip.ClientGunTooltip;
import com.tacz.guns.compat.ar.ARCompat;
import com.tacz.guns.compat.controllable.ControllableCompat;
import com.tacz.guns.compat.playeranimator.PlayerAnimatorCompat;
import com.tacz.guns.compat.shouldersurfing.ShoulderSurfingCompat;
import com.tacz.guns.init.ModBlocks;
import com.tacz.guns.init.ModItems;
import com.tacz.guns.inventory.tooltip.AmmoBoxTooltip;
import com.tacz.guns.inventory.tooltip.AmmoStorageTooltip;
import com.tacz.guns.inventory.tooltip.AttachmentItemTooltip;
import com.tacz.guns.inventory.tooltip.BlockItemTooltip;
import com.tacz.guns.inventory.tooltip.GunTooltip;
import com.tacz.guns.item.AmmoBoxItem;
import com.tacz.guns.util.RenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

@EventBusSubscriber(bus = Bus.MOD, value = Dist.CLIENT, modid = "tacz")
public class ClientSetupEvent {
   @SubscribeEvent
   public static void onRegisterShaders(RegisterShadersEvent event) {
      ScopeLensRenderer.registerShader(event);
   }

   @SubscribeEvent
   public static void onClientSetup(RegisterKeyMappingsEvent event) {
      GunInputHandler.registerKeyMappings(event);
   }

   @SubscribeEvent
   public static void onClientSetup(RegisterClientTooltipComponentFactoriesEvent event) {
      event.register(GunTooltip.class, ClientGunTooltip::new);
      event.register(AmmoBoxTooltip.class, ClientAmmoBoxTooltip::new);
      event.register(AmmoStorageTooltip.class, ClientAmmoStorageTooltip::new);
      event.register(AttachmentItemTooltip.class, ClientAttachmentItemTooltip::new);
      event.register(BlockItemTooltip.class, ClientBlockItemTooltip::new);
   }

   @SubscribeEvent
   public static void onRegisterGuiOverlays(RegisterGuiLayersEvent event) {
      event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("tacz", "tac_gun_hud_overlay"), new GunHudOverlay());
      event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("tacz", "tac_heat_bar"), new HeatBarOverlay());
      event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("tacz", "tac_kill_amount_overlay"), new KillAmountOverlay());
      event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath("tacz", "tac_interact_key_overlay"), new InteractKeyTextOverlay());
      event.registerAbove(
         VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath("tacz", "tac_display_case_lock_hint"), new DisplayCaseLockHintOverlay()
      );
   }

   @SubscribeEvent
   public static void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(RenderHelper::initializeItemEntityStencil);
      event.enqueueWork(ThirdPersonManager::registerDefault);
      event.enqueueWork(() -> Minecraft.getInstance().getItemColors().register(AmmoBoxItem::getColor, new ItemLike[]{(ItemLike)ModItems.AMMO_BOX.get()}));
      event.enqueueWork(() -> ItemProperties.register((Item)ModItems.AMMO_BOX.get(), AmmoBoxItem.PROPERTY_NAME, AmmoBoxItem::getStatue));
      event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer((Block)ModBlocks.GUN_DISPLAY_CASE.get(), RenderType.cutout()));
      event.enqueueWork(ShoulderSurfingCompat::init);
      event.enqueueWork(ControllableCompat::init);
      event.enqueueWork(ARCompat::init);
      Minecraft minecraft = Minecraft.getInstance();
      AmmoItemRenderer.INSTANCE = new AmmoItemRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
      AttachmentItemRenderer.INSTANCE = new AttachmentItemRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
      GunSmithTableItemRenderer.INSTANCE = new GunSmithTableItemRenderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
   }

   @SubscribeEvent
   public static void onClientResourceReload(RegisterClientReloadListenersEvent event) {
      PlayerAnimatorCompat.init();
      event.registerReloadListener(
         (barrier, resourceManager, preparationProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> barrier.wait(void.class)
            .thenRunAsync(SoundPlayManager::clearSoundResourceCache, gameExecutor)
      );
      ClientAssetsManager.INSTANCE.reloadAndRegister(event::registerReloadListener);
      if (PlayerAnimatorCompat.isInstalled()) {
         PlayerAnimatorCompat.registerReloadListener(event::registerReloadListener);
      }
   }
}

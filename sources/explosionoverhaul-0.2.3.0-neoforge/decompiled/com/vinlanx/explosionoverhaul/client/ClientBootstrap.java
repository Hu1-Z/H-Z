package com.vinlanx.explosionoverhaul.client;

import com.vinlanx.explosionoverhaul.ClientSoundHandler;
import com.vinlanx.explosionoverhaul.ExplosionOverhaul;
import com.vinlanx.explosionoverhaul.ScanInfoHUD;
import com.vinlanx.explosionoverhaul.ScanKeyHandler;
import com.vinlanx.explosionoverhaul.ScanLoadInfoHUD;
import com.vinlanx.explosionoverhaul.ScanLoadPromptHUD;
import com.vinlanx.explosionoverhaul.ScanProgressHUD;
import com.vinlanx.explosionoverhaul.ScanPromptHUD;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientBootstrap {
   private ClientBootstrap() {
   }

   public static void initialize(IEventBus modEventBus, ModContainer modContainer) {
      modContainer.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, parent) -> ModConfigScreen.create(parent));
      SoundPhysicsCompatibility.init();
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::init);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::registerParticleFactories);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::registerBlockEntityRenderers);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::registerShaders);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::registerReloadListeners);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::registerGuiLayers);
      modEventBus.addListener(ExplosionOverhaul.ClientSetup::onRegisterKeyMappings);
      NeoForge.EVENT_BUS.register(ExplosionOverhaul.ClientSetup.class);
      NeoForge.EVENT_BUS.register(new ClientSoundHandler());
      NeoForge.EVENT_BUS.register(ScanProgressHUD.class);
      NeoForge.EVENT_BUS.register(ScanPromptHUD.class);
      NeoForge.EVENT_BUS.register(ScanInfoHUD.class);
      NeoForge.EVENT_BUS.register(ScanLoadPromptHUD.class);
      NeoForge.EVENT_BUS.register(ScanLoadInfoHUD.class);
      NeoForge.EVENT_BUS.register(ScanKeyHandler.class);
      NeoForge.EVENT_BUS.register(FirstTimeSetupHandler.class);
      NeoForge.EVENT_BUS.register(IntroMusicTickHandler.class);
      NeoForge.EVENT_BUS.register(ConcussionAudioEffect.class);
      NeoForge.EVENT_BUS.register(TestWatermarkOverlay.class);
   }
}

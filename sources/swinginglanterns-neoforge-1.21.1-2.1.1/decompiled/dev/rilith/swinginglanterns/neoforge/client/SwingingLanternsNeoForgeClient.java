package dev.rilith.swinginglanterns.neoforge.client;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.client.debug.LanternDebugTracker;
import dev.rilith.swinginglanterns.client.debug.LanternPerformanceTracker;
import dev.rilith.swinginglanterns.client.render.AssemblyRenderBounds;
import dev.rilith.swinginglanterns.client.render.SwingingLanternRenderer;
import dev.rilith.swinginglanterns.client.screen.LanternConfigScreen;
import dev.rilith.swinginglanterns.client.ui.core.UiPlatformHooks;
import dev.rilith.swinginglanterns.client.util.ClientLanternBlockEntityRefresher;
import dev.rilith.swinginglanterns.client.util.ClientLanternChainCache;
import dev.rilith.swinginglanterns.client.util.MovingBlockDrawRouting;
import dev.rilith.swinginglanterns.neoforge.SwingingLanternsNeoForge;
import dev.rilith.swinginglanterns.neoforge.compat.KeyBindingCompat;
import dev.rilith.swinginglanterns.registry.AddonRegistry;
import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import dev.rilith.swinginglanterns.util.LanternSuppressionAudit;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;

public final class SwingingLanternsNeoForgeClient {
   private static KeyMapping debugOverlayKey;
   private static KeyMapping performanceOverlayKey;

   private SwingingLanternsNeoForgeClient() {
   }

   public static void registerConfigScreen(ModContainer modContainer) {
      UiPlatformHooks.setModVersion(modContainer.getModInfo().getVersion().toString());
      modContainer.registerExtensionPoint(IConfigScreenFactory.class, (IConfigScreenFactory)(container, screen) -> new LanternConfigScreen(screen));
   }

   public static void registerAddonConfigScreens() {
      for (String modId : AddonRegistry.addonIds()) {
         ModList.get()
            .getModContainerById(modId)
            .ifPresent(
               container -> container.registerExtensionPoint(
                  IConfigScreenFactory.class, (IConfigScreenFactory)(owner, screen) -> LanternConfigScreen.addonSettings(screen, modId)
               )
            );
      }
   }

   public static void init(IEventBus modBus, IEventBus gameBus) {
      UiPlatformHooks.setLoaderName("neoforge");
      routeLanternsPastForgifiedRendererApi();
      askRenderersForTheirBox();
      modBus.addListener(SwingingLanternsNeoForgeClient::onRegisterRenderers);
      modBus.addListener(SwingingLanternsNeoForgeClient::onRegisterKeyMappings);
      modBus.addListener(SwingingLanternsNeoForgeClient::onRegisterGuiLayers);
      gameBus.addListener(SwingingLanternsNeoForgeClient::onClientChunkLoad);
      gameBus.addListener(SwingingLanternsNeoForgeClient::onClientTick);
      gameBus.addListener(SwingingLanternsNeoForgeClient::onClientLoggingIn);
      gameBus.addListener(SwingingLanternsNeoForgeClient::onClientLoggingOut);
      addRenderLevelStageListener(gameBus);
   }

   private static void askRenderersForTheirBox() {
      AssemblyRenderBounds.setRendererBox(
         (renderer, entity) -> renderer instanceof BlockEntityRenderer wrapped ? wrapped.getRenderBoundingBox(entity) : new AABB(entity.getBlockPos())
      );
   }

   private static void addRenderLevelStageListener(IEventBus gameBus) {
      Class<? extends RenderLevelStageEvent> eventClass = RenderLevelStageEvent.class;

      try {
         Class<?> afterLevelClass = Class.forName("net.neoforged.neoforge.client.event.RenderLevelStageEvent$AfterLevel");
         if (RenderLevelStageEvent.class.isAssignableFrom(afterLevelClass)) {
            eventClass = (Class<? extends RenderLevelStageEvent>)afterLevelClass;
         }
      } catch (ClassNotFoundException var3) {
      }

      gameBus.addListener(eventClass, SwingingLanternsNeoForgeClient::onRenderLevelStage);
   }

   private static void routeLanternsPastForgifiedRendererApi() {
      if (ModList.get().isLoaded("fabric_renderer_api_v1")) {
         MovingBlockDrawRouting.markRedrawnByRendererApi();
         SwingingLanterns.LOGGER.info("Forgified Fabric API renderer detected: lanterns from other mods are submitted as full-size models, not moving blocks");
      }
   }

   public static void onPassThroughPayload() {
      LanternPlayerCollisionControl.setClientServerSupportsPassThrough(true);
   }

   private static void onRegisterRenderers(RegisterRenderers event) {
      event.registerBlockEntityRenderer(SwingingLanternsNeoForge.lanternBlockEntityType(), NeoForgeSwingingLanternRenderer::new);
   }

   private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
      boolean enableDebugKey = SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.debugOverlayKeybindEnabled;
      if (enableDebugKey) {
         debugOverlayKey = createKeyBinding("key.swinginglanterns.debug_overlay", 298);
         event.register(debugOverlayKey);
      }

      boolean enablePerformanceKey = SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.performanceOverlayKeybindEnabled;
      if (enablePerformanceKey) {
         performanceOverlayKey = createKeyBinding("key.swinginglanterns.performance_overlay", 299);
         event.register(performanceOverlayKey);
      }
   }

   private static KeyMapping createKeyBinding(String translationKey, int keyCode) {
      return KeyBindingCompat.createMisc(translationKey, keyCode);
   }

   private static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
      event.registerAboveAll(ResourceLocation.fromNamespaceAndPath("swinginglanterns", "debug_overlay"), (context, tickCounter) -> {
         LanternDebugTracker.render(context);
         LanternPerformanceTracker.render(context);
      });
   }

   private static void onClientChunkLoad(Load event) {
      if (event.getLevel() instanceof Level world && world.isClientSide()) {
         if (event.getChunk() instanceof LevelChunk worldChunk) {
            ClientLanternBlockEntityRefresher.backfillLanternBlockEntities(worldChunk);
         }
      }
   }

   private static void onClientTick(Post event) {
      Minecraft client = Minecraft.getInstance();
      if (debugOverlayKey != null) {
         while (debugOverlayKey.consumeClick()) {
            LanternDebugTracker.toggle();
         }
      }

      if (performanceOverlayKey != null) {
         while (performanceOverlayKey.consumeClick()) {
            LanternPerformanceTracker.toggle();
         }
      }

      if (client.level == null) {
         ClientLanternChainCache.clear();
         SwingingLanternRenderer.clearClientState();
      } else {
         if (client.hasSingleplayerServer()) {
            boolean enabled = SwingingLanterns.CONFIG != null && SwingingLanterns.CONFIG.playerPassThroughLanternColliders;
            LanternPlayerCollisionControl.setClientServerSupportsPassThrough(enabled);
         }

         LanternSuppressionAudit.tick();
         ClientLanternChainCache.update(client.level);
      }
   }

   private static void onClientLoggingIn(LoggingIn event) {
      LanternSuppressionAudit.arm();
      Minecraft client = Minecraft.getInstance();
      boolean integratedServerEnabled = client.hasSingleplayerServer()
         && SwingingLanterns.CONFIG != null
         && SwingingLanterns.CONFIG.playerPassThroughLanternColliders;
      LanternPlayerCollisionControl.setClientServerSupportsPassThrough(integratedServerEnabled);
   }

   private static void onClientLoggingOut(LoggingOut event) {
      LanternPlayerCollisionControl.setClientServerSupportsPassThrough(false);
   }

   private static void onRenderLevelStage(RenderLevelStageEvent event) {
      if (shouldRenderWorldDebug(event)) {
         BufferSource consumers = Minecraft.getInstance().renderBuffers().bufferSource();
         SwingingLanternRenderer.renderWorldRaycastDebug(event.getPoseStack(), consumers);
      }
   }

   private static boolean shouldRenderWorldDebug(RenderLevelStageEvent event) {
      try {
         return event.getClass().getMethod("getStage").invoke(event) instanceof Enum<?> enumStage && "AFTER_TRANSLUCENT_BLOCKS".equals(enumStage.name());
      } catch (ReflectiveOperationException ignored) {
         return "AfterLevel".equals(event.getClass().getSimpleName());
      }
   }
}

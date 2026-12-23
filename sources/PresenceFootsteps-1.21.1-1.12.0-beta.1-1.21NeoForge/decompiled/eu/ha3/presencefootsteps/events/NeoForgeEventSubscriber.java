package eu.ha3.presencefootsteps.events;

import com.mojang.blaze3d.platform.InputConstants.Type;
import eu.ha3.presencefootsteps.PFConfig;
import eu.ha3.presencefootsteps.PresenceFootsteps;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import java.nio.file.Path;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLConstructModEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;

public final class NeoForgeEventSubscriber {
   private static final PresenceFootsteps PF = PresenceFootsteps.getInstance();

   public static void init(IEventBus modBus, Dist dist) {
      if (dist == Dist.CLIENT) {
         modBus.addListener(NeoForgeEventSubscriber::onConstruct);
         modBus.addListener(NeoForgeEventSubscriber::onRegisterClientReloadListeners);
         modBus.addListener(NeoForgeEventSubscriber::registerKeyBinding);
         NeoForge.EVENT_BUS.addListener(NeoForgeEventSubscriber::onClientTick);
      }
   }

   private static void onConstruct(FMLConstructModEvent event) {
      PresenceFootsteps.logger.info("Presence Footsteps starting");
   }

   private static void onRegisterClientReloadListeners(RegisterClientReloadListenersEvent event) {
      Path pfFolder = FMLPaths.CONFIGDIR.get().resolve("presencefootsteps");
      PF.config = new PFConfig(pfFolder.resolve("userconfig.json"), PF);
      PF.config.load();
      PF.engine = new SoundEngine(PF.config);
      event.registerReloadListener(PF.engine);
   }

   private static void registerKeyBinding(RegisterKeyMappingsEvent event) {
      PF.keyBinding = Lazy.of(() -> new KeyMapping("key.presencefootsteps.settings", Type.KEYSYM, 299, "key.categories.misc"));
      event.register((KeyMapping)PF.keyBinding.get());
   }

   private static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && !mc.player.isRemoved()) {
         PF.engine.onFrame(mc, mc.player);
      }
   }
}

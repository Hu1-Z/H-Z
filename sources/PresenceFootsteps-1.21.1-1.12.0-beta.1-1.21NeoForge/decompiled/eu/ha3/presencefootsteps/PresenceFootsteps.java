package eu.ha3.presencefootsteps;

import eu.ha3.presencefootsteps.events.NeoForgeEventSubscriber;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.util.Lazy;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("presencefootsteps")
public class PresenceFootsteps {
   public static final Logger logger = LogManager.getLogger("PFSolver");
   public static final String MOD_ID = "presencefootsteps";
   public static final Component MOD_NAME = Component.translatable("mod.presencefootsteps.name");
   private static PresenceFootsteps instance;
   public SoundEngine engine;
   public PFConfig config;
   public Lazy<KeyMapping> keyBinding = null;
   public PFDebugHud debugHud;

   public static PresenceFootsteps getInstance() {
      return instance;
   }

   public PresenceFootsteps(IEventBus modBus, Dist dist) {
      instance = this;
      NeoForgeEventSubscriber.init(modBus, dist);
      this.debugHud = new PFDebugHud(this.engine);
   }

   void onEnabledStateChange(boolean enabled) {
      this.engine.reload();
      this.showSystemToast(
         MOD_NAME,
         Component.translatable("key.presencefootsteps.toggle." + (enabled ? "enabled" : "disabled"))
            .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY)
      );
   }

   public void showSystemToast(Component title, Component body) {
      Minecraft client = Minecraft.getInstance();
      client.getToasts().addToast(SystemToast.multiline(client, SystemToastId.PACK_LOAD_FAILURE, title, body));
   }
}

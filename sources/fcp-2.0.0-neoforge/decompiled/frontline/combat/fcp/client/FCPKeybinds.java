package frontline.combat.fcp.client;

import com.mojang.blaze3d.platform.InputConstants.Type;
import frontline.combat.fcp.client.screen.FCPConfigScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

@EventBusSubscriber(modid = "fcp", value = Dist.CLIENT, bus = Bus.MOD)
public class FCPKeybinds {
   public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.fcp.open_config", KeyConflictContext.IN_GAME, Type.KEYSYM, 297, "key.categories.fcp");
   public static final KeyMapping ENGINE_TOGGLE = new KeyMapping("key.fcp.engine_toggle", KeyConflictContext.IN_GAME, Type.KEYSYM, 72, "key.categories.fcp");

   @SubscribeEvent
   public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
      event.register(OPEN_CONFIG);
      event.register(ENGINE_TOGGLE);
      NeoForge.EVENT_BUS.addListener(FCPKeybinds::onClientTick);
   }

   private static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();

      while (OPEN_CONFIG.consumeClick()) {
         if (mc.screen == null) {
            mc.setScreen(new FCPConfigScreen(null));
         }
      }
   }
}

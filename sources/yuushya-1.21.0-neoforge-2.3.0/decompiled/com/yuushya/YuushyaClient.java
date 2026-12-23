package com.yuushya;

import com.yuushya.collision.CollisionFileReader;
import com.yuushya.gui.CheckScreen;
import com.yuushya.registries.YuushyaConfig;
import com.yuushya.registries.YuushyaRegistries;
import com.yuushya.utils.CheckFileUtils;
import dev.architectury.event.CompoundEventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientGuiEvent.SetScreen;
import dev.architectury.event.events.client.ClientLifecycleEvent.ClientState;
import net.minecraft.client.gui.screens.TitleScreen;

public class YuushyaClient {
   private static boolean openOnce = true;

   public static void onInitializeClient() {
      YuushyaConfig.CLIENT_CONFIG.read();
      YuushyaRegistries.registerClient();
      ClientLifecycleEvent.CLIENT_STARTED.register((ClientState)client -> CollisionFileReader.readAllCollision());
      if (YuushyaConfig.CLIENT_CONFIG.check) {
         CheckFileUtils.loadInformation();
         ClientGuiEvent.SET_SCREEN.register((SetScreen)screen -> {
            if (openOnce && screen instanceof TitleScreen) {
               openOnce = false;
               return CompoundEventResult.interruptTrue(new CheckScreen(screen));
            } else {
               return CompoundEventResult.pass();
            }
         });
      }
   }
}

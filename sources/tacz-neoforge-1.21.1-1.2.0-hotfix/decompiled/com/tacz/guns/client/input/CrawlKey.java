package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.client.KeyConfig;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@EventBusSubscriber(Dist.CLIENT)
public class CrawlKey {
   public static final KeyMapping CRAWL_KEY = new KeyMapping(
      "key.tacz.crawl.desc", KeyConflictContext.IN_GAME, KeyModifier.NONE, Type.KEYSYM, 67, "key.category.tacz"
   );
   private static boolean controllerCrawlDown;

   public static boolean onCrawlPress() {
      return onCrawlInput(true);
   }

   public static boolean onCrawlControllerPress(boolean isPress) {
      controllerCrawlDown = isPress;
      return onCrawlInput(isPress);
   }

   public static void setControllerCrawlDown(boolean isDown) {
      controllerCrawlDown = isDown;
   }

   @SubscribeEvent
   public static void onCrawlHoldingInput(Post event) {
      if (!InputExtraCheck.isInGame()) {
         controllerCrawlDown = false;
      }

      if ((Boolean)KeyConfig.HOLD_TO_CRAWL.get()) {
         onCrawlInput(false);
      }
   }

   private static boolean onCrawlInput(boolean isPress) {
      LocalPlayer player = Minecraft.getInstance().player;
      if (!(player instanceof IClientPlayerGunOperator operator)) {
         return false;
      } else {
         boolean holdToCrawl = (Boolean)KeyConfig.HOLD_TO_CRAWL.get();
         IGun iGun = IGun.getIGunOrNull(player.getMainHandItem());
         boolean inputEnabled = InputExtraCheck.isInGame() && (Boolean)SyncConfig.ENABLE_CRAWL.get();
         boolean playerAllowed = inputEnabled && !player.isSpectator() && !player.isPassenger();
         boolean crawlAllowed = playerAllowed
            && (iGun == null ? (Boolean)SyncConfig.ENABLE_CRAWL_WITHOUT_GUN.get() : iGun.isCanCrawl(player.getMainHandItem()));
         if (!crawlAllowed) {
            if (holdToCrawl && operator.isCrawl()) {
               operator.crawl(false);
            }

            return false;
         } else {
            if (!isPress && !holdToCrawl) {
               return false;
            }

            boolean crawl = holdToCrawl ? CRAWL_KEY.isDown() || controllerCrawlDown : !operator.isCrawl();
            if (operator.isCrawl() != crawl) {
               operator.crawl(crawl);
            }

            return true;
         }
      }
   }
}

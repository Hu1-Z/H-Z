package com.yuushya;

import com.yuushya.collision.CollisionFileReader;
import com.yuushya.registries.YuushyaRegistries;
import com.yuushya.utils.AddonLoader;
import com.yuushya.utils.YuushyaLogger;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.LifecycleEvent.ServerState;
import dev.architectury.event.events.common.PlayerEvent.PlayerJoin;
import dev.architectury.platform.Platform;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;

public class Yuushya {
   public static final String MOD_ID = "yuushya";

   public static void init() {
      AddonLoader.loadResource("yuushya", Yuushya.class);
      AddonLoader.loadPackResource(Platform.getModsFolder());
      AddonLoader.getRegister();
      YuushyaRegistries.registerRegistries();
      YuushyaRegistries.registerAll();
      AddonLoader.getCollision();
      LifecycleEvent.SERVER_STARTED.register((ServerState)server -> {
         AddonLoader.getCollision();
         CollisionFileReader.readAllCollision();
      });
      PlayerEvent.PLAYER_JOIN
         .register(
            (PlayerJoin)player -> {
               MutableComponent message = Component.literal("");
               message.append(Component.translatable("declaration.title").withStyle(style -> style.withColor(ChatFormatting.GOLD).withBold(true)));
               message.append(Component.translatable("declaration.line1").withStyle(ChatFormatting.WHITE));
               message.append(
                  Component.translatable("declaration.link_text")
                     .withStyle(
                        style -> style.withColor(ChatFormatting.BLUE)
                           .withUnderlined(true)
                           .withClickEvent(new ClickEvent(Action.OPEN_URL, "https://yuushya.com/townscape"))
                     )
               );
               message.append(Component.translatable("declaration.line1_end").withStyle(ChatFormatting.WHITE));
               message.append(Component.translatable("declaration.warning").withStyle(ChatFormatting.RED));
               message.append(Component.translatable("declaration.suggestion_title").withStyle(style -> style.withColor(ChatFormatting.YELLOW).withBold(true)));
               message.append(Component.translatable("declaration.suggestion1").withStyle(ChatFormatting.GREEN));
               message.append(Component.translatable("declaration.suggestion2").withStyle(ChatFormatting.GREEN));
               message.append(Component.translatable("declaration.suggestion3").withStyle(ChatFormatting.GREEN));
               message.append(Component.translatable("declaration.thanks").withStyle(ChatFormatting.AQUA));
               player.sendSystemMessage(message);
            }
         );
      YuushyaLogger.info("Yuushya has been loaded successfully!");
   }
}

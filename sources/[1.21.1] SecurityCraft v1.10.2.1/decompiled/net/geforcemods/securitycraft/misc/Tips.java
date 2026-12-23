package net.geforcemods.securitycraft.misc;

import java.util.HashMap;
import java.util.Map;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.SecurityCraft;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.VersionChecker;
import net.neoforged.fml.VersionChecker.Status;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.common.CommonHooks;

@EventBusSubscriber(modid = "securitycraft", value = Dist.CLIENT)
public class Tips {
   public static final Map<String, String> TIPS_WITH_LINK = new HashMap<>();

   private Tips() {
   }

   @SubscribeEvent
   public static void onLoggingIn(LoggingIn event) {
      if (!(Boolean)ConfigHandler.SERVER.disableThanksMessage.get() && (Boolean)ConfigHandler.CLIENT.sayThanksMessage.get()) {
         String tipKey = getRandomTip();
         MutableComponent message = Component.literal("[")
            .append(Component.literal("SecurityCraft").withStyle(ChatFormatting.GOLD))
            .append(Component.literal("] "))
            .append(
               Utils.localize("messages.securitycraft:thanks", SecurityCraft.getVersion(), Utils.localize("messages.securitycraft:tip"), Utils.localize(tipKey))
            );
         if (TIPS_WITH_LINK.containsKey(tipKey.split("\\.")[2])) {
            message = message.append(CommonHooks.newChatWithLinks(TIPS_WITH_LINK.get(tipKey.split("\\.")[2])));
         }

         ClientHandler.getClientPlayer().sendSystemMessage(message);
      }
   }

   private static String getRandomTip() {
      String[] tips = new String[]{
         "messages.securitycraft:tip.scHelp",
         "messages.securitycraft:tip.patreon",
         "messages.securitycraft:tip.discord",
         "messages.securitycraft:tip.scserver",
         "messages.securitycraft:tip.outdated"
      };
      return tips[SecurityCraft.RANDOM.nextInt(isOutdated() ? tips.length : tips.length - 1)];
   }

   private static boolean isOutdated() {
      return VersionChecker.getResult(((ModContainer)ModList.get().getModContainerById("securitycraft").get()).getModInfo()).status() == Status.OUTDATED;
   }

   static {
      TIPS_WITH_LINK.put("patreon", "https://www.patreon.com/Geforce");
      TIPS_WITH_LINK.put("discord", "https://discord.gg/U8DvBAW");
      TIPS_WITH_LINK.put("outdated", "https://www.curseforge.com/minecraft/mc-mods/security-craft/files/all");
   }
}

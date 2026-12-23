package fi.dy.masa.malilib.util;

import fi.dy.masa.malilib.MaLiLibConfigs;
import fi.dy.masa.malilib.gui.GuiBase;
import fi.dy.masa.malilib.gui.Message;
import fi.dy.masa.malilib.gui.interfaces.IMessageConsumer;
import fi.dy.masa.malilib.interfaces.IStringConsumer;
import fi.dy.masa.malilib.render.MessageRenderer;
import fi.dy.masa.malilib.util.game.IGameHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.ApiStatus.Internal;

public class InfoUtils {
   private static final MessageRenderer IN_GAME_MESSAGES = new MessageRenderer(-1610612736, 0)
      .setBackgroundStyle(true, false)
      .setCentered(true, false)
      .setExpandUp(true);
   public static final IStringConsumer INFO_MESSAGE_CONSUMER = new InfoUtils.InfoMessageConsumer();

   public static void showGuiMessage(Message.MessageType type, String translationKey, Object... args) {
      showGuiMessage(type, 5000, translationKey, args);
   }

   public static void showGuiMessage(Message.MessageType type, int lifeTime, String translationKey, Object... args) {
      if (GuiUtils.getCurrentScreen() instanceof IMessageConsumer) {
         ((IMessageConsumer)GuiUtils.getCurrentScreen()).addMessage(type, lifeTime, translationKey, args);
      }
   }

   public static void showGuiOrActionBarMessage(Message.MessageType type, String translationKey, Object... args) {
      showGuiOrActionBarMessage(type, 5000, translationKey, args);
   }

   public static void showGuiOrActionBarMessage(Message.MessageType type, int lifeTime, String translationKey, Object... args) {
      if (GuiUtils.getCurrentScreen() instanceof IMessageConsumer) {
         ((IMessageConsumer)GuiUtils.getCurrentScreen()).addMessage(type, lifeTime, translationKey, args);
      } else {
         String msg = type.getFormatting() + StringUtils.translate(translationKey, args) + GuiBase.TXT_RST;
         printActionbarMessage(msg);
      }
   }

   public static void showGuiOrInGameMessage(Message.MessageType type, String translationKey, Object... args) {
      showGuiOrInGameMessage(type, 5000, translationKey, args);
   }

   public static void showGuiOrInGameMessage(Message.MessageType type, int lifeTime, String translationKey, Object... args) {
      if (GuiUtils.getCurrentScreen() instanceof IMessageConsumer) {
         ((IMessageConsumer)GuiUtils.getCurrentScreen()).addMessage(type, lifeTime, translationKey, args);
      } else {
         showInGameMessage(type, lifeTime, translationKey, args);
      }
   }

   public static void showGuiAndInGameMessage(Message.MessageType type, String translationKey, Object... args) {
      showGuiAndInGameMessage(type, 5000, translationKey, args);
   }

   public static void showGuiAndInGameMessage(Message.MessageType type, int lifeTime, String translationKey, Object... args) {
      showGuiMessage(type, lifeTime, translationKey, args);
      showInGameMessage(type, lifeTime, translationKey, args);
   }

   public static void printActionbarMessage(String key, Object... args) {
      sendVanillaMessage(Component.translatable(key, args));
   }

   public static void showInGameMessage(Message.MessageType type, String translationKey, Object... args) {
      showInGameMessage(type, calcMessageTimeout(), translationKey, args);
   }

   private static long calcMessageTimeout() {
      return (long)(MaLiLibConfigs.Generic.IN_GAME_MESSAGE_TIMEOUT.getFloatValue() * 1000.0F);
   }

   public static void showInGameMessage(Message.MessageType type, long lifeTime, String translationKey, Object... args) {
      IN_GAME_MESSAGES.addMessage(type, lifeTime, translationKey, args);
   }

   public static void printBooleanConfigToggleMessage(String prettyName, boolean newValue) {
      String pre = newValue ? GuiBase.TXT_GREEN : GuiBase.TXT_RED;
      String status = StringUtils.translate("malilib.message.value." + (newValue ? "on" : "off"));
      String message = StringUtils.translate("malilib.message.toggled", prettyName, pre + status + GuiBase.TXT_RST);
      printActionbarMessage(message);
   }

   @Internal
   public static void renderInGameMessages(GuiGraphics drawContext) {
      int x = GuiUtils.getScaledWindowWidth() / 2;
      int y = GuiUtils.getScaledWindowHeight() - 76;
      IN_GAME_MESSAGES.drawMessages(x, y, drawContext);
   }

   public static void sendVanillaMessage(MutableComponent message) {
      Minecraft mc = Minecraft.getInstance();
      Level world = mc.level;
      if (world != null) {
         mc.gui.setOverlayMessage(message, false);
         if (MaLiLibConfigs.Generic.ACTIONBAR_HUD_TICKS.isModified()) {
            ((IGameHud)mc.gui).malilib$setOverlayRemaining(MaLiLibConfigs.Generic.ACTIONBAR_HUD_TICKS.getIntegerValue());
         }
      }
   }

   public static class InfoMessageConsumer implements IStringConsumer {
      @Override
      public void setString(String string) {
         InfoUtils.printActionbarMessage(string);
      }
   }
}

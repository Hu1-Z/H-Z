package com.concorddeco.client;

import com.concorddeco.block.CamoNetBlock;
import com.concorddeco.init.DecoBlock;
import com.concorddeco.platform.Ids;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.gui.components.toasts.Toast.Visibility;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class ExperimentalToast implements Toast {
   private static final ResourceLocation ICON = Ids.of("concord_deco", "textures/gui/experimental.png");
   private static final long DISPLAY_MILLIS = 5000L;
   private static final int TEXT_LEFT = 30;
   private static final int TEXT_WIDTH = 124;
   private static final int TITLE_COLOUR = -11534256;
   private static final int TEXT_COLOUR = -16777216;
   private static final int DISCORD_COLOUR = -12102972;
   private static final int SLOT_DARK = -13158601;
   private static final int SLOT_LIGHT = -1;
   private static final int SLOT_FACE = -7631989;
   private static boolean heldBefore;
   private final Component title = Component.translatable("toast.concord_deco.experimental");
   private final List<FormattedCharSequence> lines;
   private final List<FormattedCharSequence> discord;
   private long shownAt = -1L;
   private boolean changed = true;

   private ExperimentalToast(Font font) {
      this.lines = font.split(Component.translatable("toast.concord_deco.experimental.camo_net"), 124);
      this.discord = font.split(Component.translatable("toast.concord_deco.experimental.discord"), 124);
   }

   public int height() {
      return Math.max(32, 20 + (this.lines.size() + this.discord.size()) * 10);
   }

   public Visibility render(GuiGraphics graphics, ToastComponent toasts, long time) {
      if (this.changed) {
         this.shownAt = time;
         this.changed = false;
      }

      this.renderBackground(graphics);
      Font font = toasts.getMinecraft().font;
      graphics.drawString(font, this.title, 30, 7, -11534256, false);

      for (int i = 0; i < this.lines.size(); i++) {
         graphics.drawString(font, this.lines.get(i), 30, 18 + i * 10, -16777216, false);
      }

      for (int i = 0; i < this.discord.size(); i++) {
         graphics.drawString(font, this.discord.get(i), 30, 18 + (this.lines.size() + i) * 10, -12102972, false);
      }

      int iconY = (this.height() - 16) / 2;
      graphics.fill(6, iconY - 2, 26, iconY + 18, -13158601);
      graphics.fill(7, iconY - 1, 26, iconY + 18, -1);
      graphics.fill(7, iconY - 1, 25, iconY + 17, -7631989);
      graphics.blit(ICON, 8, iconY, 0.0F, 0.0F, 16, 16, 16, 16);
      return time - this.shownAt < 5000.0 * toasts.getNotificationDisplayTimeMultiplier() ? Visibility.SHOW : Visibility.HIDE;
   }

   private void renderBackground(GuiGraphics graphics) {
      graphics.blitSprite(Ids.parse("toast/recipe"), 0, 0, this.width(), this.height());
   }

   private static boolean isCamoNet(ItemStack stack) {
      DecoBlock block = DecoBlock.of(stack.getItem());
      return block != null && block.get() instanceof CamoNetBlock;
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      Player player = minecraft.player;
      boolean held = player != null && (isCamoNet(player.getMainHandItem()) || isCamoNet(player.getOffhandItem()));
      if (held && !heldBefore) {
         ExperimentalToast shown = (ExperimentalToast)minecraft.getToasts().getToast(ExperimentalToast.class, NO_TOKEN);
         if (shown == null) {
            minecraft.getToasts().addToast(new ExperimentalToast(minecraft.font));
         } else {
            shown.changed = true;
         }
      }

      heldBefore = held;
   }
}

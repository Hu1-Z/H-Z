package tocraft.craftedcore.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class TimerOverlayRenderer {
   public static void register(GuiGraphics graphics, int currentCooldown, int maxCooldown, Item item) {
      Minecraft client = Minecraft.getInstance();
      if (!(client.screen instanceof ChatScreen) && currentCooldown > 0 && item != null) {
         double d = client.getWindow().getGuiScale();
         float cooldownScale = 1.0F - (float)currentCooldown / maxCooldown;
         if (client.player != null) {
            int width = Minecraft.getInstance().getWindow().getGuiScaledWidth();
            int height = Minecraft.getInstance().getWindow().getGuiScaledHeight();
            graphics.pose().pushPose();
            if (cooldownScale != 1.0F) {
               RenderSystem.enableScissor((int)(0.0 * d), (int)(0.0 * d), (int)(width * d), (int)(height * (0.02 + 0.055 * cooldownScale) * d));
            }

            ItemStack stack = new ItemStack(item);
            graphics.renderItem(stack, (int)(width * 0.95F), (int)(height * 0.92F));
            if (cooldownScale != 1.0F) {
               RenderSystem.disableScissor();
            }

            graphics.pose().popPose();
         }
      }
   }
}

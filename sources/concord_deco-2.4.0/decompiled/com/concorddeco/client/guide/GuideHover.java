package com.concorddeco.client.guide;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = "concord_deco", value = Dist.CLIENT)
public final class GuideHover {
   public static final KeyMapping KEY = new KeyMapping("key.concord_deco.guide", KeyConflictContext.GUI, Type.KEYSYM, 87, "key.categories.concord_deco");
   private static final int HOLD = 16;
   private static final int BAR = 24;
   private static final long HOVER_GRACE = 150L;
   private static ItemStack hovered = ItemStack.EMPTY;
   private static long hoveredAt;
   private static int held;
   private static int heldBefore;

   private GuideHover() {
   }

   @SubscribeEvent
   public static void onTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      Minecraft minecraft = Minecraft.getInstance();
      if (GuideLibrary.hasGuide(stack) && minecraft.screen != null && !(minecraft.screen instanceof GuideScreen)) {
         if (!ItemStack.isSameItem(stack, hovered)) {
            hovered = stack.copy();
            held = 0;
            heldBefore = 0;
         }

         hoveredAt = Util.getMillis();
         float progress = Math.min(1.0F, (heldBefore + (held - heldBefore) * minecraft.getTimer().getGameTimeDeltaPartialTick(true)) / 16.0F);
         List<Component> tooltip = event.getToolTip();
         Component key = Component.literal("[").append(KEY.getTranslatedKeyMessage()).append("]");
         if (progress <= 0.0F) {
            tooltip.add(
               Component.translatable("guide.concord_deco.tooltip.hold", new Object[]{key.copy().withStyle(ChatFormatting.GRAY)})
                  .withStyle(ChatFormatting.DARK_GRAY)
            );
         } else {
            int filled = Math.round(progress * 24.0F);
            MutableComponent bar = Component.literal("|".repeat(filled))
               .withStyle(ChatFormatting.AQUA)
               .append(Component.literal("|".repeat(24 - filled)).withStyle(ChatFormatting.DARK_GRAY));
            tooltip.add(Component.translatable("guide.concord_deco.tooltip.opening", new Object[]{key}).withStyle(ChatFormatting.GRAY));
            tooltip.add(bar);
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(Post event) {
      Minecraft minecraft = Minecraft.getInstance();
      Screen screen = minecraft.screen;
      heldBefore = held;
      boolean hovering = screen != null && !(screen instanceof GuideScreen) && !hovered.isEmpty() && Util.getMillis() - hoveredAt < 150L;
      if (hovering && isKeyDown(minecraft, screen)) {
         if (++held >= 16) {
            ItemStack stack = hovered;
            hovered = ItemStack.EMPTY;
            held = 0;
            heldBefore = 0;
            minecraft.setScreen(new GuideScreen(screen, stack));
         }
      } else {
         held = 0;
         heldBefore = 0;
         if (!hovering) {
            hovered = ItemStack.EMPTY;
         }
      }
   }

   private static boolean isKeyDown(Minecraft minecraft, Screen screen) {
      for (GuiEventListener child : screen.children()) {
         if (child instanceof EditBox box && box.isFocused() && box.isVisible()) {
            return false;
         }
      }

      Key key = KEY.getKey();
      long window = minecraft.getWindow().getWindow();
      if (key.equals(InputConstants.UNKNOWN)) {
         return false;
      } else {
         return key.getType() == Type.MOUSE ? GLFW.glfwGetMouseButton(window, key.getValue()) == 1 : InputConstants.isKeyDown(window, key.getValue());
      }
   }

   @EventBusSubscriber(modid = "concord_deco", bus = Bus.MOD, value = Dist.CLIENT)
   public static final class Keys {
      private Keys() {
      }

      @SubscribeEvent
      public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
         event.register(GuideHover.KEY);
      }
   }
}

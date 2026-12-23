package com.tacz.guns.client.input;

import com.mojang.blaze3d.platform.InputConstants.Type;
import com.tacz.guns.compat.cloth.MenuIntegration;
import com.tacz.guns.init.CompatRegistry;
import com.tacz.guns.util.InputExtraCheck;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

@OnlyIn(Dist.CLIENT)
public class ConfigKey {
   public static final KeyMapping OPEN_CONFIG_KEY = new KeyMapping(
      "key.tacz.open_config.desc", KeyConflictContext.IN_GAME, KeyModifier.ALT, Type.KEYSYM, 84, "key.category.tacz"
   );

   public static void onOpenConfig() {
      if (InputExtraCheck.isInGame()) {
         LocalPlayer player = Minecraft.getInstance().player;
         if (player == null || player.isSpectator()) {
            return;
         }

         if (!ModList.get().isLoaded("cloth_config")) {
            ClickEvent clickEvent = new ClickEvent(Action.OPEN_URL, "https://www.curseforge.com/minecraft/mc-mods/cloth-config");
            HoverEvent hoverEvent = new HoverEvent(
               net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.translatable("gui.tacz.cloth_config_warning.download")
            );
            MutableComponent component = Component.translatable("gui.tacz.cloth_config_warning.tips")
               .withStyle(
                  style -> style.applyFormat(ChatFormatting.BLUE).applyFormat(ChatFormatting.UNDERLINE).withClickEvent(clickEvent).withHoverEvent(hoverEvent)
               );
            player.sendSystemMessage(component);
         } else {
            CompatRegistry.checkModLoad("cloth_config", () -> Minecraft.getInstance().setScreen(MenuIntegration.getConfigScreen(null)));
         }
      }
   }
}

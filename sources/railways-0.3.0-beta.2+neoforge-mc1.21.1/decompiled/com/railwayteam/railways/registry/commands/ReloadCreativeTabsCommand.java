package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.mixin.AccessorCreativeModeTabs;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ReloadCreativeTabsCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)Commands.literal("reload_creative_tabs").requires(cs -> cs.hasPermission(2))).executes(ctx -> {
         AccessorCreativeModeTabs.setCACHED_PARAMETERS(null);
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Reloaded Creative Tabs"), true);
         return 1;
      });
   }
}

package com.mrh0.createaddition.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.HoverEvent.Action;
import net.minecraft.world.entity.player.Player;

public class CCApiCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispather) {
      dispather.register(
         (LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("cca_api").requires(source -> source.hasPermission(0)))
            .executes(
               context -> {
                  Player p = ((CommandSourceStack)context.getSource()).getPlayerOrException();
                  String link = "https://github.com/mrh0/createaddition/blob/main/COMPUTERCRAFT.md";
                  MutableComponent text = Component.translatable("createaddition.command.cca_api.link");
                  text.withStyle(
                     style -> style.applyFormats(new ChatFormatting[]{ChatFormatting.AQUA, ChatFormatting.UNDERLINE})
                        .withHoverEvent(new HoverEvent(Action.SHOW_TEXT, Component.literal(link)))
                        .withClickEvent(new ClickEvent(net.minecraft.network.chat.ClickEvent.Action.OPEN_URL, link))
                  );
                  p.sendSystemMessage(text);
                  return 1;
               }
            )
      );
   }
}

package com.tacz.guns.client.event;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.tacz.guns.config.common.OtherConfig;
import com.tacz.guns.event.GunPackCompatibilityWarning;
import com.tacz.guns.resource.PackConvertor;
import java.io.File;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent.System;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;

@EventBusSubscriber(Dist.CLIENT)
public class PlayerEnterWorld {
   @SubscribeEvent
   public static void registerClientCommands(RegisterClientCommandsEvent event) {
      event.getDispatcher()
         .register(
            (LiteralArgumentBuilder)Commands.literal("tacz")
               .then(
                  ((LiteralArgumentBuilder)Commands.literal("pack_compatibility")
                        .then(Commands.literal("guide").executes(PlayerEnterWorld::showConversionGuide)))
                     .then(Commands.literal("dismiss").executes(PlayerEnterWorld::dismissCompatibilityWarning))
               )
         );
   }

   private static int showConversionGuide(CommandContext<CommandSourceStack> context) {
      ((CommandSourceStack)context.getSource())
         .sendSystemMessage(
            pre(
               Component.translatable(
                  "message.tacz.pack_compatibility.help",
                  new Object[]{suggestCommand("/tacz convert universal all check"), suggestCommand("/tacz convert universal all export")}
               )
            )
         );
      return 1;
   }

   private static int dismissCompatibilityWarning(CommandContext<CommandSourceStack> context) {
      OtherConfig.HIDE_GUN_PACK_COMPATIBILITY_WARNING.set(true);
      OtherConfig.HIDE_GUN_PACK_COMPATIBILITY_WARNING.save();
      ((CommandSourceStack)context.getSource()).sendSystemMessage(pre(Component.translatable("message.tacz.pack_compatibility.dismissed")));
      return 1;
   }

   @SubscribeEvent
   public static void onSystemChatReceived(System event) {
      if ((Boolean)OtherConfig.HIDE_GUN_PACK_COMPATIBILITY_WARNING.get()
         && !event.isOverlay()
         && event.getMessage()
            .getSiblings()
            .stream()
            .anyMatch(
               part -> part.getContents() instanceof TranslatableContents contents && "message.tacz.pack_compatibility.warning".equals(contents.getKey())
            )) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onClientPlayerEnterWorld(LoggingIn event) {
      if (!event.getConnection().isMemoryConnection()) {
         GunPackCompatibilityWarning.warn(event.getPlayer());
      }
   }

   @SubscribeEvent
   public static void onPlayerEnterWorld(PlayerLoggedInEvent event) {
      File[] files = PackConvertor.FOLDER.toFile().listFiles();
      if (files != null && files.length > 0) {
         event.getEntity().sendSystemMessage(pre(Component.translatable("message.tacz.convert_from_legacy.intro")));
         event.getEntity().sendSystemMessage(pre(Component.translatable("message.tacz.convert_from_legacy.intro2")));
         Component component = Component.translatable("message.tacz.convert_from_legacy")
            .append(
               Component.translatable("message.tacz.convert_from_legacy.button")
                  .withStyle(
                     Style.EMPTY
                        .withColor(ChatFormatting.GREEN)
                        .withClickEvent(new ClickEvent(Action.RUN_COMMAND, "/tacz convert"))
                        .withHoverEvent(
                           new HoverEvent(
                              net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.translatable("message.tacz.convert_from_legacy.hover")
                           )
                        )
                  )
            );
         event.getEntity().sendSystemMessage(pre(component));
         event.getEntity().sendSystemMessage(pre(Component.translatable("message.tacz.convert_from_legacy.hint")));
         event.getEntity().sendSystemMessage(pre(Component.translatable("message.tacz.convert_from_legacy.hide")));
      }
   }

   private static Component suggestCommand(String command) {
      return Component.literal(command)
         .withStyle(
            style -> style.withColor(ChatFormatting.AQUA)
               .withUnderlined(true)
               .withClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, command))
               .withHoverEvent(
                  new HoverEvent(
                     net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.translatable("message.tacz.pack_compatibility.command.hover")
                  )
               )
         );
   }

   private static Component pre(Component component) {
      return Component.translatable("message.tacz.pre").append(component);
   }
}

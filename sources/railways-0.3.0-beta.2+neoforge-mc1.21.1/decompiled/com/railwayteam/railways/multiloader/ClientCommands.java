package com.railwayteam.railways.multiloader;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.railwayteam.railways.multiloader.neoforge.ClientCommandsImpl;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class ClientCommands {
   public static LiteralArgumentBuilder<SharedSuggestionProvider> literal(String name) {
      return LiteralArgumentBuilder.literal(name);
   }

   public static <T> RequiredArgumentBuilder<SharedSuggestionProvider, T> argument(String name, ArgumentType<T> type) {
      return RequiredArgumentBuilder.argument(name, type);
   }

   public static void sendSuccess(SharedSuggestionProvider provider, Component text) {
      ClientCommandsImpl.sendSuccess(provider, text);
   }

   public static void sendFailure(SharedSuggestionProvider provider, Component text) {
      ClientCommandsImpl.sendFailure(provider, text);
   }
}

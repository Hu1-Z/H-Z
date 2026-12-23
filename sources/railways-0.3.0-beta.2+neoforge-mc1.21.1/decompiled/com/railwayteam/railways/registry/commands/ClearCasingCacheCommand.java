package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.content.custom_tracks.casing.CasingRenderUtils;
import com.railwayteam.railways.multiloader.ClientCommands;
import com.railwayteam.railways.multiloader.Env;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class ClearCasingCacheCommand {
   public static ArgumentBuilder<SharedSuggestionProvider, ?> register() {
      return ((LiteralArgumentBuilder)ClientCommands.literal("clear_casing_cache").requires(cs -> cs.hasPermission(0))).executes(ctx -> {
         Env.CLIENT.runIfCurrent(() -> CasingRenderUtils::clearModelCache);
         ClientCommands.sendSuccess((SharedSuggestionProvider)ctx.getSource(), Component.literal("cleared casing cache"));
         return 1;
      });
   }
}

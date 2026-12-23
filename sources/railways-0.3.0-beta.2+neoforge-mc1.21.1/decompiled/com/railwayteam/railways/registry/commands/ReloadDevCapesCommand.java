package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.multiloader.ClientCommands;
import com.railwayteam.railways.multiloader.Env;
import com.railwayteam.railways.util.DevCapeUtils;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;

public class ReloadDevCapesCommand {
   public static ArgumentBuilder<SharedSuggestionProvider, ?> register() {
      return ((LiteralArgumentBuilder)ClientCommands.literal("reload_dev_capes").requires(cs -> cs.hasPermission(0))).executes(ctx -> {
         Env.CLIENT.runIfCurrent(() -> DevCapeUtils.INSTANCE::refresh);
         ClientCommands.sendSuccess((SharedSuggestionProvider)ctx.getSource(), Component.literal("Refreshed dev capes"));
         return 1;
      });
   }
}

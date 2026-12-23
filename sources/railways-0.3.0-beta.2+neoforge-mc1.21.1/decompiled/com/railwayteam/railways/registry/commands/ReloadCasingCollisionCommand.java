package com.railwayteam.railways.registry.commands;

import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.railwayteam.railways.content.custom_tracks.casing.CasingCollisionUtils;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class ReloadCasingCollisionCommand {
   public static ArgumentBuilder<CommandSourceStack, ?> register() {
      return ((LiteralArgumentBuilder)Commands.literal("reload_casing_collision").requires(cs -> cs.hasPermission(2))).executes(ctx -> {
         CasingCollisionUtils.register();
         ((CommandSourceStack)ctx.getSource()).sendSuccess(() -> Component.literal("Reloaded Casing Collisions"), true);
         return 1;
      });
   }
}

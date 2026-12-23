package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.server.level.ServerPlayer

public class CommandNodeWithPlayerArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val playerArg: ServerPlayer
      public final get() {
         return this.getArg(`$this$playerArg`, this as CommandNodeWithArg<ServerPlayer>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<ServerPlayer>): ServerPlayer {
      val var10000: ServerPlayer = EntityArgument.getPlayer(`$this$getArg`, ctx.getName())
      return var10000
   }
}

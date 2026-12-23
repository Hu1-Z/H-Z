package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.server.level.ServerPlayer

public class CommandNodeWithPlayersArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val playersArg: Collection<ServerPlayer>
      public final get() {
         return this.getArg(`$this$playersArg`, this as CommandNodeWithArg<java.util.Collection<ServerPlayer>>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Collection<ServerPlayer>>): Collection<ServerPlayer> {
      val var10000: java.util.Collection = EntityArgument.getPlayers(`$this$getArg`, ctx.getName())
      return var10000
   }
}

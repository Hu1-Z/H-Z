package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack

public class CommandNodeWithStringArg(argBuilder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(argBuilder, argName) {
   public final val stringArg: String
      public final get() {
         return this.getArg(`$this$stringArg`, this as CommandNodeWithArg<java.lang.String>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<String>): String {
      val var10000: java.lang.String = StringArgumentType.getString(`$this$getArg`, ctx.getName())
      return var10000
   }
}

package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack

public class CommandNodeWithIntArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val intArg: Int
      public final get() {
         return this.getArg(`$this$intArg`, this as CommandNodeWithArg<Integer>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Int>): Int {
      return IntegerArgumentType.getInteger(`$this$getArg`, ctx.getName())
   }
}

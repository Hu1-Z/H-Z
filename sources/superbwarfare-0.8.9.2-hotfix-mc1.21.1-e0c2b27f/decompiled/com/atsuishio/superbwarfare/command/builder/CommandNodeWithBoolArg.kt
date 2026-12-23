package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack

public class CommandNodeWithBoolArg(builder: ArgumentBuilder<CommandSourceStack, *>, argName: String) : CommandNodeWithArg(builder, argName) {
   public final val boolArg: Boolean
      public final get() {
         return this.getArg(`$this$boolArg`, this as CommandNodeWithArg<java.lang.Boolean>)
      }


   public open fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Boolean>): Boolean {
      return BoolArgumentType.getBool(`$this$getArg`, ctx.getName())
   }
}

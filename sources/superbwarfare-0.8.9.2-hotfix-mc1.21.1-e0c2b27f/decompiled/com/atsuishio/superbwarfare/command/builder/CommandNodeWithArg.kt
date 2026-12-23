package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack

public abstract class CommandNodeWithArg<T> : CommandNode {
   open fun CommandNodeWithArg(argumentBuilder: ArgumentBuilder<CommandSourceStack, *>, name: java.lang.String) {
      super(argumentBuilder, name)
   }

   public abstract fun CommandContext<CommandSourceStack>.getArg(ctx: CommandNodeWithArg<Any>): Any {
   }
}

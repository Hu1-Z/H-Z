package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

public fun buildCommand(name: String, builder: (CommandNode) -> Unit): ArgumentBuilder<CommandSourceStack, *> {
   val var10002: LiteralArgumentBuilder = Commands.literal(name)
   val var2: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, name)
   builder(var2)
   return var2.build()
}

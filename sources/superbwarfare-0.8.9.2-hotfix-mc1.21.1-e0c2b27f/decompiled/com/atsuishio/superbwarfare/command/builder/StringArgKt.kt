package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

public inline fun CommandNode.stringArg(argName: String = "${`$this$stringArg`.name}.string", builder: (CommandNodeWithStringArg) -> Unit) {
   val var4: java.util.Collection = `$this$stringArg`.cmd
   val var10002: RequiredArgumentBuilder = Commands.argument(argName, StringArgumentType.string() as ArgumentType)
   val var5: CommandNodeWithStringArg = CommandNodeWithStringArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, argName)
   builder(var5)
   var4.add(var5)
}

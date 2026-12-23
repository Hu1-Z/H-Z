package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

public inline fun CommandNode.boolArg(argName: String = "${`$this$boolArg`.name}.bool", builder: (CommandNodeWithBoolArg) -> Unit) {
   val var4: java.util.Collection = `$this$boolArg`.cmd
   val var10002: RequiredArgumentBuilder = Commands.argument(argName, BoolArgumentType.bool() as ArgumentType)
   val var5: CommandNodeWithBoolArg = CommandNodeWithBoolArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, argName)
   builder(var5)
   var4.add(var5)
}

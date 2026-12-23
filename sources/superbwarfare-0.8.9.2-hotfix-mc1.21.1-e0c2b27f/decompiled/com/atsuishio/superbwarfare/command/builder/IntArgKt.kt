package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands

public inline fun CommandNode.intArg(
   argName: String = "${`$this$intArg`.name}.int",
   min: Int = Integer.MIN_VALUE,
   max: Int = Integer.MAX_VALUE,
   builder: (CommandNodeWithIntArg) -> Unit
) {
   val var6: java.util.Collection = `$this$intArg`.cmd
   val var10002: RequiredArgumentBuilder = Commands.argument(argName, IntegerArgumentType.integer(min, max) as ArgumentType)
   val var7: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, argName)
   builder(var7)
   var6.add(var7)
}

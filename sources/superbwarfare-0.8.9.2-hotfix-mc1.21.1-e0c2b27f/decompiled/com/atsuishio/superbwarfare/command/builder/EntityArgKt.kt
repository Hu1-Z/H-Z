package com.atsuishio.superbwarfare.command.builder

import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument

public inline fun CommandNode.entityArg(argName: String = "${`$this$entityArg`.name}.entity", builder: (CommandNodeWithEntityArg) -> Unit) {
   val var4: java.util.Collection = `$this$entityArg`.cmd
   val var10002: RequiredArgumentBuilder = Commands.argument(argName, EntityArgument.entity() as ArgumentType)
   val var5: CommandNodeWithEntityArg = CommandNodeWithEntityArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, argName)
   builder(var5)
   var4.add(var5)
}

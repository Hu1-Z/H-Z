@file:SourceDebugExtension(["SMAP\nConfigCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ConfigCommand.kt\ncom/atsuishio/superbwarfare/command/ConfigCommandKt\n+ 2 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 4 BoolArg.kt\ncom/atsuishio/superbwarfare/command/builder/BoolArgKt\n*L\n1#1,146:1\n37#2:147\n37#2,2:149\n38#2:152\n37#2:153\n38#2:157\n1869#3:148\n1870#3:151\n18#4,3:154\n*S KotlinDebug\n*F\n+ 1 ConfigCommand.kt\ncom/atsuishio/superbwarfare/command/ConfigCommandKt\n*L\n65#1:147\n69#1:149,2\n65#1:152\n125#1:153\n125#1:157\n68#1:148\n68#1:151\n128#1:154,3\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithBoolArg
import com.atsuishio.superbwarfare.config.server.VehicleConfig
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import java.util.Locale
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.reflect.KProperty0
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue

public final val CONFIG_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "config",
      { $this$buildCommand: CommandNode ->
         // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
         // java.lang.IllegalStateException: Anonymous class does not have Class Kotlin metadata
         //   at org.vineflower.kotlin.KotlinWriter.writeClassDefinition(KotlinWriter.java:742)
         //   at org.vineflower.kotlin.KotlinWriter.writeClass(KotlinWriter.java:309)
         //   at org.vineflower.kotlin.expr.KNewExprent.toJava(KNewExprent.java:178)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:770)
         //   at org.jetbrains.java.decompiler.modules.decompiler.exps.FunctionExprent.wrapOperandString(FunctionExprent.java:736)
      }
   )

private fun CommandNode.buildDestroyTypesCommand() {
   val var4: java.util.Collection = `$this$buildDestroyTypesCommand`.cmd
   var var10002: LiteralArgumentBuilder = Commands.literal("collisionDestroy")
   val var5: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildDestroyTypesCommand`.name}.collisionDestroy")
   val `$this$buildDestroyTypesCommand_u24lambda_u245`: CommandNode = var5
   var5.requirePermission(2)

   for (`element$iv` in DestroyType.getEntries() as java.lang.Iterable) {
      val type: DestroyType = `element$iv` as DestroyType
      val `$this$invoke$iv`: java.lang.String = (`element$iv` as DestroyType).commandName
      val var17: java.util.Collection = `$this$buildDestroyTypesCommand_u24lambda_u245`.cmd
      var10002 = Commands.literal(`$this$invoke$iv`)
      val var18: CommandNode = CommandNode(
         var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildDestroyTypesCommand_u24lambda_u245`.name}.$`$this$invoke$iv`"
      )
      var18.execute({ $this$execute: CommandContext ->
         VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.set(`$type`.soft)
         VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.set(`$type`.normal)
         VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.set(`$type`.hard)
         VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.set(`$type`.beastly)
         saveCollisionConfigs()
         CommandNode.success$default(`$this_commandName`, `$this$execute`, 0, false, { 
            val var10000: MutableComponent = Component.translatable("commands.superbwarfare.config.collision_destroy.${`$type`.commandName}")
            var10000 as Component
         }, 3, null)
         throw KotlinNothingValueException()
      })
      var17.add(var18)
   }

   var4.add(var5)
}

private fun saveCollisionConfigs() {
   VehicleConfig.COLLISION_DESTROY_SOFT_BLOCKS.save()
   VehicleConfig.COLLISION_DESTROY_NORMAL_BLOCKS.save()
   VehicleConfig.COLLISION_DESTROY_HARD_BLOCKS.save()
   VehicleConfig.COLLISION_DESTROY_BLOCKS_BEASTLY.save()
}

private fun CommandNode.booleanConfig(prop: KProperty0<BooleanValue>, effect: (Boolean) -> Unit = { it: Boolean ->
      Unit.INSTANCE
   }) {
   val var4: StringBuilder = StringBuilder()
   val `$this$booleanConfig_u24lambda_u247`: StringBuilder = var4
   val propName: java.lang.String = prop.getName()
   var var10001: java.lang.String = java.lang.String.valueOf(propName.charAt(0))
   var10001 = var10001.toLowerCase(Locale.ROOT)
   var4.append(var10001)
   var isUpperCase: Boolean = false
   var i: Int = 1

   for (var10 in propName.length()..i) {
      val c: Char = propName.charAt(i)
      if (c == '_') {
         isUpperCase = true
      } else if (isUpperCase) {
         var10001 = java.lang.String.valueOf(c)
         var10001 = var10001.toUpperCase(Locale.ROOT)
         `$this$booleanConfig_u24lambda_u247`.append(var10001)
         isUpperCase = false
      } else {
         var10001 = java.lang.String.valueOf(c)
         var10001 = var10001.toLowerCase(Locale.ROOT)
         `$this$booleanConfig_u24lambda_u247`.append(var10001)
      }
   }

   booleanConfig(`$this$booleanConfig`, var4.toString(), prop.get() as BooleanValue, effect)
}

private fun CommandNode.booleanConfig(name: String, config: BooleanValue, effect: (Boolean) -> Unit = { it: Boolean ->
      Unit.INSTANCE
   }) {
   val var7: java.util.Collection = `$this$booleanConfig`.cmd
   val var10002: LiteralArgumentBuilder = Commands.literal(name)
   val var8: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$booleanConfig`.name}.$name")
   var8.requirePermission(2)
   val `argName$iv`: java.lang.String = "${var8.name}.bool"
   val var14: java.util.Collection = var8.cmd
   val var20: RequiredArgumentBuilder = Commands.argument(`argName$iv`, BoolArgumentType.bool() as ArgumentType)
   val var15: CommandNodeWithBoolArg = CommandNodeWithBoolArg(var20 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
   var15.execute({ $this$execute: CommandContext ->
      val value: Boolean = `$this_boolArg`.boolArg
      `$config`.set(value)
      `$config`.save()
      `$effect`(value)
      CommandNode.success$default(`$this_boolArg`, `$this$execute`, 0, false, { 
         val var3: MutableComponent = Component.translatable("commands.superbwarfare.config.${if (`$value`) "enabled" else "disabled"}", arrayOf(`$name`))
         var3 as Component
      }, 3, null)
      throw KotlinNothingValueException()
   })
   var14.add(var15)
   var7.add(var8)
}

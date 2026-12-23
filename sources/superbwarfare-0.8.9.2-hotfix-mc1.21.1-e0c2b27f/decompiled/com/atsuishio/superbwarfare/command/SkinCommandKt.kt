@file:SourceDebugExtension(["SMAP\nSkinCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SkinCommand.kt\ncom/atsuishio/superbwarfare/command/SkinCommandKt\n+ 2 EntityArg.kt\ncom/atsuishio/superbwarfare/command/builder/EntityArgKt\n+ 3 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 4 StringArg.kt\ncom/atsuishio/superbwarfare/command/builder/StringArgKt\n*L\n1#1,43:1\n20#2:44\n21#2:51\n37#3:45\n38#3:48\n37#3,2:49\n19#4,2:46\n*S KotlinDebug\n*F\n+ 1 SkinCommand.kt\ncom/atsuishio/superbwarfare/command/SkinCommandKt\n*L\n13#1:44\n13#1:51\n14#1:45\n14#1:48\n23#1:49,2\n15#1:46,2\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithEntityArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithStringArg
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity

public final val SKIN_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "skin",
      { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.requirePermission(2)
         val var4: java.util.Collection = `$this$buildCommand`.cmd
         var var10002: RequiredArgumentBuilder = Commands.argument("vehicle", EntityArgument.entity() as ArgumentType)
         val var5: CommandNodeWithEntityArg = CommandNodeWithEntityArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "vehicle")
         var `this_$iv`: CommandNode = var5
         var var11: java.util.Collection = (var5 as CommandNode).cmd
         val var33: LiteralArgumentBuilder = Commands.literal("set")
         var var12: CommandNode = CommandNode(var33 as ArgumentBuilder<CommandSourceStack, *>, "${`this_$iv`.name}.set")
         val var18: java.util.Collection = var12.cmd
         var10002 = Commands.argument("skinId", StringArgumentType.string() as ArgumentType)
         val var19: CommandNodeWithStringArg = CommandNodeWithStringArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "skinId")
         var19.execute({ $this$execute: CommandContext ->
            val var3: Pair = setSkin(`$this_entityArg`.entity, `$this_stringArg`.stringArg)
            val res: Boolean = var3.component1() as java.lang.Boolean
            val msg: Component = var3.component2() as Component
            if (res) {
               CommandNode.success$default(`$this_stringArg`, `$this$execute`, 0, false, { 
                  `$msg`
               }, 3, null)
               throw KotlinNothingValueException()
            } else {
               CommandNode.fail$default(`$this_stringArg`, `$this$execute`, 0, { 
                  `$msg`
               }, 1, null)
               throw KotlinNothingValueException()
            }
         })
         var18.add(var19)
         var11.add(var12)
         `this_$iv` = var5
         var11 = (var5 as CommandNode).cmd
         val var35: LiteralArgumentBuilder = Commands.literal("clear")
         var12 = CommandNode(var35 as ArgumentBuilder<CommandSourceStack, *>, "${`this_$iv`.name}.clear")
         var12.execute(
            { $this$execute: CommandContext ->
               val var4: Entity = `$this_entityArg`.entity
               val var10000: VehicleEntity = var4 as? VehicleEntity
               if ((var4 as? VehicleEntity) == null) {
                  CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
                     val var10000: MutableComponent = Component.translatable("commands.superbwarfare.skin.fail.vehicle")
                     var10000 as Component
                  }, 1, null)
                  throw KotlinNothingValueException()
               } else {
                  var10000.skinId = ""
                  CommandNode.success$default(
                     `$this_invoke`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.skin.success.clear", arrayOf(`$this_entityArg`.entity.getDisplayName())
                        )
                        var10000 as Component
                     },
                     3,
                     null
                  )
                  throw KotlinNothingValueException()
               }
            }
         )
         var11.add(var12)
         var4.add(var5)
         Unit.INSTANCE
      }
   )

private fun setSkin(entity: Entity, skinId: String): Pair<Boolean, Component> {
   val var10000: VehicleEntity = entity as? VehicleEntity
   if ((entity as? VehicleEntity) == null) {
      return TuplesKt.to(false, Component.translatable("commands.superbwarfare.skin.fail.vehicle"))
   } else if (StringsKt.isBlank(skinId)) {
      return TuplesKt.to(false, Component.translatable("commands.superbwarfare.skin.fail.empty"))
   } else {
      var10000.skinId = skinId
      return TuplesKt.to(true, Component.translatable("commands.superbwarfare.skin.success.set", arrayOf((entity as VehicleEntity).getDisplayName(), skinId)))
   }
}

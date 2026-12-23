@file:SourceDebugExtension(["SMAP\nAmmoCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoCommand.kt\ncom/atsuishio/superbwarfare/command/AmmoCommandKt\n+ 2 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 3 EnumArg.kt\ncom/atsuishio/superbwarfare/command/builder/EnumArgKt\n+ 4 IntArg.kt\ncom/atsuishio/superbwarfare/command/builder/IntArgKt\n+ 5 PlayerArg.kt\ncom/atsuishio/superbwarfare/command/builder/PlayerArgKt\n+ 6 PlayersArg.kt\ncom/atsuishio/superbwarfare/command/builder/PlayersArgKt\n*L\n1#1,134:1\n37#2:135\n38#2:146\n37#2:147\n38#2:158\n37#2:177\n38#2:191\n37#2:192\n38#2:206\n37#2:207\n38#2:221\n37#2:222\n37#2,2:223\n37#2,2:225\n38#2:227\n22#3,10:136\n22#3,10:148\n22#3,10:180\n22#3,10:195\n22#3,10:210\n18#4,9:159\n18#4,9:168\n18#4,9:228\n19#5,2:178\n21#5:190\n21#6,2:193\n23#6:205\n21#6,2:208\n23#6:220\n*S KotlinDebug\n*F\n+ 1 AmmoCommand.kt\ncom/atsuishio/superbwarfare/command/AmmoCommandKt\n*L\n102#1:135\n102#1:146\n115#1:147\n115#1:158\n12#1:177\n12#1:191\n37#1:192\n37#1:206\n64#1:207\n64#1:221\n91#1:222\n92#1:223,2\n95#1:225,2\n91#1:227\n103#1:136,10\n118#1:148,10\n14#1:180,10\n41#1:195,10\n68#1:210,10\n42#1:159,9\n69#1:168,9\n119#1:228,9\n13#1:178,2\n13#1:190\n40#1:193,2\n40#1:205\n67#1:208,2\n67#1:220\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithEnumArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithIntArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithPlayerArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithPlayersArg
import com.atsuishio.superbwarfare.config.server.AmmoConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.neoforged.neoforge.common.ModConfigSpec.IntValue

public final val AMMO_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "ammo",
      { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.requirePermission(0)
         var var4: java.util.Collection = `$this$buildCommand`.cmd
         var var10002: LiteralArgumentBuilder = Commands.literal("get")
         var var5: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.get")
         var `$this$invoke$iv`: java.lang.String = "${var5.name}.player"
         var var11: java.util.Collection = var5.cmd
         val var94: RequiredArgumentBuilder = Commands.argument(`$this$invoke$iv`, EntityArgument.player() as ArgumentType)
         var var12: CommandNodeWithPlayerArg = CommandNodeWithPlayerArg(var94 as ArgumentBuilder<CommandSourceStack, *>, `$this$invoke$iv`)
         var `$this$enumArg_u24default$iv`: CommandNode = var12
         var `builder$iv`: Function1 = { $this$enumArg: CommandNodeWithEnumArg ->
            `$this$enumArg`.execute(
               { $this$execute: CommandContext ->
                  if ((`$this$execute`.getSource() as CommandSourceStack).isPlayer()
                     && !(`$this$execute`.getSource() as CommandSourceStack).hasPermission(2)
                     && (`$this$execute`.getSource() as CommandSourceStack).getPlayer() != null) {
                     val var10000: ServerPlayer = (`$this$execute`.getSource() as CommandSourceStack).getPlayer()
                     if (!((if (var10000 != null) var10000.getUUID() else null) == `$this_playerArg`.playerArg.getUUID())) {
                        CommandNode.fail$default(`$this_enumArg`, `$this$execute`, 0, { 
                           val var10000: MutableComponent = Component.translatable("commands.superbwarfare.ammo.no_permission")
                           var10000 as Component
                        }, 1, null)
                        throw KotlinNothingValueException()
                     }
                  }

                  val type: Ammo = `$this_enumArg`.enumArg as Ammo
                  CommandNode.success$default(
                     `$this_enumArg`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.ammo.get", arrayOf(Component.translatable(`$type`.translationKey), `$value`)
                        )
                        var10000 as Component
                     },
                     3,
                     null
                  )
                  throw KotlinNothingValueException()
               }
            )
            Unit.INSTANCE
         }
         var `argName$ivx`: java.lang.String = "${`$this$enumArg_u24default$iv`.name}.${(Ammo::class).getSimpleName()}"
         var var19: java.util.Collection = `$this$enumArg_u24default$iv`.cmd
         val var95: RequiredArgumentBuilder = Commands.argument(`argName$ivx`, LowerCamelCaseEnumArgument.Companion.enumArgument(Ammo.class))
         var var20: CommandNodeWithEnumArg = CommandNodeWithEnumArg(var95 as ArgumentBuilder<CommandSourceStack, *>, `argName$ivx`, Ammo::class)
         `builder$iv`(var20)
         var19.add(var20)
         var11.add(var12)
         var4.add(var5)
         var4 = `$this$buildCommand`.cmd
         var10002 = Commands.literal("set")
         var5 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.set")
         var5.requirePermission(2)
         `$this$invoke$iv` = "${var5.name}.players"
         var11 = var5.cmd
         val var97: RequiredArgumentBuilder = Commands.argument(`$this$invoke$iv`, EntityArgument.players() as ArgumentType)
         val var63: CommandNodeWithPlayersArg = CommandNodeWithPlayersArg(var97 as ArgumentBuilder<CommandSourceStack, *>, `$this$invoke$iv`)
         `$this$enumArg_u24default$iv` = var63
         `builder$iv` = { $this$enumArg: CommandNodeWithEnumArg ->
            val `argName$iv`: java.lang.String = "${(`$this$enumArg` as CommandNode).name}.int"
            val var7: java.util.Collection = (`$this$enumArg` as CommandNode).cmd
            val var10002: RequiredArgumentBuilder = Commands.argument(
               `argName$iv`, IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType
            )
            val var8: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
            var8.execute(
               { $this$execute: CommandContext ->
                  val type: Ammo = `$this_enumArg`.enumArg as Ammo

                  for (player in `$this_playersArg`.playersArg) {
                     type.set(player as Entity, `$this_intArg`.intArg)
                  }

                  CommandNode.success$default(
                     `$this_intArg`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.ammo.set",
                           arrayOf(Component.translatable(`$type`.translationKey), `$this_intArg`.intArg, `$this_playersArg`.playersArg.size())
                        )
                        var10000 as Component
                     },
                     3,
                     null
                  )
                  throw KotlinNothingValueException()
               }
            )
            var7.add(var8)
            Unit.INSTANCE
         }
         `argName$ivx` = "${`$this$enumArg_u24default$iv`.name}.${(Ammo::class).getSimpleName()}"
         var19 = `$this$enumArg_u24default$iv`.cmd
         val var98: RequiredArgumentBuilder = Commands.argument(`argName$ivx`, LowerCamelCaseEnumArgument.Companion.enumArgument(Ammo.class))
         var20 = CommandNodeWithEnumArg(var98 as ArgumentBuilder<CommandSourceStack, *>, `argName$ivx`, Ammo::class)
         `builder$iv`(var20)
         var19.add(var20)
         var11.add(var63)
         var4.add(var5)
         var4 = `$this$buildCommand`.cmd
         var10002 = Commands.literal("add")
         var5 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.add")
         var5.requirePermission(2)
         `$this$invoke$iv` = "${var5.name}.players"
         var11 = var5.cmd
         val var100: RequiredArgumentBuilder = Commands.argument(`$this$invoke$iv`, EntityArgument.players() as ArgumentType)
         val var65: CommandNodeWithPlayersArg = CommandNodeWithPlayersArg(var100 as ArgumentBuilder<CommandSourceStack, *>, `$this$invoke$iv`)
         `$this$enumArg_u24default$iv` = var65
         `builder$iv` = { $this$enumArg: CommandNodeWithEnumArg ->
            val `argName$iv`: java.lang.String = "${(`$this$enumArg` as CommandNode).name}.int"
            val var7: java.util.Collection = (`$this$enumArg` as CommandNode).cmd
            val var10002: RequiredArgumentBuilder = Commands.argument(
               `argName$iv`, IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType
            )
            val var8: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
            var8.execute(
               { $this$execute: CommandContext ->
                  val type: Ammo = `$this_enumArg`.enumArg as Ammo

                  for (player in `$this_playersArg`.playersArg) {
                     type.add(player as Entity, `$this_intArg`.intArg)
                  }

                  CommandNode.success$default(
                     `$this_intArg`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.ammo.add",
                           arrayOf(Component.translatable(`$type`.translationKey), `$this_intArg`.intArg, `$this_playersArg`.playersArg.size())
                        )
                        var10000 as Component
                     },
                     3,
                     null
                  )
                  throw KotlinNothingValueException()
               }
            )
            var7.add(var8)
            Unit.INSTANCE
         }
         `argName$ivx` = "${`$this$enumArg_u24default$iv`.name}.${(Ammo::class).getSimpleName()}"
         var19 = `$this$enumArg_u24default$iv`.cmd
         val var101: RequiredArgumentBuilder = Commands.argument(`argName$ivx`, LowerCamelCaseEnumArgument.Companion.enumArgument(Ammo.class))
         var20 = CommandNodeWithEnumArg(var101 as ArgumentBuilder<CommandSourceStack, *>, `argName$ivx`, Ammo::class)
         `builder$iv`(var20)
         var19.add(var20)
         var11.add(var65)
         var4.add(var5)
         var4 = `$this$buildCommand`.cmd
         var10002 = Commands.literal("limit")
         var5 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.limit")
         var11 = var5.cmd
         var10002 = Commands.literal("ammo")
         var12 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${var5.name}.ammo")
         buildAmmoLimitCommand(var12, false)
         var11.add(var12)
         var11 = var5.cmd
         var10002 = Commands.literal("ammoBox")
         var12 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${var5.name}.ammoBox")
         buildAmmoLimitCommand(var12, true)
         var11.add(var12)
         var4.add(var5)
         Unit.INSTANCE
      }
   )

private fun CommandNode.buildAmmoLimitCommand(isAmmoBox: Boolean) {
   var var5: java.util.Collection = `$this$buildAmmoLimitCommand`.cmd
   var var10002: LiteralArgumentBuilder = Commands.literal("get")
   var var6: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildAmmoLimitCommand`.name}.get")
   var `builder$iv`: Function1 = { $this$enumArg: CommandNodeWithEnumArg ->
      `$this$enumArg`.execute(
         { $this$execute: CommandContext ->
            val type: Ammo = `$this_enumArg`.enumArg as Ammo
            CommandNode.success$default(
               `$this_enumArg`,
               `$this$execute`,
               0,
               false,
               { 
                  val var10000: MutableComponent = Component.translatable(
                     "commands.superbwarfare.ammo.limit.get", arrayOf(Component.translatable(`$type`.translationKey), `$limit`)
                  )
                  var10000 as Component
               },
               3,
               null
            )
            throw KotlinNothingValueException()
         }
      )
      Unit.INSTANCE
   }
   var `argName$iv`: java.lang.String = "${var6.name}.${(Ammo::class).getSimpleName()}"
   var var13: java.util.Collection = var6.cmd
   val var32: RequiredArgumentBuilder = Commands.argument(`argName$iv`, LowerCamelCaseEnumArgument.Companion.enumArgument(Ammo.class))
   var var14: CommandNodeWithEnumArg = CommandNodeWithEnumArg(var32 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`, Ammo::class)
   `builder$iv`(var14)
   var13.add(var14)
   var5.add(var6)
   var5 = `$this$buildAmmoLimitCommand`.cmd
   var10002 = Commands.literal("set")
   var6 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildAmmoLimitCommand`.name}.set")
   var6.requirePermission(2)
   `builder$iv` = { $this$enumArg: CommandNodeWithEnumArg ->
      val `argName$iv`: java.lang.String = "${(`$this$enumArg` as CommandNode).name}.int"
      val var7: java.util.Collection = (`$this$enumArg` as CommandNode).cmd
      val var10002: RequiredArgumentBuilder = Commands.argument(`argName$iv`, IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
      val var8: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
      var8.execute(
         { $this$execute: CommandContext ->
            val type: Ammo = `$this_enumArg`.enumArg as Ammo
            val var10000: IntValue = if (`$isAmmoBox`) AmmoConfig.INSTANCE.AMMO_BOX_LIMIT.get(type) else AmmoConfig.INSTANCE.AMMO_LIMIT.get(type)
            var10000.set(`$this_intArg`.intArg)
            var10000.save()
            CommandNode.success$default(
               `$this_intArg`,
               `$this$execute`,
               0,
               false,
               { 
                  val var10000: MutableComponent = Component.translatable(
                     "commands.superbwarfare.ammo.limit.set", arrayOf(Component.translatable(`$type`.translationKey), `$this_intArg`.intArg)
                  )
                  var10000 as Component
               },
               3,
               null
            )
            throw KotlinNothingValueException()
         }
      )
      var7.add(var8)
      Unit.INSTANCE
   }
   `argName$iv` = "${var6.name}.${(Ammo::class).getSimpleName()}"
   var13 = var6.cmd
   val var34: RequiredArgumentBuilder = Commands.argument(`argName$iv`, LowerCamelCaseEnumArgument.Companion.enumArgument(Ammo.class))
   var14 = CommandNodeWithEnumArg(var34 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`, Ammo::class)
   `builder$iv`(var14)
   var13.add(var14)
   var5.add(var6)
}

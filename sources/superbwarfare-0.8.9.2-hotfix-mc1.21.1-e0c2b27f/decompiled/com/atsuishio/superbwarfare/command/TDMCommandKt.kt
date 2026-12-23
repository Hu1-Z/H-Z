@file:SourceDebugExtension(["SMAP\nTDMCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 TDMCommand.kt\ncom/atsuishio/superbwarfare/command/TDMCommandKt\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 4 EntitiesArg.kt\ncom/atsuishio/superbwarfare/command/builder/EntitiesArgKt\n*L\n1#1,68:1\n1869#2,2:69\n1869#2,2:71\n37#3:73\n38#3:77\n37#3:78\n38#3:82\n21#4,3:74\n21#4,3:79\n*S KotlinDebug\n*F\n+ 1 TDMCommand.kt\ncom/atsuishio/superbwarfare/command/TDMCommandKt\n*L\n23#1:69,2\n51#1:71,2\n12#1:73\n12#1:77\n40#1:78\n40#1:82\n13#1:74,3\n41#1:79,3\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithEntitiesArg
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.core.HolderLookup.Provider
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.saveddata.SavedData.Factory

public final val TDM_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "tdm",
      { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.requirePermission(2)
         var var4: java.util.Collection = `$this$buildCommand`.cmd
         var var10002: LiteralArgumentBuilder = Commands.literal("add")
         var var5: CommandNode = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.add")
         var `argName$iv`: java.lang.String = "${var5.name}.entities"
         var var11: java.util.Collection = var5.cmd
         val var33: RequiredArgumentBuilder = Commands.argument(`argName$iv`, EntityArgument.entities() as ArgumentType)
         var var12: CommandNodeWithEntitiesArg = CommandNodeWithEntitiesArg(var33 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
         var12.execute(
            { $this$execute: CommandContext ->
               val tdm: TDMSavedData = (`$this$execute`.getSource() as CommandSourceStack).getLevel().getDataStorage().computeIfAbsent(Factory({ 
                  TDMSavedData()
               }, { tag: CompoundTag, var1: Provider ->
                  val var10000: TDMSavedData.Companion = TDMSavedData.Companion
                  var10000.load(tag)
               }, null), "superbwarfare_tdm") as TDMSavedData

               for (`element$iv` in `$this_entitiesArg`.entities) {
                  tdm.addEntity((`element$iv` as Entity).getStringUUID())
               }

               tdm.sync()
               CommandNode.success$default(
                  `$this_entitiesArg`,
                  `$this$execute`,
                  0,
                  false,
                  { 
                     val var10000: Component
                     if (`$this_entitiesArg`.entities.size() == 1) {
                        val var2: MutableComponent = Component.translatable(
                           "commands.superbwarfare.tdm.add.single", arrayOf(`$this_entitiesArg`.entities.iterator().next().getDisplayName())
                        )
                        var10000 = var2 as Component
                     } else {
                        val var4: MutableComponent = Component.translatable(
                           "commands.superbwarfare.tdm.add.multiple", arrayOf(`$this_entitiesArg`.entities.size())
                        )
                        var10000 = var4 as Component
                     }

                     var10000
                  },
                  3,
                  null
               )
               throw KotlinNothingValueException()
            }
         )
         var11.add(var12)
         var4.add(var5)
         var4 = `$this$buildCommand`.cmd
         var10002 = Commands.literal("remove")
         var5 = CommandNode(var10002 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.remove")
         `argName$iv` = "${var5.name}.entities"
         var11 = var5.cmd
         val var35: RequiredArgumentBuilder = Commands.argument(`argName$iv`, EntityArgument.entities() as ArgumentType)
         var12 = CommandNodeWithEntitiesArg(var35 as ArgumentBuilder<CommandSourceStack, *>, `argName$iv`)
         var12.execute(
            { $this$execute: CommandContext ->
               val tdm: TDMSavedData = (`$this$execute`.getSource() as CommandSourceStack).getLevel().getDataStorage().computeIfAbsent(Factory({ 
                  TDMSavedData()
               }, { tag: CompoundTag, var1: Provider ->
                  val var10000: TDMSavedData.Companion = TDMSavedData.Companion
                  var10000.load(tag)
               }, null), "superbwarfare_tdm") as TDMSavedData

               for (`element$iv` in `$this_entitiesArg`.entities) {
                  tdm.removeEntity((`element$iv` as Entity).getStringUUID())
               }

               tdm.sync()
               if (`$this_entitiesArg`.entities.size() == 1) {
                  CommandNode.success$default(
                     `$this_entitiesArg`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.tdm.remove.single", arrayOf(`$this_entitiesArg`.entities.iterator().next().getDisplayName())
                        )
                        var10000 as Component
                     },
                     3,
                     null
                  )
                  throw KotlinNothingValueException()
               } else {
                  CommandNode.success$default(
                     `$this_entitiesArg`,
                     `$this$execute`,
                     0,
                     false,
                     { 
                        val var10000: MutableComponent = Component.translatable(
                           "commands.superbwarfare.tdm.remove.multiple", arrayOf(`$this_entitiesArg`.entities.size())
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

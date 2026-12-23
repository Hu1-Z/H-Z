@file:SourceDebugExtension(["SMAP\nDismountCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 DismountCommand.kt\ncom/atsuishio/superbwarfare/command/DismountCommandKt\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 EntityArg.kt\ncom/atsuishio/superbwarfare/command/builder/EntityArgKt\n+ 4 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 5 IntArg.kt\ncom/atsuishio/superbwarfare/command/builder/IntArgKt\n*L\n1#1,49:1\n1869#2,2:50\n20#3:52\n21#3:64\n37#4,2:53\n18#5,9:55\n*S KotlinDebug\n*F\n+ 1 DismountCommand.kt\ncom/atsuishio/superbwarfare/command/DismountCommandKt\n*L\n39#1:50,2\n13#1:52\n13#1:64\n19#1:53,2\n26#1:55,9\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithEntityArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithIntArg
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.google.common.collect.ImmutableList
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.Entity

public final val DISMOUNT_COMMAND: ArgumentBuilder<CommandSourceStack, *> = CommandBuilderKt.buildCommand("dismount", { $this$buildCommand: CommandNode ->
   `$this$buildCommand`.requirePermission(2)
   val var4: java.util.Collection = `$this$buildCommand`.cmd
   var var10002: RequiredArgumentBuilder = Commands.argument("vehicle", EntityArgument.entity() as ArgumentType)
   val var5: CommandNodeWithEntityArg = CommandNodeWithEntityArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "vehicle")
   var5.execute({ $this$execute: CommandContext ->
      val res: Pair = dismount$default(`$this_entityArg`.entity, 0, 2, null)
      if (res.getFirst() as java.lang.Boolean) {
         CommandNode.success$default(`$this_entityArg`, `$this$execute`, 0, false, { 
            `$res`.getSecond() as Component
         }, 3, null)
         throw KotlinNothingValueException()
      } else {
         CommandNode.fail$default(`$this_entityArg`, `$this$execute`, 0, { 
            `$res`.getSecond() as Component
         }, 1, null)
         throw KotlinNothingValueException()
      }
   })
   val `$this$intArg_u24default$iv`: CommandNode = var5
   val `max$iv`: java.util.Collection = (var5 as CommandNode).cmd
   val var27: LiteralArgumentBuilder = Commands.literal("all")
   val `$i$f$intArg`: CommandNode = CommandNode(var27 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$intArg_u24default$iv`.name}.all")
   `$i$f$intArg`.execute({ $this$execute: CommandContext ->
      val res: Pair = dismount$default(`$this_entityArg`.entity, 0, 2, null)
      if (res.getFirst() as java.lang.Boolean) {
         CommandNode.success$default(`$this_invoke`, `$this$execute`, 0, false, { 
            `$res`.getSecond() as Component
         }, 3, null)
         throw KotlinNothingValueException()
      } else {
         CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
            `$res`.getSecond() as Component
         }, 1, null)
         throw KotlinNothingValueException()
      }
   })
   `max$iv`.add(`$i$f$intArg`)
   val var24: java.util.Collection = (var5 as CommandNode).cmd
   var10002 = Commands.argument("seatIndex", IntegerArgumentType.integer(1, Integer.MAX_VALUE) as ArgumentType)
   val var25: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "seatIndex")
   var25.execute({ $this$execute: CommandContext ->
      val res: Pair = dismount(`$this_entityArg`.entity, `$this_intArg`.intArg)
      if (res.getFirst() as java.lang.Boolean) {
         CommandNode.success$default(`$this_intArg`, `$this$execute`, 0, false, { 
            `$res`.getSecond() as Component
         }, 3, null)
         throw KotlinNothingValueException()
      } else {
         CommandNode.fail$default(`$this_intArg`, `$this$execute`, 0, { 
            `$res`.getSecond() as Component
         }, 1, null)
         throw KotlinNothingValueException()
      }
   })
   var24.add(var25)
   var4.add(var5)
   Unit.INSTANCE
})

private fun dismount(entity: Entity, index: Int = 0): Pair<Boolean, Component> {
   val var10000: VehicleEntity = entity as? VehicleEntity
   if ((entity as? VehicleEntity) == null) {
      return TuplesKt.to(false, Component.translatable("commands.superbwarfare.dismount.fail.vehicle"))
   } else if (index != 0) {
      if (0 > index - 1 || index - 1 >= var10000.computed().seats().size()) {
         return TuplesKt.to(false, Component.translatable("commands.superbwarfare.dismount.fail.index"))
      } else {
         val var15: Entity = CollectionsKt.getOrNull(var10000.getOrderedPassengers(), index - 1) as Entity
         if (var15 != null) {
            var15.stopRiding()
         }

         return TuplesKt.to(
            true, Component.translatable("commands.superbwarfare.dismount.success.single", arrayOf((entity as VehicleEntity).getDisplayName(), index))
         )
      }
   } else {
      val var13: ImmutableList = var10000.passengers

      for (`element$iv` in var13 as java.lang.Iterable) {
         (`element$iv` as Entity).stopRiding()
      }

      return TuplesKt.to(true, Component.translatable("commands.superbwarfare.dismount.success.all", arrayOf((entity as VehicleEntity).getDisplayName())))
   }
}

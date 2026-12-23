@file:SourceDebugExtension(["SMAP\nRideCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 RideCommand.kt\ncom/atsuishio/superbwarfare/command/RideCommandKt\n+ 2 EntityArg.kt\ncom/atsuishio/superbwarfare/command/builder/EntityArgKt\n+ 3 IntArg.kt\ncom/atsuishio/superbwarfare/command/builder/IntArgKt\n+ 4 BoolArg.kt\ncom/atsuishio/superbwarfare/command/builder/BoolArgKt\n*L\n1#1,131:1\n20#2:132\n20#2:133\n21#2:145\n21#2:146\n18#3,8:134\n26#3:144\n19#4,2:142\n*S KotlinDebug\n*F\n+ 1 RideCommand.kt\ncom/atsuishio/superbwarfare/command/RideCommandKt\n*L\n15#1:132\n16#1:133\n16#1:145\n15#1:146\n22#1:134,8\n22#1:144\n28#1:142,2\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithBoolArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithEntityArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithIntArg
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

public final val RIDE_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "ride",
      { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.requirePermission(2)
         val var4: java.util.Collection = `$this$buildCommand`.cmd
         var var10002: RequiredArgumentBuilder = Commands.argument("passenger", EntityArgument.entity() as ArgumentType)
         val var5: CommandNodeWithEntityArg = CommandNodeWithEntityArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "passenger")
         val var11: java.util.Collection = (var5 as CommandNode).cmd
         var10002 = Commands.argument("vehicle", EntityArgument.entity() as ArgumentType)
         val var12: CommandNodeWithEntityArg = CommandNodeWithEntityArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "vehicle")
         var12.execute(
            { $this$execute: CommandContext ->
               val res: RideCommandResult = ride$default(
                  `$this_vehicle`.getArg(`$this$execute`, `$this_passenger`), `$this_vehicle`.getArg(`$this$execute`, `$this_vehicle`), 0, false, 12, null
               )
               if (res.success) {
                  CommandNode.success$default(`$this_vehicle`, `$this$execute`, res.index, false, { 
                     `$res`.message
                  }, 2, null)
                  throw KotlinNothingValueException()
               } else {
                  `$this_vehicle`.fail(`$this$execute`, res.index, { 
                     `$res`.message
                  })
                  throw KotlinNothingValueException()
               }
            }
         )
         val var20: java.util.Collection = (var12 as CommandNode).cmd
         var10002 = Commands.argument("seatIndex", IntegerArgumentType.integer(1, Integer.MAX_VALUE) as ArgumentType)
         val var21: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "seatIndex")
         var21.execute(
            { $this$execute: CommandContext ->
               val res: RideCommandResult = ride$default(
                  `$this_vehicle`.getArg(`$this$execute`, `$this_passenger`),
                  `$this_vehicle`.getArg(`$this$execute`, `$this_vehicle`),
                  `$this_intArg`.intArg,
                  false,
                  8,
                  null
               )
               if (res.success) {
                  CommandNode.success$default(`$this_intArg`, `$this$execute`, res.index, false, { 
                     `$res`.message
                  }, 2, null)
                  throw KotlinNothingValueException()
               } else {
                  `$this_intArg`.fail(`$this$execute`, res.index, { 
                     `$res`.message
                  })
                  throw KotlinNothingValueException()
               }
            }
         )
         val var27: java.util.Collection = (var21 as CommandNode).cmd
         var10002 = Commands.argument("forceRide", BoolArgumentType.bool() as ArgumentType)
         val var28: CommandNodeWithBoolArg = CommandNodeWithBoolArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "forceRide")
         var28.execute(
            { $this$execute: CommandContext ->
               val res: RideCommandResult = ride(
                  `$this_vehicle`.getArg(`$this$execute`, `$this_passenger`),
                  `$this_vehicle`.getArg(`$this$execute`, `$this_vehicle`),
                  `$this_intArg`.intArg,
                  `$this_boolArg`.boolArg
               )
               if (res.success) {
                  CommandNode.success$default(`$this_boolArg`, `$this$execute`, res.index, false, { 
                     `$res`.message
                  }, 2, null)
                  throw KotlinNothingValueException()
               } else {
                  `$this_boolArg`.fail(`$this$execute`, res.index, { 
                     `$res`.message
                  })
                  throw KotlinNothingValueException()
               }
            }
         )
         var27.add(var28)
         var20.add(var21)
         var11.add(var12)
         var4.add(var5)
         Unit.INSTANCE
      }
   )

private fun ride(passenger: Entity, vehicle: Entity, seatIndex: Int = 0, forceRide: Boolean = false): RideCommandResult {
   val var10000: LivingEntity = passenger as? LivingEntity
   if ((passenger as? LivingEntity) == null) {
      val var23: MutableComponent = Component.translatable("commands.superbwarfare.ride.fail.passenger")
      return RideCommandResult(false, var23 as Component, 0)
   } else {
      val var15: VehicleEntity = vehicle as? VehicleEntity
      if ((vehicle as? VehicleEntity) == null) {
         val var22: MutableComponent = Component.translatable("commands.superbwarfare.ride.fail.vehicle")
         return RideCommandResult(false, var22 as Component, 0)
      } else {
         val seatSize: Int = var15.computed().seats().size()
         val passengerCount: Int = var15.passengers.size()
         val index: Int = seatIndex - 1
         if (seatSize <= passengerCount || seatIndex - 1 >= seatSize) {
            val var21: MutableComponent = Component.translatable("commands.superbwarfare.ride.fail.full")
            return RideCommandResult(false, var21 as Component, 0)
         } else if (seatIndex == 0) {
            val var16: RideCommandResult
            if (var10000.startRiding(var15, true)) {
               val var19: MutableComponent = Component.translatable(
                  "commands.superbwarfare.ride.success", arrayOf(var10000.getDisplayName(), var15.getDisplayName(), var15.getSeatIndex(var10000 as Entity))
               )
               var16 = RideCommandResult(true, var19 as Component, seatIndex)
            } else {
               val var20: MutableComponent = Component.translatable("commands.superbwarfare.ride.fail.exist")
               var16 = RideCommandResult(false, var20 as Component, 0)
            }

            return var16
         } else if (!forceRide) {
            if (var15.getOrderedPassengers().get(index) != null) {
               val var18: MutableComponent = Component.translatable("commands.superbwarfare.ride.fail.exist")
               return RideCommandResult(false, var18 as Component, 0)
            } else {
               var10000.startRiding(var15, true)
               var15.changeSeat(var10000 as Entity, index)
               val var17: MutableComponent = Component.translatable(
                  "commands.superbwarfare.ride.success", arrayOf(var10000.getDisplayName(), var15.getDisplayName(), seatIndex)
               )
               return RideCommandResult(true, var17 as Component, seatIndex)
            }
         } else {
            val existedPassenger: Entity = var15.getOrderedPassengers().get(index)
            if (existedPassenger != null) {
               existedPassenger.stopRiding()
            }

            var10000.startRiding(var15, true)
            var15.changeSeat(var10000 as Entity, index)
            val var10003: MutableComponent = Component.translatable(
               "commands.superbwarfare.ride.success", arrayOf(var10000.getDisplayName(), var15.getDisplayName(), seatIndex)
            )
            return RideCommandResult(true, var10003 as Component, seatIndex)
         }
      }
   }
}

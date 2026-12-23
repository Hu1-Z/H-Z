@file:SourceDebugExtension(["SMAP\nLoiterCommand.kt\nKotlin\n*S Kotlin\n*F\n+ 1 LoiterCommand.kt\ncom/atsuishio/superbwarfare/command/LoiterCommandKt\n+ 2 BoolArg.kt\ncom/atsuishio/superbwarfare/command/builder/BoolArgKt\n+ 3 CommandBuilder.kt\ncom/atsuishio/superbwarfare/command/builder/CommandNode\n+ 4 IntArg.kt\ncom/atsuishio/superbwarfare/command/builder/IntArgKt\n*L\n1#1,285:1\n19#2,2:286\n37#3:288\n37#3,2:315\n38#3:321\n37#3,2:322\n37#3:324\n37#3:325\n37#3,2:334\n38#3:337\n37#3:338\n37#3,2:347\n38#3:350\n37#3:351\n37#3,2:360\n38#3:363\n37#3:364\n38#3:368\n38#3:369\n18#4,8:289\n18#4,8:297\n18#4,8:305\n24#4,2:313\n26#4:317\n26#4:318\n26#4:319\n26#4:320\n18#4,8:326\n26#4:336\n18#4,8:339\n26#4:349\n18#4,8:352\n26#4:362\n24#4,3:365\n*S KotlinDebug\n*F\n+ 1 LoiterCommand.kt\ncom/atsuishio/superbwarfare/command/LoiterCommandKt\n*L\n19#1:286,2\n64#1:288\n99#1:315,2\n64#1:321\n132#1:322,2\n154#1:324\n156#1:325\n161#1:334,2\n156#1:337\n169#1:338\n174#1:347,2\n169#1:350\n182#1:351\n187#1:360,2\n182#1:363\n195#1:364\n195#1:368\n154#1:369\n65#1:289,8\n66#1:297,8\n67#1:305,8\n68#1:313,2\n68#1:317\n67#1:318\n66#1:319\n65#1:320\n157#1:326,8\n157#1:336\n170#1:339,8\n170#1:349\n183#1:352,8\n183#1:362\n196#1:365,3\n*E\n"])

package com.atsuishio.superbwarfare.command

import com.atsuishio.superbwarfare.command.builder.CommandBuilderKt
import com.atsuishio.superbwarfare.command.builder.CommandNode
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithBoolArg
import com.atsuishio.superbwarfare.command.builder.CommandNodeWithIntArg
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.mojang.brigadier.arguments.ArgumentType
import com.mojang.brigadier.arguments.BoolArgumentType
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.ArgumentBuilder
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.builder.RequiredArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.level.chunk.status.ChunkStatus
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.Vec3
import org.joml.Quaternionf

public final val LOITER_COMMAND: ArgumentBuilder<CommandSourceStack, *> =
   CommandBuilderKt.buildCommand(
      "loiter",
      { $this$buildCommand: CommandNode ->
         `$this$buildCommand`.requirePermission(0)
         var var4: java.util.Collection = `$this$buildCommand`.cmd
         var var10002: RequiredArgumentBuilder = Commands.argument("enabled", BoolArgumentType.bool() as ArgumentType)
         val var5: CommandNodeWithBoolArg = CommandNodeWithBoolArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "enabled")
         var5.execute(
            { $this$execute: CommandContext ->
               val var10000: ServerPlayer = (`$this$execute`.getSource() as CommandSourceStack).getPlayer()
               if (var10000 == null) {
                  CommandNode.fail$default(`$this_boolArg`, `$this$execute`, 0, { 
                     val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.player_only")
                     var10000 as Component
                  }, 1, null)
                  throw KotlinNothingValueException()
               } else {
                  val enabled: Entity = var10000.getVehicle()
                  val vehicle: VehicleEntity = enabled as? VehicleEntity
                  if ((enabled as? VehicleEntity) != null && (enabled as? VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
                     val var10: Boolean = `$this_boolArg`.boolArg
                     if (var10) {
                        val pos: Vec3 = vehicle.position()
                        val currentRadius: Double = vehicle.loiterRadius
                        vehicle.loiterParams = Quaternionf((float)pos.x, (float)pos.y, (float)pos.z, (float)(if (currentRadius > 0.0) currentRadius else 500.0))
                     }

                     vehicle.loiterActive = var10
                     CommandNode.success$default(
                        `$this_boolArg`,
                        `$this$execute`,
                        1,
                        false,
                        { 
                           val var10000: Component
                           if (`$enabled`) {
                              val var2: MutableComponent = Component.translatable(
                                 "commands.superbwarfare.loiter.enabled",
                                 arrayOf(
                                    (int)`$vehicle`.loiterCenterX,
                                    (int)`$vehicle`.loiterCenterY,
                                    (int)`$vehicle`.loiterCenterZ,
                                    (int)`$vehicle`.loiterRadius
                                 )
                              )
                              var10000 = var2 as Component
                           } else {
                              val var4: MutableComponent = Component.translatable("commands.superbwarfare.loiter.disabled")
                              var10000 = var4 as Component
                           }

                           var10000
                        },
                        2,
                        null
                     )
                     throw KotlinNothingValueException()
                  } else {
                     CommandNode.fail$default(`$this_boolArg`, `$this$execute`, 0, { 
                        val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.not_aircraft")
                        var10000 as Component
                     }, 1, null)
                     throw KotlinNothingValueException()
                  }
               }
            }
         )
         var4.add(var5)
         var4 = `$this$buildCommand`.cmd
         val var177: LiteralArgumentBuilder = Commands.literal("set")
         var var64: CommandNode = CommandNode(var177 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.set")
         val `$this$LOITER_COMMAND_u24lambda_u2457_u24lambda_u2456_u24lambda_u2455`: java.util.Collection = var64.cmd
         var10002 = Commands.argument("centerX", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         val var14: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "centerX")
         val `$this$LOITER_COMMAND_u24lambda_u2457_u24lambda_u2456_u24lambda_u2455_u24lambda_u2454`: java.util.Collection = (var14 as CommandNode).cmd
         var10002 = Commands.argument("centerY", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         val var23: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "centerY")
         val var31: java.util.Collection = (var23 as CommandNode).cmd
         var10002 = Commands.argument("centerZ", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         val var32: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "centerZ")
         val var40: java.util.Collection = (var32 as CommandNode).cmd
         var10002 = Commands.argument("radius", IntegerArgumentType.integer(200, 10000) as ArgumentType)
         val var41: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "radius")
         var41.execute(
            { $this$execute: CommandContext ->
               val var10000: ServerPlayer = (`$this$execute`.getSource() as CommandSourceStack).getPlayer()
               if (var10000 == null) {
                  CommandNode.fail$default(`$this_intArg`, `$this$execute`, 0, { 
                     val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.player_only")
                     var10000 as Component
                  }, 1, null)
                  throw KotlinNothingValueException()
               } else {
                  val x: Entity = var10000.getVehicle()
                  val vehicle: VehicleEntity = x as? VehicleEntity
                  if ((x as? VehicleEntity) != null && (x as? VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
                     val var11: Float = `$this_intArg`.getArg(`$this$execute`, `$this_centerX`).intValue()
                     val z: Float = `$this_intArg`.getArg(`$this$execute`, `$this_centerZ`).intValue()
                     val r: Float = `$this_intArg`.intArg
                     val safeY: Float = resolveSafeY(
                        vehicle, (int)var11, (int)((float)`$this_intArg`.getArg(`$this$execute`, `$this_centerY`).intValue()), (int)z
                     )
                     vehicle.loiterParams = Quaternionf(var11, safeY, z, r)
                     vehicle.loiterActive = true
                     CommandNode.success$default(
                        `$this_intArg`,
                        `$this$execute`,
                        1,
                        false,
                        { 
                           val var10000: MutableComponent = Component.translatable(
                                 "commands.superbwarfare.loiter.success", arrayOf((int)`$x`, (int)`$safeY`, (int)`$z`, (int)`$r`)
                              )
                              .append(if (`$safeY` != (float)`$this_intArg`.getArg(`$this_execute`, `$this_centerY`).intValue()) " §7(已自动抬升至地形+50)" else "")
                              var10000 as Component
                        },
                        2,
                        null
                     )
                     throw KotlinNothingValueException()
                  } else {
                     CommandNode.fail$default(`$this_intArg`, `$this$execute`, 0, { 
                        val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.not_aircraft")
                        var10000 as Component
                     }, 1, null)
                     throw KotlinNothingValueException()
                  }
               }
            }
         )
         val `this_$iv`: CommandNode = var41
         val var47: java.util.Collection = (var41 as CommandNode).cmd
         val var182: LiteralArgumentBuilder = Commands.literal("force")
         val var48: CommandNode = CommandNode(var182 as ArgumentBuilder<CommandSourceStack, *>, "${`this_$iv`.name}.force")
         var48.execute(
            { $this$execute: CommandContext ->
               val var10000: ServerPlayer = (`$this$execute`.getSource() as CommandSourceStack).getPlayer()
               if (var10000 == null) {
                  CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
                     val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.player_only")
                     var10000 as Component
                  }, 1, null)
                  throw KotlinNothingValueException()
               } else {
                  val x: Entity = var10000.getVehicle()
                  val vehicle: VehicleEntity = x as? VehicleEntity
                  if ((x as? VehicleEntity) != null && (x as? VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
                     val var12: Float = `$this_intArg`.getArg(`$this$execute`, `$this_centerX`).intValue()
                     val y: Float = `$this_intArg`.getArg(`$this$execute`, `$this_centerY`).intValue()
                     val z: Float = `$this_intArg`.getArg(`$this$execute`, `$this_centerZ`).intValue()
                     val r: Float = `$this_intArg`.intArg
                     vehicle.loiterParams = Quaternionf(var12, y, z, r)
                     vehicle.loiterActive = true
                     CommandNode.success$default(
                        `$this_invoke`,
                        `$this$execute`,
                        1,
                        false,
                        { 
                           val var10000: MutableComponent = Component.translatable(
                              "commands.superbwarfare.loiter.success", arrayOf((int)`$x`, (int)`$y`, (int)`$z`, (int)`$r`)
                           )
                           var10000 as Component
                        },
                        2,
                        null
                     )
                     throw KotlinNothingValueException()
                  } else {
                     CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
                        val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.not_aircraft")
                        var10000 as Component
                     }, 1, null)
                     throw KotlinNothingValueException()
                  }
               }
            }
         )
         var47.add(var48)
         var40.add(var41)
         var31.add(var32)
         `$this$LOITER_COMMAND_u24lambda_u2457_u24lambda_u2456_u24lambda_u2455_u24lambda_u2454`.add(var23)
         `$this$LOITER_COMMAND_u24lambda_u2457_u24lambda_u2456_u24lambda_u2455`.add(var14)
         var4.add(var64)
         var4 = `$this$buildCommand`.cmd
         val var183: LiteralArgumentBuilder = Commands.literal("get")
         var64 = CommandNode(var183 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.get")
         var64.execute(
            { $this$execute: CommandContext ->
               val var10000: ServerPlayer = (`$this$execute`.getSource() as CommandSourceStack).getPlayer()
               if (var10000 == null) {
                  CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
                     val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.player_only")
                     var10000 as Component
                  }, 1, null)
                  throw KotlinNothingValueException()
               } else {
                  val var4: Entity = var10000.getVehicle()
                  val vehicle: VehicleEntity = var4 as? VehicleEntity
                  if ((var4 as? VehicleEntity) != null && (var4 as? VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
                     CommandNode.success$default(
                        `$this_invoke`,
                        `$this$execute`,
                        1,
                        false,
                        { 
                           val var10000: MutableComponent = Component.translatable(
                              "commands.superbwarfare.loiter.get",
                              arrayOf(
                                 (int)`$vehicle`.loiterCenterX,
                                 (int)`$vehicle`.loiterCenterY,
                                 (int)`$vehicle`.loiterCenterZ,
                                 (int)`$vehicle`.loiterRadius,
                                 if (`$vehicle`.loiterActive) "§aON" else "§cOFF"
                              )
                           )
                           var10000 as Component
                        },
                        2,
                        null
                     )
                     throw KotlinNothingValueException()
                  } else {
                     CommandNode.fail$default(`$this_invoke`, `$this$execute`, 0, { 
                        val var10000: MutableComponent = Component.translatable("commands.superbwarfare.loiter.not_aircraft")
                        var10000 as Component
                     }, 1, null)
                     throw KotlinNothingValueException()
                  }
               }
            }
         )
         var4.add(var64)
         var4 = `$this$buildCommand`.cmd
         val var184: LiteralArgumentBuilder = Commands.literal("edit")
         var64 = CommandNode(var184 as ArgumentBuilder<CommandSourceStack, *>, "${`$this$buildCommand`.name}.edit")
         var var88: java.util.Collection = var64.cmd
         val var185: LiteralArgumentBuilder = Commands.literal("X")
         var var92: CommandNode = CommandNode(var185 as ArgumentBuilder<CommandSourceStack, *>, "${var64.name}.X")
         var var129: java.util.Collection = var92.cmd
         var10002 = Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         var var133: CommandNodeWithIntArg = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "value")
         var133.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_intArg`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, (float)`$this_intArg`.intArg, null, null, null, false, 120, null)
         })
         var var150: CommandNode = var133
         var var159: java.util.Collection = (var133 as CommandNode).cmd
         val var187: LiteralArgumentBuilder = Commands.literal("force")
         var var162: CommandNode = CommandNode(var187 as ArgumentBuilder<CommandSourceStack, *>, "${var150.name}.force")
         var162.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_invoke`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, (float)`$this_intArg`.intArg, null, null, null, true, 56, null)
         })
         var159.add(var162)
         var129.add(var133)
         var88.add(var92)
         var88 = var64.cmd
         val var188: LiteralArgumentBuilder = Commands.literal("Y")
         var92 = CommandNode(var188 as ArgumentBuilder<CommandSourceStack, *>, "${var64.name}.Y")
         var129 = var92.cmd
         var10002 = Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         var133 = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "value")
         var133.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_intArg`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, null, (float)`$this_intArg`.intArg, null, null, false, 116, null)
         })
         var150 = var133
         var159 = (var133 as CommandNode).cmd
         val var190: LiteralArgumentBuilder = Commands.literal("force")
         var162 = CommandNode(var190 as ArgumentBuilder<CommandSourceStack, *>, "${var150.name}.force")
         var162.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_invoke`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, null, (float)`$this_intArg`.intArg, null, null, true, 52, null)
         })
         var159.add(var162)
         var129.add(var133)
         var88.add(var92)
         var88 = var64.cmd
         val var191: LiteralArgumentBuilder = Commands.literal("Z")
         var92 = CommandNode(var191 as ArgumentBuilder<CommandSourceStack, *>, "${var64.name}.Z")
         var129 = var92.cmd
         var10002 = Commands.argument("value", IntegerArgumentType.integer(Integer.MIN_VALUE, Integer.MAX_VALUE) as ArgumentType)
         var133 = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "value")
         var133.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_intArg`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, null, null, (float)`$this_intArg`.intArg, null, false, 108, null)
         })
         var150 = var133
         var159 = (var133 as CommandNode).cmd
         val var193: LiteralArgumentBuilder = Commands.literal("force")
         var162 = CommandNode(var193 as ArgumentBuilder<CommandSourceStack, *>, "${var150.name}.force")
         var162.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_invoke`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, null, null, (float)`$this_intArg`.intArg, null, true, 44, null)
         })
         var159.add(var162)
         var129.add(var133)
         var88.add(var92)
         var88 = var64.cmd
         val var194: LiteralArgumentBuilder = Commands.literal("R")
         var92 = CommandNode(var194 as ArgumentBuilder<CommandSourceStack, *>, "${var64.name}.R")
         var129 = var92.cmd
         var10002 = Commands.argument("value", IntegerArgumentType.integer(200, 10000) as ArgumentType)
         var133 = CommandNodeWithIntArg(var10002 as ArgumentBuilder<CommandSourceStack, *>, "value")
         var133.execute({ $this$execute: CommandContext ->
            editLoiterParam$default((`$this$execute`.getSource() as CommandSourceStack).getPlayer() as Player, { it: Component ->
               CommandNode.fail$default(`$this_intArg`, `$this_execute`, 0, { 
                  `$it`
               }, 1, null)
               throw KotlinNothingValueException()
            }, null, null, null, (float)`$this_intArg`.intArg, false, 92, null)
         })
         var129.add(var133)
         var88.add(var92)
         var4.add(var64)
         Unit.INSTANCE
      }
   )

private fun editLoiterParam(
   player: Player?,
   failCb: (Component) -> Unit,
   newX: Float? = null,
   newY: Float? = null,
   newZ: Float? = null,
   newR: Float? = null,
   skipTerrain: Boolean = false
): Int {
   if (player == null) {
      val var16: MutableComponent = Component.translatable("commands.superbwarfare.loiter.player_only")
      failCb(var16)
      return 0
   } else {
      val lp: Entity = player.getVehicle()
      val vehicle: VehicleEntity = lp as? VehicleEntity
      if ((lp as? VehicleEntity) != null && (lp as? VehicleEntity).computed().engineType === EngineType.AIRCRAFT) {
         val var15: Quaternionf = vehicle.loiterParams
         val finalX: Float = newX ?: var15.x()
         val finalZ: Float = newZ ?: var15.z()
         val rawY: Float = newY ?: var15.y()
         val safeY: Float = if (skipTerrain) rawY else resolveSafeY(vehicle, (int)finalX, (int)rawY, (int)finalZ)
         vehicle.loiterParams = Quaternionf(finalX, safeY, finalZ, newR ?: var15.w())
         player.sendSystemMessage(
            Component.translatable(
                  "commands.superbwarfare.loiter.edit",
                  arrayOf((int)vehicle.loiterCenterX, (int)vehicle.loiterCenterY, (int)vehicle.loiterCenterZ, (int)vehicle.loiterRadius)
               )
               .append(if (safeY != rawY) " §7(Y已自动抬升)" else "") as Component
         )
         return 1
      } else {
         val var10001: MutableComponent = Component.translatable("commands.superbwarfare.loiter.not_aircraft")
         failCb(var10001)
         return 0
      }
   }
}

internal fun resolveSafeY(vehicle: VehicleEntity, x: Int, y: Int, z: Int): Float {
   val level: Level = vehicle.level()
   val chunkX: Int = x shr 4
   val chunkZ: Int = z shr 4
   if (!level.hasChunk(chunkX, z shr 4)) {
      if (level !is ServerLevel) {
         return y
      }

      (level as ServerLevel).getChunk(chunkX, chunkZ, ChunkStatus.FULL, true)
   }

   if (level.hasChunk(chunkX, chunkZ)) {
      val terrainY: Float = level.getHeight(Types.MOTION_BLOCKING, x, z)
      return if (y < terrainY) terrainY + 50.0F else y
   } else {
      return y
   }
}

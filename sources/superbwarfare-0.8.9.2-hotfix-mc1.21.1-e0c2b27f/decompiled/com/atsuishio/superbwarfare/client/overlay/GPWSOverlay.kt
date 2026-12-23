package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineInfo
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModSounds
import com.mojang.blaze3d.platform.GlStateManager.DestFactor
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import java.util.LinkedHashMap
import kotlin.enums.EnumEntries
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.gui.Font
import net.minecraft.client.player.LocalPlayer
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.network.chat.Component
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.levelgen.Heightmap.Types
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.ClientTickEvent.Post

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
@SourceDebugExtension(["SMAP\nGPWSOverlay.kt\nKotlin\n*S Kotlin\n*F\n+ 1 GPWSOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/GPWSOverlay\n+ 2 _Maps.kt\nkotlin/collections/MapsKt___MapsKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,466:1\n216#2,2:467\n1869#3,2:469\n*S KotlinDebug\n*F\n+ 1 GPWSOverlay.kt\ncom/atsuishio/superbwarfare/client/overlay/GPWSOverlay\n*L\n114#1:467,2\n463#1:469,2\n*E\n"])
public object GPWSOverlay : CommonOverlay("gpws") {
   private const val TAKEOFF_GRACE_TICKS: Int = 100
   private const val FORWARD_LOOK_DISTANCE: Double = 120.0
   private const val FORWARD_CRITICAL_DISTANCE: Double = 70.0
   private const val FORWARD_VERTICAL_TOLERANCE: Double = 6.0
   private final var blinkTick: Int
   private final var lastWarning: com.atsuishio.superbwarfare.client.overlay.GPWSOverlay.GPWSWarning = GPWSOverlay.GPWSWarning.NONE
   private final var takeoffGraceTicks: Int
   private final var wasOnGround: Boolean
   private final val soundCooldowns: MutableMap<com.atsuishio.superbwarfare.client.overlay.GPWSOverlay.GPWSWarning, Int> = LinkedHashMap() as java.util.Map
   private final var forwardCollisionDistance: Double = -1.0

   @SubscribeEvent
   public fun onClientTick(event: Post) {
      val player: Int = blinkTick++
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle !is VehicleEntity) {
            this.resetState()
         } else if (!this.isAircraft(vehicle as VehicleEntity)) {
            this.resetState()
         } else {
            val onGround: Boolean = (vehicle as VehicleEntity).onGround()
            if (onGround) {
               takeoffGraceTicks = 100
               forwardCollisionDistance = -1.0
            } else if (wasOnGround) {
               takeoffGraceTicks = 100
            } else if (takeoffGraceTicks > 0) {
               takeoffGraceTicks += -1
            }

            wasOnGround = onGround
            if (onGround) {
               lastWarning = GPWSOverlay.GPWSWarning.NONE
            } else {
               for (`element$iv` in soundCooldowns.entrySet()) {
                  val key: GPWSOverlay.GPWSWarning = `element$iv`.getKey() as GPWSOverlay.GPWSWarning
                  val value: Int = (`element$iv`.getValue() as java.lang.Number).intValue()
                  if (value > 0) {
                     soundCooldowns.put(key, value - 1)
                  }
               }

               forwardCollisionDistance = this.checkForwardTerrainCollision(vehicle as VehicleEntity)
               val var15: GPWSOverlay.GPWSWarning = this.evaluateWarning(vehicle as VehicleEntity, forwardCollisionDistance)
               lastWarning = var15
               if (var15 != GPWSOverlay.GPWSWarning.NONE) {
                  this.triggerWarningSound(var10000 as Player, var15)
               }
            }
         }
      }
   }

   public override fun RenderContext.render() {
      val vehicle: Entity = `$this$render`.player.getVehicle()
      if (vehicle is VehicleEntity) {
         if (this.isAircraft(vehicle as VehicleEntity)) {
            if (!(vehicle as VehicleEntity).onGround()) {
               val warning: GPWSOverlay.GPWSWarning = this.evaluateWarning(vehicle as VehicleEntity, forwardCollisionDistance)
               if (warning != GPWSOverlay.GPWSWarning.NONE) {
                  val poseStack: PoseStack = `$this$render`.guiGraphics.pose()
poseStack.pushPose()
RenderSystem.disableDepthTest()
RenderSystem.depthMask(false)
RenderSystem.enableBlend()
RenderSystem.setShader({ 
   GameRenderer.getPositionTexShader()
})
RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO)
RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F)
val centerX: Float = `$this$render`.screenWidth / 2.0F
val centerY: Float = `$this$render`.screenHeight / 2.0F
var var10000: Boolean
                  when (GPWSOverlay.WhenMappings.$EnumSwitchMapping$0[warning.ordinal()]) {
                     1 -> var10000 = blinkTick % 8 < 6
                     2 -> var10000 = blinkTick % 10 < 7
                     3 -> var10000 = blinkTick % 12 < 9
                     4 -> var10000 = blinkTick % 20 < 15
                     else -> var10000 = (boolean)1
                  }

                  if (var10000) {
                     when (GPWSOverlay.WhenMappings.$EnumSwitchMapping$0[warning.ordinal()]) {
                        1 -> var10000 = (boolean)(if (blinkTick % 8 < 4) -65536 else -5636096)
                        2 -> var10000 = (boolean)(if (blinkTick % 10 < 5) -65536 else -3407872)
                        3 -> var10000 = (boolean)(if (blinkTick % 12 < 6) -39424 else -65536)
                        else -> var10000 = (boolean)-65536
                     }

                     val textColor: Int = var10000
                     val lines: java.util.List = StringsKt.split$default(warning.text, arrayOf("\n"), false, 0, 6, null)
                     poseStack.pushPose()
                     poseStack.translate((double)centerX, (double)centerY, 0.0)
                     poseStack.scale(1.25F, 1.25F, 1.0F)
                     val var21: Font = `$this$render`.mc.font
                     val lineHeight: Int = 10
                     val startY: Float = -(lines.size() * 10) / 2.0F + 10 / 2.0F
                     val var14: java.util.Iterator = lines.iterator()
                     var var15: Int = 0

                     while (var14.hasNext()) {
                        val index: Int = var15++
                        val line: java.lang.String = var14.next() as java.lang.String
                        `$this$render`.guiGraphics
                           .drawString(
                              var21,
                              Component.literal(line) as Component,
                              (int)(-((float)var21.width(line)) / 2.0F),
                              (int)(startY + (float)(index * lineHeight)),
                              textColor,
                              false
                           )
                        }

                     poseStack.popPose()
                  }

                  poseStack.popPose()
               }
            }
         }
      }
   }

   public override fun shouldRender(): Boolean {
      if (!super.shouldRender()) {
         return false
      } else {
         val var10000: LocalPlayer = localPlayer
         label33@
         if (var10000 == null) {
            return false
         } else {
            val var3: Entity = var10000.getVehicle()
            return var3 != null && var3 is VehicleEntity && this.isAircraft(var3 as VehicleEntity)
         }
      }
   }

   private fun isAircraft(vehicle: VehicleEntity): Boolean {
      val engineType: EngineType = vehicle.computed().engineType
      return engineType === EngineType.HELICOPTER || engineType === EngineType.AIRCRAFT
   }

   private fun isFixedWingWithGear(vehicle: VehicleEntity): Boolean {
      label28@
      if (vehicle.computed().engineType != EngineType.AIRCRAFT) {
         return false
      } else {
         val var10000: EngineInfo = vehicle.engineInfo
         return var10000 != null && var10000 is EngineInfo.Aircraft && (var10000 as EngineInfo.Aircraft).hasGear
      }
   }

   public fun getHeightAboveGround(vehicle: VehicleEntity): Double {
      val level: Level = vehicle.level()
      return if (!level.hasChunk(vehicle.getBlockX() shr 4, vehicle.getBlockZ() shr 4))
         java.lang.Double.MAX_VALUE
         else
         Math.max(0.0, vehicle.getY() - (double)level.getHeight(Types.MOTION_BLOCKING, vehicle.getBlockX(), vehicle.getBlockZ()))
      }

   private fun checkForwardTerrainCollision(vehicle: VehicleEntity): Double {
      val velocity: Vec3 = vehicle.getDeltaMovement()
      if (velocity.length() < 2.0) {
         return -1.0
      } else {
         val direction: Vec3 = velocity.normalize()
         val isClimbing: Boolean = direction.y > 0.15
         val startPos: Vec3 = vehicle.position().add(0.0, (double)vehicle.getEyeHeight() * 0.5, 0.0)
         val hitResult: BlockHitResult = vehicle.level().clip(ClipContext(startPos, startPos.add(direction.scale(120.0)), Block.COLLIDER, Fluid.NONE, vehicle))
         if (hitResult.getType() === Type.BLOCK) {
            val hitPos: Vec3 = hitResult.getLocation()
            val distance: Double = startPos.distanceTo(hitPos)
            val hitRelativeY: Double = hitPos.y - vehicle.getY()
            if (hitRelativeY < -6.0) {
               return -1.0
            } else {
               return if (isClimbing && hitRelativeY < 2.0) -1.0 else distance
            }
         } else {
            return -1.0
         }
      }
   }

   public fun evaluateWarning(vehicle: VehicleEntity, forwardDist: Double = -1.0): com.atsuishio.superbwarfare.client.overlay.GPWSOverlay.GPWSWarning {
      if (vehicle.onGround()) {
         return GPWSOverlay.GPWSWarning.NONE
      } else {
         val agl: Double = this.getHeightAboveGround(vehicle)
         if (agl > 200.0) {
            return GPWSOverlay.GPWSWarning.NONE
         } else if (this.isStableLandingApproach(vehicle)) {
            return GPWSOverlay.GPWSWarning.NONE
         } else {
            val verticalSpeed: Double = vehicle.getDeltaMovement().y
            val isDescending: Boolean = verticalSpeed < -0.5
            val isClimbing: Boolean = verticalSpeed > 0.2
            val isLandingConfig: Boolean = this.isInLandingConfig(vehicle)
            val inGracePeriod: Boolean = takeoffGraceTicks > 0
            if (forwardDist > 0.0 && forwardDist < 70.0 && !isClimbing) {
               return GPWSOverlay.GPWSWarning.PULL_UP
            } else if ((!(agl < 120.0) || !(verticalSpeed < -1.0)) && (!(agl < 12.0) || !isDescending)) {
               if (verticalSpeed < -1.5) {
                  return GPWSOverlay.GPWSWarning.SINK_RATE
               } else if (forwardDist > 0.0 && forwardDist < 120.0 && !isClimbing) {
                  return GPWSOverlay.GPWSWarning.TERRAIN_AHEAD
               } else if (!inGracePeriod && agl < 16.0 && !isLandingConfig && isDescending) {
                  return GPWSOverlay.GPWSWarning.TERRAIN
               } else if (!inGracePeriod && this.isFixedWingWithGear(vehicle) && agl < 8.0 && vehicle.gearUp && !isClimbing) {
                  return GPWSOverlay.GPWSWarning.TOO_LOW_GEAR
               } else {
                  return if (!inGracePeriod && agl < 8.0 && !isClimbing && !isLandingConfig)
                     GPWSOverlay.GPWSWarning.TOO_LOW_TERRAIN
                     else
                     GPWSOverlay.GPWSWarning.NONE
                  }
            } else {
               return GPWSOverlay.GPWSWarning.PULL_UP
            }
         }
      }
   }

   public fun isInLandingConfig(vehicle: VehicleEntity): Boolean {
      var var10000: Boolean
      when (GPWSOverlay.WhenMappings.$EnumSwitchMapping$1[vehicle.computed().engineType.ordinal()]) {
         1 -> var10000 = !vehicle.gearUp
         2 -> var10000 = vehicle.hoverMode
         else -> var10000 = true
      }

      return var10000
   }

   private fun isStableLandingApproach(vehicle: VehicleEntity): Boolean {
      return this.isFixedWingWithGear(vehicle) && !vehicle.gearUp && !(Math.abs(vehicle.getXRot()) > 15.0F) && !(Math.abs(vehicle.roll) > 15.0F)
   }

   private fun triggerWarningSound(player: Player, warning: com.atsuishio.superbwarfare.client.overlay.GPWSOverlay.GPWSWarning) {
      val var10000: Int = soundCooldowns.get(warning)
      if ((var10000 ?: 0) <= 0) {
         when (GPWSOverlay.WhenMappings.$EnumSwitchMapping$0[warning.ordinal()]) {
            1 -> {
               this.playPullUpSound(player)
               soundCooldowns.put(warning, 30)
            }
            2 -> {
               this.playSinkRateSound(player)
               soundCooldowns.put(warning, 40)
            }
            3 -> {
               this.playTerrainAheadSound(player)
               soundCooldowns.put(warning, 50)
            }
            4 -> {
               this.playTerrainSound(player)
               soundCooldowns.put(warning, 60)
            }
            5 -> {
               this.playTooLowGearSound(player)
               soundCooldowns.put(warning, 60)
            }
            6 -> {
               this.playTooLowTerrainSound(player)
               soundCooldowns.put(warning, 60)
            }
            else -> {}
         }
      }
   }

   private fun playPullUpSound(player: Player) {
      player.playSound(ModSounds.GPWS_PULL_UP.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun playSinkRateSound(player: Player) {
      player.playSound(ModSounds.GPWS_SINK_RATE.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun playTerrainAheadSound(player: Player) {
      player.playSound(ModSounds.GPWS_TERRAIN_AHEAD.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun playTerrainSound(player: Player) {
      player.playSound(ModSounds.GPWS_TERRAIN.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun playTooLowGearSound(player: Player) {
      player.playSound(ModSounds.GPWS_TOO_LOW_GEAR.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun playTooLowTerrainSound(player: Player) {
      player.playSound(ModSounds.GPWS_TOO_LOW_TERRAIN.get() as SoundEvent, 2.0F, 1.0F)
   }

   private fun resetState() {
      lastWarning = GPWSOverlay.GPWSWarning.NONE
      takeoffGraceTicks = 0
      wasOnGround = false
      forwardCollisionDistance = -1.0
      soundCooldowns.clear()
   }

   @JvmStatic
   fun {
      for (`element$iv` in GPWSOverlay.GPWSWarning.getEntries() as java.lang.Iterable) {
         soundCooldowns.put(`element$iv` as GPWSOverlay.GPWSWarning, 0)
      }
   }

   public enum class GPWSWarning(priority: Int, text: String) {
      NONE(0, ""),
      TOO_LOW_TERRAIN(1, "TOO LOW\nTERRAIN"),
      TOO_LOW_GEAR(2, "TOO LOW\nGEAR"),
      TERRAIN(3, "TERRAIN"),
      TERRAIN_AHEAD(4, "TERRAIN\nAHEAD"),
      SINK_RATE(5, "SINK RATE"),
      PULL_UP(6, "PULL UP");

      public final val priority: Int
      public final val text: String

      init {
         this.priority = priority
         this.text = text
      }

      @JvmStatic
      fun getEntries(): EnumEntries<GPWSOverlay.GPWSWarning> {
         $ENTRIES
      }
   }
}

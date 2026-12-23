package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.event.ClientVehicleFireEvent
import com.atsuishio.superbwarfare.client.ClientSyncedEntityHandler
import com.atsuishio.superbwarfare.client.animation.AnimationCurves
import com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationInstance
import com.atsuishio.superbwarfare.client.lighting.LightPositionRegistry
import com.atsuishio.superbwarfare.client.lighting.MuzzleFlashHelper
import com.atsuishio.superbwarfare.client.lighting.VehicleLightingHandler
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay
import com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay
import com.atsuishio.superbwarfare.client.shader.ThermalShaderHandler
import com.atsuishio.superbwarfare.config.client.DisplayConfig
import com.atsuishio.superbwarfare.config.server.MiscConfig
import com.atsuishio.superbwarfare.data.gun.Ammo
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.FireMode
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.SeekType
import com.atsuishio.superbwarfare.data.gun.SeekWeaponInfo
import com.atsuishio.superbwarfare.data.gun.SoundInfo
import com.atsuishio.superbwarfare.data.gun.subdata.Perks
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType
import com.atsuishio.superbwarfare.data.vehicle.subdata.EngineType
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo
import com.atsuishio.superbwarfare.entity.vehicle.DroneEntity
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModItems
import com.atsuishio.superbwarfare.init.ModKeyMappings
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.init.ModPerks
import com.atsuishio.superbwarfare.init.ModSounds
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.item.gun.GunItem
import com.atsuishio.superbwarfare.item.gun.launcher.SuperStarShooterItem
import com.atsuishio.superbwarfare.item.material.VehicleResetKitItem
import com.atsuishio.superbwarfare.network.message.send.AimVillagerMessage
import com.atsuishio.superbwarfare.network.message.send.ArtilleryIndicatorFireMessage
import com.atsuishio.superbwarfare.network.message.send.LoiterOverrideMessage
import com.atsuishio.superbwarfare.network.message.send.LungeMineAttackMessage
import com.atsuishio.superbwarfare.network.message.send.MeleeAttackMessage
import com.atsuishio.superbwarfare.network.message.send.PlayerStopRidingMessage
import com.atsuishio.superbwarfare.network.message.send.SeekingWeaponWarningMessage
import com.atsuishio.superbwarfare.network.message.send.ShootMessage
import com.atsuishio.superbwarfare.network.message.send.VehicleDisconnectTowingMessage
import com.atsuishio.superbwarfare.network.message.send.VehicleFireMessage
import com.atsuishio.superbwarfare.network.message.send.VehicleMovementMessage
import com.atsuishio.superbwarfare.network.message.send.VehicleUnloadPassengersMessage
import com.atsuishio.superbwarfare.network.message.send.WeaponZoomingMessage
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.resource.gun.DefaultGunResource
import com.atsuishio.superbwarfare.resource.gun.GunResource
import com.atsuishio.superbwarfare.tools.EntityFindUtil
import com.atsuishio.superbwarfare.tools.FormatToolKt
import com.atsuishio.superbwarfare.tools.MathTool
import com.atsuishio.superbwarfare.tools.MillisTimer
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import com.atsuishio.superbwarfare.tools.NBTTool
import com.atsuishio.superbwarfare.tools.RangeTool
import com.atsuishio.superbwarfare.tools.SeekTool
import com.atsuishio.superbwarfare.tools.TraceTool
import com.atsuishio.superbwarfare.tools.VectorTool
import com.atsuishio.superbwarfare.tools.VectorToolKt
import com.atsuishio.superbwarfare.world.saveddata.TDMSavedData
import com.mojang.blaze3d.vertex.PoseStack
import java.util.ArrayList
import java.util.UUID
import kotlin.jvm.internal.SourceDebugExtension
import kotlin.math.MathKt
import net.minecraft.ChatFormatting
import net.minecraft.client.CameraType
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.core.Vec3i
import net.minecraft.core.particles.ParticleOptions
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.util.Mth
import net.minecraft.util.RandomSource
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.HumanoidArm
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Pose
import net.minecraft.world.entity.npc.AbstractVillager
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ClipContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.ClipContext.Block
import net.minecraft.world.level.ClipContext.Fluid
import net.minecraft.world.level.block.BellBlock
import net.minecraft.world.level.block.CrossCollisionBlock
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.HitResult.Type
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.EventPriority
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage
import net.neoforged.neoforge.client.event.RenderHandEvent
import net.neoforged.neoforge.client.event.RenderNameTagEvent
import net.neoforged.neoforge.client.event.ClientTickEvent.Post
import net.neoforged.neoforge.client.event.RenderFrameEvent.Pre
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov
import net.neoforged.neoforge.client.gui.VanillaGuiLayers
import net.neoforged.neoforge.common.util.TriState
import net.neoforged.neoforge.energy.IEnergyStorage
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent
import org.jetbrains.annotations.NotNull
import org.jetbrains.annotations.Nullable
import org.joml.Matrix4f
import org.joml.Vector3f
import org.lwjgl.glfw.GLFW
import software.bernie.geckolib.animation.AnimationProcessor
import software.bernie.geckolib.cache.object.GeoBone
import top.theillusivec4.curios.api.CuriosApi

@EventBusSubscriber([Dist.CLIENT])
@SourceDebugExtension(["SMAP\nClientEventHandler.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ClientEventHandler.kt\ncom/atsuishio/superbwarfare/event/ClientEventHandler\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n+ 3 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 4 MinecraftUtil.kt\ncom/atsuishio/superbwarfare/tools/MinecraftUtil\n*L\n1#1,3160:1\n774#2:3161\n865#2,2:3162\n1056#2:3164\n1563#2:3165\n1634#2,3:3166\n1#3:3169\n136#4,6:3170\n*S KotlinDebug\n*F\n+ 1 ClientEventHandler.kt\ncom/atsuishio/superbwarfare/event/ClientEventHandler\n*L\n1439#1:3161\n1439#1:3162,2\n1440#1:3164\n1447#1:3165\n1447#1:3166,3\n1829#1:3170,6\n*E\n"])
public object ClientEventHandler {
   @JvmField
   public final var zoomTime: Double
      private set

   @JvmField
   public final var zoomPos: Double
      private set

   @JvmField
   public final var zoomPosZ: Double
      private set

   @JvmField
   public final var swayTime: Double
      private set

   @JvmField
   public final var swayX: Double
      private set

   @JvmField
   public final var swayY: Double
      private set

   @JvmField
   public final var moveTime: Double
      private set

   @JvmField
   public final var sprintTime: Double
      private set

   @JvmField
   public final var movePosX: Double
      private set

   @JvmField
   public final var movePosY: Double
      private set

   @JvmField
   public final var moveRotZ: Double
      private set

   @JvmField
   public final var sprintBasicRotX: Double
      private set

   @JvmField
   public final var sprintBasicRotY: Double
      private set

   @JvmField
   public final var sprintBasicRotZ: Double
      private set

   @JvmField
   public final var sprintPosX: Double
      private set

   @JvmField
   public final var sprintPosY: Double
      private set

   @JvmField
   public final var sprintBasicPosX: Double
      private set

   @JvmField
   public final var sprintBasicPosY: Double
      private set

   @JvmField
   public final var sprintBasicPosZ: Double
      private set

   @JvmField
   public final var movePosHorizon: Double
      private set

   @JvmField
   public final var velocityY: Double
      private set

   @JvmField
   @NotNull
   public final var turnRot: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0)
      private set

   @JvmField
   @NotNull
   public final var cameraRot: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0)
      private set

   @JvmField
   public final var fireRecoilTime: Double
      private set

   @JvmField
   public final var firePosTimer: Double
      private set

   @JvmField
   public final var fireRotTimer: Double
      private set

   @JvmField
   public final var boltMove: Double
      private set

   @JvmField
   public final var firePosZ: Double
      private set

   @JvmField
   public final var customAnimSpeed: Double = 1.0
      private set

   @JvmField
   public final var recoilHorizon: Double
      private set

   @JvmField
   public final var recoilY: Double
      private set

   @JvmField
   public final var recoilForce: Double
      private set

   @JvmField
   public final var droneFov: Double = 1.0
      private set

   @JvmField
   public final var droneFovLerp: Double = 1.0
      private set

   @JvmField
   public final var currentFov: Double
      private set

   @JvmField
   public final var bowPullTimer: Double
      private set

   @JvmField
   public final var bowPower: Double
      private set

   @JvmField
   public final var bowPullPos: Double
      private set

   @JvmField
   public final var gunSpread: Double
      private set

   @JvmField
   public final var fireSpread: Double
      private set

   @JvmField
   public final var fireCooldown: Double
      private set

   @JvmField
   public final var lookDistance: Double
      private set

   @JvmField
   public final var cameraLocation: Double = 0.6
      private set

   @JvmField
   public final var switchVehicleWeaponCooldown: Int
      private set

   @JvmField
   public final var drawTime: Double = 1.0
      private set

   @JvmField
   public final var shellIndex: Int
      private set

   @JvmField
   @NotNull
   public final var shellIndexTime: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
      private set

   @JvmField
   @NotNull
   public final var randomShell: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0)
      private set

   @JvmField
   public final var customZoom: Double
      private set

   @JvmField
   public final var artilleryIndicatorZoom: Double = 1.0
      private set

   @JvmField
   public final var artilleryIndicatorCustomZoom: Double
      private set

   @JvmField
   @NotNull
   public final var clientTimer: MillisTimer = MillisTimer()
      private set

   @JvmField
   @NotNull
   public final var clientTimerVehicle: MillisTimer = MillisTimer()
      private set

   @JvmField
   public final var holdingFireKey: Boolean
      private set

   @JvmField
   public final var bowPull: Boolean
      private set

   @JvmField
   public final var zoom: Boolean
      private set

   @JvmField
   public final var breath: Boolean
      private set

   @JvmField
   public final var stamina: Float
      private set

   @JvmField
   public final var switchTime: Double
      private set

   @JvmField
   public final var moveFadeTime: Double
      private set

   @JvmField
   public final var sprintFadeTime: Double
      private set

   @JvmField
   public final var exhaustion: Boolean
      private set

   @JvmField
   public final var holdFireVehicle: Boolean
      private set

   @JvmField
   public final var zoomVehicle: Boolean
      private set

   @JvmField
   public final var burstFireAmount: Int
      private set

   @JvmField
   public final var customRpm: Int
      private set

   @JvmField
   public final var gunMelee: Int
      private set

   @JvmField
   public final var holdingFireKeyTicks: Int
      private set

   @JvmField
   public final var holdingFireKeyTicks0: Float
      private set

   @JvmField
   public final var shouldPlayDischargeSound: Boolean = true
      private set

   @JvmField
   public final var revolverPreTime: Double
      private set

   @JvmField
   public final var revolverWheelPreTime: Double
      private set

   @JvmField
   public final var shakeTime: Double
      private set

   @JvmField
   public final var shakeRadius: Double
      private set

   @JvmField
   public final var shakeAmplitude: Double
      private set

   @JvmField
   @NotNull
   public final var shakePos: DoubleArray = doubleArrayOf(0.0, 0.0, 0.0)
      private set

   @JvmField
   public final var shakeType: Double
      private set

   @JvmField
   public final var lerpShake: Double
      private set

   @JvmField
   public final var usingLunge: Boolean
      private set

   @JvmField
   public final var lungeAttack: Int
      private set

   @JvmField
   public final var lungeDraw: Int
      private set

   @JvmField
   public final var lungeSprint: Int
      private set

   @JvmField
   @Nullable
   public final var lockedEntity: Entity?
      private set

   @JvmField
   public final var dismountCountdown: Int
      private set

   @JvmField
   public final var aimVillagerCountdown: Int
      private set

   @JvmField
   @Nullable
   public final var lastCameraType: CameraType?
      private set

   @JvmField
   public final var cameraPitch: Float
      private set

   @JvmField
   public final var cameraYaw: Float
      private set

   @JvmField
   public final var cameraRoll: Float
      private set

   @JvmField
   @Nullable
   public final var vehiclePoseStack: PoseStack?
      private set

   @JvmField
   public final var noSprintTicks: Float
      private set

   @JvmField
   public final var canDoubleJump: Boolean
      private set

   @JvmField
   public final var holdArtilleryIndicator: Int
      private set

   @JvmField
   public final var holdToEjection: Int
      private set

   @JvmField
   public final var isEditing: Boolean
      private set

   @JvmField
   public final var shootCoolDown: Int
      private set

   @JvmField
   @Nullable
   public final var nearestEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var seekingEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var lockingEntity: Entity?
      private set

   @JvmField
   @Nullable
   public final var seekingPos: Vec3?
      private set

   @JvmField
   @Nullable
   public final var lockingPos: Vec3?
      private set

   @JvmField
   public final var seekingTime: Int
      private set

   @JvmField
   public final var guideType: Int
      private set

   @JvmField
   public final var lockOn: Boolean
      private set

   @JvmField
   @Nullable
   public final var nearestEntityVehicle: Entity?
      private set

   @JvmField
   @Nullable
   public final var seekingEntityVehicle: Entity?
      private set

   @JvmField
   @Nullable
   public final var lockingEntityVehicle: Entity?
      private set

   @JvmField
   @Nullable
   public final var seekingPosVehicle: Vec3?
      private set

   @JvmField
   @Nullable
   public final var lockingPosVehicle: Vec3?
      private set

   @JvmField
   public final var seekingTimeVehicle: Int
      private set

   @JvmField
   public final var lockOnVehicle: Boolean
      private set

   @JvmField
   @Nullable
   public final var lastOperatingGunUUID: UUID?
      private set

   @JvmField
   public final var keysCache: Short
      private set

   @JvmField
   public final var loiterLastForwardTapTick: Int = -20
      private set

   @JvmField
   public final var loiterForwardTapCount: Int
      private set

   @JvmField
   public final var unloadPassengersHoldTicks: Int
      private set

   @JvmField
   public final var unloadPassengersLastTapTick: Int = -20
      private set

   @JvmField
   public final var unloadPassengersTapCount: Int
      private set

   @JvmField
   public final var wasUnloadPassengersDown: Boolean
      private set

   @JvmField
   public final var disconnectTowingLastTapTick: Int = -20
      private set

   @JvmField
   public final var disconnectTowingTapCount: Int
      private set

   @JvmField
   public final var wasDisconnectTowingDown: Boolean
      private set

   @JvmField
   @NotNull
   public final var tdmSavedData: TDMSavedData = TDMSavedData()
      private set

   @JvmField
   public final var activeThermalImaging: Boolean
      private set

   @JvmField
   public final var fov: Double = 70.0
      private set

   @JvmField
   @Nullable
   public final var modelViewMatrix: Matrix4f?
      private set

   @JvmField
   @Nullable
   public final var projectionMatrix: Matrix4f?
      private set

   private final var lastX: Float
   private final var lastY: Float

   @JvmField
   @NotNull
   public final var bombHitPosO: Vec3
      private set

   @JvmField
   @NotNull
   public final var bombHitPos: Vec3
      private set

   @JvmField
   @Nullable
   public final var missileLockingPos: BlockPos?
      private set

   @JvmStatic
   public final var handsomeGogglesActive: Boolean

   @SubscribeEvent
   public fun handleWeaponTurn(event: RenderHandEvent) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val xRotOffset: Float = Mth.lerp(event.getPartialTick(), var10000.xBobO, var10000.xBob)
         val yRotOffset: Float = Mth.lerp(event.getPartialTick(), var10000.yBobO, var10000.yBob)
         val xRot: Float = var10000.getViewXRot(event.getPartialTick()) - xRotOffset
         val yRot: Float = var10000.getViewYRot(event.getPartialTick()) - yRotOffset
         turnRot[0] = RangesKt.coerceIn(0.05 * (double)xRot, -5.0, 5.0) * (1 - 0.75 * zoomTime)
         turnRot[1] = RangesKt.coerceIn(0.05 * (double)yRot, -10.0, 10.0) * (1 - 0.75 * zoomTime)
         turnRot[2] = RangesKt.coerceIn(0.1 * (double)yRot, -10.0, 10.0) * (1 - zoomTime)
      }
   }

   @JvmStatic
   public fun isFreeCam(player: Player): Boolean {
      val vehicle: Entity = player.getVehicle()
      return vehicle is VehicleEntity && (vehicle as VehicleEntity).allowFreeCam() && ModKeyMappings.FREE_CAMERA.isDown()
   }

   @JvmStatic
   public fun isNacelleCam(player: Player): Boolean {
      val vehicle: Entity = player.getVehicle()
      if (vehicle is VehicleEntity) {
         val data: GunData = (vehicle as VehicleEntity).getGunData(player as Entity)
         if (data != null) {
            return data.get(GunProp.USE_NACELLE_CAMERA) && zoomVehicle
         }
      }

      return false
   }

   private fun isMoving(): Boolean {
      val var10000: LocalPlayer = localPlayer
      return var10000 != null
         && (mc.options.keyLeft.isDown() || mc.options.keyRight.isDown() || mc.options.keyUp.isDown() || mc.options.keyDown.isDown() || var10000.isSprinting())
      }

   @SubscribeEvent
   public fun handleClientTick(event: Post) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (mc.getFps() <= 20) {
            this.handleGunShoot()
            this.handleVehicleGunShoot()
         }

         val stack: ItemStack = var10000.getMainHandItem()
         if (notInGame && !ClickEventHandler.switchZoom) {
            zoom = false
         }

         if (var10000.onGround() && canDoubleJump) {
            canDoubleJump = false
         }

         recoilForce *= 0.55
         ClientSyncedEntityHandler.clean()
         isProne(var10000 as Player)
         this.handleVariableDecrease()
         this.aimAtVillager(var10000 as Player)
         CrossHairOverlay.handleRenderDamageIndicator()
         this.staminaSystem()
         this.handlePlayerSprint()
         val var10001: Player = var10000 as Player
         this.handleLungeAttack(var10001, stack)
         this.handleGunMelee(var10000 as Player, stack)
         this.weaponZooming(stack)
         this.lockWeaponSeeking(var10000 as Player, stack)
         this.vehicleWeaponSeeking(var10000 as Player)
         this.handleThermalImaging(var10000 as Player)
         handleHandsomeGoggles(var10000 as Player)
         this.handleShootDelay(var10000 as Player, stack)
         this.handleControlVehicle(var10000 as Player, stack)
         this.handleArtilleryIndicator(var10000 as Player, stack)
         this.calculateBombHitPos(var10000 as Player)
         LightPositionRegistry.tick()
      }
   }

   @JvmStatic
   public fun hasThermalImagingGoggles(): Boolean {
      val var0: Any = CuriosApi.getCuriosInventory(localPlayer as LivingEntity).map({ p0: Any ->
         `$tmp0`(p0) as java.lang.Boolean
      }).orElseGet({ 
         false
      })
      return var0 as java.lang.Boolean
   }

   public fun handleThermalImaging(player: Player) {
      var hasThermalImagingGoggles: Boolean = hasThermalImagingGoggles()
      val vehicle: Entity = player.getVehicle()
      if (vehicle is VehicleEntity) {
         val index: Int = (vehicle as VehicleEntity).getSeatIndex(player as Entity)
         if (index != -1) {
            val seat: SeatInfo = CollectionsKt.getOrNull((vehicle as VehicleEntity).computed().seats(), index) as SeatInfo
            if (seat != null && seat.hasThermalImaging) {
               hasThermalImagingGoggles = true
            }
         }
      }

      if (!activeThermalImaging || !hasThermalImagingGoggles) {
         activeThermalImaging = false
         turnOffThermalImaging()
      } else if (Minecraft.getInstance().gameRenderer.currentEffect() == null) {
         turnOnThermalImaging()
      }
   }

   @JvmStatic
   public fun turnOnThermalImaging() {
      ThermalShaderHandler.Companion.setActive(true)
      mc.gameRenderer.loadEffect(Mod.Companion.loc("shaders/post/night_vision.json"))
   }

   @JvmStatic
   public fun turnOffThermalImaging() {
      if (ThermalShaderHandler.Companion.isActive()) {
         mc.gameRenderer.shutdownEffect()
         ThermalShaderHandler.Companion.setActive(false)
      }
   }

   @JvmStatic
   public fun isWearingHandsomeGoggles(player: Player): Boolean {
      return player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.HANDSOME_GOGGLES.get() as Item)
   }

   @JvmStatic
   public fun handleHandsomeGoggles(player: Player) {
      val shouldBeActive: Boolean = isWearingHandsomeGoggles(player) && mc.options.getCameraType() === CameraType.FIRST_PERSON
      if (shouldBeActive && !handsomeGogglesActive) {
         handsomeGogglesActive = false
         turnOnHandsomeGoggles()
      } else if (!shouldBeActive && handsomeGogglesActive) {
         turnOffHandsomeGoggles()
      }
   }

   @JvmStatic
   public fun turnOnHandsomeGoggles() {
      handsomeGogglesActive = true
      mc.gameRenderer.loadEffect(Mod.Companion.loc("shaders/post/handsome_goggles.json"))
   }

   @JvmStatic
   public fun turnOffHandsomeGoggles() {
      handsomeGogglesActive = false
      mc.gameRenderer.shutdownEffect()
   }

   public fun handleShootDelay(player: Player, stack: ItemStack) {
      val item: Item = stack.getItem()
      if (item is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
         var uuid: UUID = null

         try {
            uuid = data.gunDataTag.getUUID("UUID")
         } catch (var8: Exception) {
         }

         if (notInGame) {
            burstFireAmount = 0
         }

         if (uuid == null || !(uuid == lastOperatingGunUUID)) {
            this.resetGunStatus()
            this.resetLungeMineStatus()
         }

         lastOperatingGunUUID = uuid
         if ((holdingFireKey || zoom && stack.is(ModItems.MINIGUN.get() as Item)) && (item as GunItem).canShoot(data, player as Entity)) {
            holdingFireKeyTicks = RangesKt.coerceAtMost(holdingFireKeyTicks + 1, data.get(GunProp.SHOOT_DELAY).intValue() + 1)
            MuzzleFlashHelper.spawnToolFlash(player, stack)
            if (stack.is(ModItems.MINIGUN.get() as Item)) {
               player.playSound(ModSounds.MINIGUN_ROTATE.get() as SoundEvent, 1.0F, 0.7F + data.get(GunProp.RPM).floatValue() / 3600.0F)
            }

            if (stack.is(ModItems.QL_1031.get() as Item) && player.tickCount % 5 == 0) {
               val var9: Double = (Math.random() - 0.5) * 2
               player.level()
                  .addParticle(
                     ParticleTypes.CHERRY_LEAVES as ParticleOptions, player.getX() + var9, player.getEyeY() + 0.5 * var9, player.getZ() + var9, 0.0, 0.0, 0.0
                  )
               }
         }
      } else {
         lastOperatingGunUUID = null
      }
   }

   public fun handleArtilleryIndicator(player: Player, stack: ItemStack) {
      if ((
            stack.is(ModItems.ARTILLERY_INDICATOR.get() as Item)
               || stack.is(ModItems.MONITOR.get() as Item) && player.getOffhandItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)
         )
         && holdingFireKey) {
         holdArtilleryIndicator = RangesKt.coerceIn(holdArtilleryIndicator + 1, 0, 20)
         if (holdArtilleryIndicator >= 19 && shootCoolDown == 0) {
            MinecraftUtil.sendPacketToServer(ArtilleryIndicatorFireMessage.INSTANCE)
            shootCoolDown = 10
         }
      } else {
         holdArtilleryIndicator = 0
      }

      if (shootCoolDown > 0) {
         shootCoolDown += -1
      }
   }

   public fun calculateBombHitPos(player: Player) {
      val var4: Entity = player.getVehicle()
      val var10000: VehicleEntity = var4 as? VehicleEntity
      if ((var4 as? VehicleEntity) != null) {
         val gunData: GunData = var10000.getGunData(player as Entity)
         bombHitPosO = bombHitPos
         val var6: Vec3
         if (gunData != null && gunData.get(GunProp.CROSSHAIR) == "@AirBomb") {
            var6 = var10000.bombHitPos(player as Entity)
         } else {
            val var5: Vec3 = Vec3.ZERO
            var6 = var5
         }

         bombHitPos = var6
      }
   }

   public fun handleControlVehicle(player: Player, stack: ItemStack) {
      val tag: CompoundTag = NBTTool.getTag(stack)
      var keys: Short = 0
      val vehicle: Entity = player.getVehicle()
      if (!notInGame && vehicle is VehicleEntity && (vehicle as VehicleEntity).getFirstPassenger() == player
         || stack.is(ModItems.MONITOR.get() as Item) && tag.getBoolean("Using") && tag.getBoolean("Linked")) {
         if (ModKeyMappings.MOVE_LEFT.isDown()) {
            keys = (short)(0 or 1)
         }

         if (ModKeyMappings.MOVE_RIGHT.isDown()) {
            keys = (short)(keys or 2)
         }

         if (ModKeyMappings.MOVE_FORWARD.isDown()) {
            keys = (short)(keys or 4)
         }

         if (ModKeyMappings.MOVE_BACKWARD.isDown()) {
            keys = (short)(keys or 8)
         }

         if (ModKeyMappings.MOVE_SPACE.isDown()) {
            keys = (short)(keys or 16)
         }

         if (ModKeyMappings.MOVE_SHIFT.isDown()) {
            keys = (short)(keys or 32)
         }

         if (ModKeyMappings.RELEASE_DECOY.isDown()) {
            keys = (short)(keys or 64)
         }

         if (holdFireVehicle) {
            keys = (short)(keys or 128)
         }

         if (ModKeyMappings.MOVE_CTRL.isDown()) {
            keys = (short)(keys or 256)
         }
      }

      if (keys != keysCache) {
         if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).loiterActive || (vehicle as VehicleEntity).computed().engineType != EngineType.AIRCRAFT) {
            MinecraftUtil.sendPacketToServer(VehicleMovementMessage(keys))
         } else if ((keys and 4) != 0 && (keysCache and 4) == 0) {
            val currentTick: Int = player.tickCount
            if (player.tickCount - loiterLastForwardTapTick <= 10) {
               MinecraftUtil.sendPacketToServer(LoiterOverrideMessage.INSTANCE)
               loiterForwardTapCount = 0
               loiterLastForwardTapTick = -20
            } else {
               loiterForwardTapCount = 1
               loiterLastForwardTapTick = currentTick
               player.displayClientMessage(
                  Component.translatable("tips.superbwarfare.loiter_override_hint", arrayOf(ModKeyMappings.MOVE_FORWARD.getKey().getDisplayName().getString())) as Component,
                  true
               )
            }
         }

         keysCache = keys
      }

      if (vehicle is VehicleEntity
         && (vehicle as VehicleEntity).allowEjection((vehicle as VehicleEntity).getSeatIndex(player as Entity))
         && ModKeyMappings.DISMOUNT.isDown()) {
         holdToEjection = RangesKt.coerceIn(holdToEjection + 1, 0, 10)
         if (holdToEjection >= 10) {
            MinecraftUtil.sendPacketToServer(PlayerStopRidingMessage(true))
            stopVehicleReloadSound(player)
         }
      } else {
         holdToEjection = 0
      }

      if (vehicle is VehicleEntity && (vehicle as VehicleEntity).getFirstPassenger() == player && (vehicle as VehicleEntity).passengers.size() > 1) {
         val var11: Boolean = ModKeyMappings.UNLOAD_PASSENGERS.isDown()
         val var13: Boolean = var11 && !wasUnloadPassengersDown
         wasUnloadPassengersDown = var11
         if (var11) {
            val var15: Int = unloadPassengersHoldTicks++
            if (unloadPassengersHoldTicks >= 20) {
               MinecraftUtil.sendPacketToServer(VehicleUnloadPassengersMessage(false))
               unloadPassengersHoldTicks = 0
            }
         } else {
            unloadPassengersHoldTicks = 0
         }

         if (var13) {
            val var16: Int = player.tickCount
            if (player.tickCount - unloadPassengersLastTapTick <= 10) {
               MinecraftUtil.sendPacketToServer(VehicleUnloadPassengersMessage(true))
               unloadPassengersTapCount = 0
               unloadPassengersLastTapTick = -20
               unloadPassengersHoldTicks = 0
            } else {
               unloadPassengersTapCount = 1
               unloadPassengersLastTapTick = var16
               player.displayClientMessage(
                  Component.translatable(
                     "tips.superbwarfare.unload_passengers_hint",
                     arrayOf(
                        ModKeyMappings.UNLOAD_PASSENGERS.getKey().getDisplayName().getString(),
                        ModKeyMappings.UNLOAD_PASSENGERS.getKey().getDisplayName().getString()
                     )
                  ) as Component,
                  true
               )
            }
         }
      } else {
         wasUnloadPassengersDown = false
         unloadPassengersHoldTicks = 0
      }

      if (vehicle is VehicleEntity && (vehicle as VehicleEntity).getFirstPassenger() == player) {
         val var12: Boolean = ModKeyMappings.DISCONNECT_TOWING.isDown()
         val var14: Boolean = var12 && !wasDisconnectTowingDown
         wasDisconnectTowingDown = var12
         if (var14) {
            val var17: Int = player.tickCount
            if (player.tickCount - disconnectTowingLastTapTick <= 10) {
               MinecraftUtil.sendPacketToServer(VehicleDisconnectTowingMessage.INSTANCE)
               disconnectTowingTapCount = 0
               disconnectTowingLastTapTick = -20
            } else {
               disconnectTowingTapCount = 1
               disconnectTowingLastTapTick = var17
               player.displayClientMessage(
                  Component.translatable(
                     "tips.superbwarfare.disconnect_towing_hint", arrayOf(ModKeyMappings.DISCONNECT_TOWING.getKey().getDisplayName().getString())
                  ) as Component,
                  true
               )
            }
         }
      } else {
         wasDisconnectTowingDown = false
      }
   }

   public fun lockWeaponSeeking(player: Player, stack: ItemStack) {
      if (stack.getItem() is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
         val lockTime: Int = data.get(GunProp.SEEK_TIME).intValue()
         val seekAngle: Double = data.get(GunProp.SEEK_ANGLE).doubleValue() * ((mc.options.fov().get() as java.lang.Number).floatValue() / 80.0F)
         val range: Double = data.get(GunProp.SEEK_RANGE).doubleValue()
         val maxGuidedRange: Double = data.get(GunProp.MAX_GUIDED_RANGE).doubleValue()
         val canGuidedByRadar: Boolean = data.get(GunProp.CAN_GUIDED_BY_RADAR)
         val affectedByStealthTarget: Boolean = data.get(GunProp.AFFECTED_BY_STEALTH_TARGET)
         val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
         if (zoomTime > 0.7) {
            nearestEntity = SeekTool.Builder(player as Entity, false, 2, null)
               .withinRangeSeekWeapon(range, maxGuidedRange, affectedByStealthTarget, canGuidedByRadar)
               .withinAngle(seekAngle)
               .baseFilter()
               .heightRange(data.get(GunProp.MIN_TARGET_HEIGHT).doubleValue(), data.get(GunProp.MAX_TARGET_HEIGHT).doubleValue())
               .smokeFilter()
               .noVehicle()
               .noClip()
               .buildWithClosestSeekWeapon(canGuidedByRadar)
               var var10002: Vec3 = player.getViewVector(1.0F)
            val decoy: Entity = TraceTool.findLookDecoy(player, cameraPos, var10002, range)
            if (decoy != null && decoy.getType().is(ModTags.EntityTypes.DECOY)) {
               nearestEntity = decoy
               this.seekFailure(player)
            }

            if (data.get(GunProp.SEEK_TYPE) === SeekType.HOLD_FIRE) {
               if (nearestEntity != null && !player.isShiftKeyDown()) {
                  if (seekingTime > lockTime + 2 && !lockOn) {
                     lockingEntity = seekingEntity
                     lockOn = true
                  }

                  label221@
                  if (seekingEntity != null) {
                     val var24: Vec3 = player.getLookAngle()
                     var var34: Vec3 = player.getEyePosition()
                     val var43: Entity = seekingEntity
                     var34 = var34.vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var43, 1.0F))
                     if (!(VectorToolKt.angleTo(var24, var34) > seekAngle) && SeekTool.NOT_IN_SMOKE.test(seekingEntity)) {
                        val var36: Entity = player as Entity
                        val var44: Entity = seekingEntity
                        if (this.noClip(var36, var44)) {
                           break@label221
                        }
                     }

                     this.seekFailure(player)
                  }

                  if (holdingFireKey) {
                     if (seekingEntity == null) {
                        seekingEntity = nearestEntity
                     }

                     if (nearestEntity != null && lockingPos == null) {
                        val var20: Int = seekingTime++
                        val var25: Entity = seekingEntity
                        if ((!var25.passengers.isEmpty() || seekingEntity is VehicleEntity) && player.tickCount % 3 == 0 && !lockOn) {
                           val var50: Entity = seekingEntity
                           val var51: UUID = var50.getUUID()
                           MinecraftUtil.sendPacketToServer(SeekingWeaponWarningMessage(false, var51))
                        }

                        guideType = 0
                     }
                  } else {
                     if (lockOn) {
                        if (lockingEntity != null) {
                           val var45: Double = gunSpread
                           val var49: Boolean = zoom
                           val var55: Entity = lockingEntity
                           val var56: UUID = var55.getUUID()
                           val var58: Entity = lockingEntity
                           MinecraftUtil.sendPacketToServer(ShootMessage(var45, var49, var56, var58.getEyePosition().toVector3f()))
                        }

                        lockOn = false
                     }

                     this.seekFailure(player)
                  }
               } else {
                  seekingPos = player.level()
                     .clip(
                        ClipContext(
                           player.getEyePosition(),
                           player.getEyePosition().add(player.getViewVector(1.0F).scale(512.0)),
                           Block.VISUAL,
                           Fluid.ANY,
                           player as Entity
                        )
                     )
                     .getLocation()
                     if (seekingTime > lockTime + 2 && !lockOn) {
                     lockOn = true
                  }

                  label237@
                  if (lockingPos != null) {
                     val var22: Vec3 = player.getLookAngle()
                     var var31: Vec3 = player.getEyePosition()
                     var10002 = lockingPos
                     var31 = var31.vectorTo(var10002)
                     if (!(VectorToolKt.angleTo(var22, var31) > seekAngle)) {
                        val var33: Entity = player as Entity
                        var10002 = lockingPos
                        if (this.noClip(var33, var10002)) {
                           break@label237
                        }
                     }

                     seekingTime = 0
                     this.seekFailure(player)
                  }

                  if (!holdingFireKey) {
                     if (lockOn) {
                        if (lockingPos != null) {
                           val var42: Double = gunSpread
                           val var48: Boolean = zoom
                           val var57: Vec3 = lockingPos
                           MinecraftUtil.sendPacketToServer(ShootMessage(var42, var48, null, var57.toVector3f()))
                        }

                        lockOn = false
                     }

                     this.seekFailure(player)
                  } else {
                     run label245@{
                        if (seekingPos != null) {
                           val var23: Vec3 = seekingPos
                           if (var23.distanceToSqr(player.getEyePosition()) < range * range) {
                              val var18: Int = seekingTime++
                              if (seekingTime == 1) {
                                 lockingPos = seekingPos
                              }
                              return@label245
                           }
                        }

                        seekingTime = 0
                        lockingPos = null
                     }

                     guideType = 1
                  }
               }
            } else if (data.get(GunProp.SEEK_TYPE) === SeekType.HOLD_ZOOM) {
               if (seekingTime > lockTime + 2 && !lockOn) {
                  lockingEntity = seekingEntity
                  lockOn = true
               }

               label254@
               if (seekingEntity != null) {
                  val var10000: Vec3 = player.getLookAngle()
                  var var10001: Vec3 = player.getEyePosition()
                  val var37: Entity = seekingEntity
                  var10001 = var10001.vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var37, 1.0F))
                  if (!(VectorToolKt.angleTo(var10000, var10001) > seekAngle) && SeekTool.NOT_IN_SMOKE.test(seekingEntity)) {
                     val var30: Entity = player as Entity
                     val var38: Entity = seekingEntity
                     if (this.noClip(var30, var38)) {
                        break@label254
                     }
                  }

                  this.seekFailure(player)
               }

               if (zoomTime > 0.7) {
                  if (seekingEntity == null) {
                     seekingEntity = nearestEntity
                  }

                  if (nearestEntity != null && data.hasEnoughAmmoToShoot(player as Entity)) {
                     val result: Int = seekingTime++
                     val var21: Entity = seekingEntity
                     if ((!var21.passengers.isEmpty() || seekingEntity is VehicleEntity) && player.tickCount % 3 == 0 && !lockOn) {
                        val var10003: Entity = seekingEntity
                        val var46: UUID = var10003.getUUID()
                        MinecraftUtil.sendPacketToServer(SeekingWeaponWarningMessage(false, var46))
                     }
                  }
               } else {
                  this.seekFailure(player)
               }

               if (lockOn && holdingFireKey && lockingEntity != null) {
                  val var39: Double = gunSpread
                  val var47: Boolean = zoom
                  val var10004: Entity = lockingEntity
                  val var54: UUID = var10004.getUUID()
                  val var10005: Entity = lockingEntity
                  MinecraftUtil.sendPacketToServer(ShootMessage(var39, var47, var54, var10005.getEyePosition().toVector3f()))
                  holdingFireKey = false
               }
            }
         } else {
            this.seekFailure(player)
         }

         if (nearestEntity != null) {
            val var26: Entity = nearestEntity
            if (var26.getType().is(ModTags.EntityTypes.DECOY)) {
               this.seekFailure(player)
            }
         }

         if (lockingEntity != null) {
            val var27: Entity = lockingEntity
            if (!var27.isAlive()) {
               this.seekFailure(player)
            }
         }

         if (seekingTime == 2) {
            this.playLockingSound(data, player)
         }

         if (seekingTime > lockTime) {
            this.playLockedSound(data, player)
            if (guideType == 0 && lockingEntity != null) {
               val var28: Entity = lockingEntity
               if ((!var28.passengers.isEmpty() || lockingEntity is VehicleEntity) && player.tickCount % 2 == 0) {
                  val var52: Entity = lockingEntity
                  val var53: UUID = var52.getUUID()
                  MinecraftUtil.sendPacketToServer(SeekingWeaponWarningMessage(true, var53))
               }
            }
         }
      }
   }

   public fun vehicleWeaponSeeking(player: Player) {
      val seekWeaponInfo: Entity = player.getVehicle()
      val var10000: VehicleEntity = seekWeaponInfo as? VehicleEntity
      if ((seekWeaponInfo as? VehicleEntity) != null) {
         val var27: GunData = var10000.getGunData(player as Entity)
         if (var27 != null) {
            val var28: SeekWeaponInfo = var27.get(GunProp.SEEK_WEAPON_INFO)
            if (var28 != null) {
               val lockTime: Int = var28.seekTime
               val seekAngle: Double = var28.seekAngle
               val seekRange: Double = var28.seekRange
               val cameraPos: Vec3 = mc.gameRenderer.getMainCamera().getPosition()
               val var29: Vec3 = var10000.getSeekVec(player as Entity, 1.0F)
               if (var29 != null) {
                  val canGuidedByRadar: Boolean = var28.canGuidedByRadar
                  nearestEntityVehicle = SeekTool.Builder(player as Entity, false, 2, null)
                     .withinRangeSeekWeapon(seekRange, var28.maxGuidedRange, var28.affectedByStealthTarget, canGuidedByRadar)
                     .withinAngle(cameraPos, var29, seekAngle)
                     .baseFilter()
                     .heightRange(var28.minTargetHeight, var28.maxTargetHeight)
                     .sizeBiggerThan(var28.minTargetSize)
                     .smokeFilter()
                     .noVehicle()
                     .noClip()
                     .notFriendly()
                     .buildWithClosest(cameraPos, var29, canGuidedByRadar)
                     val decoy: Entity = TraceTool.findLookDecoy(player, cameraPos, var29, seekRange)
                  if (decoy != null && decoy.getType().is(ModTags.EntityTypes.DECOY)) {
                     nearestEntityVehicle = decoy
                     this.seekFailure(player)
                  }

                  if (var28.onlyLockBlock) {
                     seekingPosVehicle = player.level()
                        .clip(ClipContext(cameraPos, cameraPos.add(var29.scale(seekRange)), Block.VISUAL, Fluid.ANY, player as Entity))
                        .getLocation()
                        if (seekingTimeVehicle > lockTime + 2 && !lockOnVehicle) {
                        lockOnVehicle = true
                     }

                     label148@
                     if (lockingPosVehicle != null) {
                        var var10002: Vec3 = lockingPosVehicle
                        val var10001: Vec3 = cameraPos.vectorTo(var10002)
                        if (!(VectorToolKt.angleTo(var29, var10001) > seekAngle)) {
                           val var34: Entity = player as Entity
                           var10002 = lockingPosVehicle
                           if (this.noClip(var34, var10002)) {
                              break@label148
                           }
                        }

                        this.seekFailure(player)
                     }

                     label153@
                     if (ModKeyMappings.VEHICLE_SEEK.isDown()) {
                        if (seekingPosVehicle != null) {
                           val var30: Vec3 = seekingPosVehicle
                           if (var30.distanceToSqr(cameraPos) < seekRange * seekRange) {
                              val var24: Int = seekingTimeVehicle++
                              if (seekingTimeVehicle == 1) {
                                 lockingPosVehicle = seekingPosVehicle
                              }
                              break@label153
                           }
                        }

                        this.seekFailure(player)
                     } else {
                        this.seekFailure(player)
                     }
                  } else if (var28.onlyLockEntity) {
                     if (seekingTimeVehicle > lockTime + 2 && !lockOnVehicle) {
                        lockingEntityVehicle = seekingEntityVehicle
                        lockOnVehicle = true
                     }

                     if (ModKeyMappings.VEHICLE_SEEK.isDown()) {
                        if (seekingEntityVehicle == null) {
                           seekingEntityVehicle = nearestEntityVehicle
                        }

                        if (seekingEntityVehicle != null && lockingPosVehicle == null) {
                           val var26: Int = seekingTimeVehicle++
                           val var31: Entity = seekingEntityVehicle
                           if ((!var31.getPassengers().isEmpty() || seekingEntityVehicle is VehicleEntity) && player.tickCount % 3 == 0 && !lockOnVehicle) {
                              val var10003: Entity = seekingEntityVehicle
                              val var40: UUID = var10003.getUUID()
                              MinecraftUtil.sendPacketToServer(SeekingWeaponWarningMessage(false, var40))
                           }
                        }
                     } else {
                        this.seekFailure(player)
                     }
                  }

                  label167@
                  if (seekingEntityVehicle != null) {
                     var var38: Entity = seekingEntityVehicle
                     val var35: Vec3 = cameraPos.vectorTo(VectorTool.lerpGetEntityBoundingBoxCenter(var38, 1.0F))
                     if (!(VectorToolKt.angleTo(var29, var35) > seekAngle) && SeekTool.NOT_IN_SMOKE.test(seekingEntityVehicle)) {
                        val var36: Entity = player as Entity
                        var38 = seekingEntityVehicle
                        if (this.noClip(var36, var38)) {
                           break@label167
                        }
                     }

                     this.seekFailure(player)
                  }

                  if (lockingEntityVehicle != null) {
                     val var32: Entity = lockingEntityVehicle
                     if (!var32.isAlive()) {
                        this.seekFailure(player)
                     }
                  }

                  if (seekingTimeVehicle == 2) {
                     this.playLockingSound(var27, player)
                  }

                  if (seekingTimeVehicle > lockTime) {
                     this.playLockedSound(var27, player)
                     if (var28.onlyLockEntity && lockingEntityVehicle != null) {
                        val var33: Entity = lockingEntityVehicle
                        if ((!var33.passengers.isEmpty() || lockingEntityVehicle is VehicleEntity) && player.tickCount % 2 == 0) {
                           val var41: Entity = lockingEntityVehicle
                           val var42: UUID = var41.getUUID()
                           MinecraftUtil.sendPacketToServer(SeekingWeaponWarningMessage(true, var42))
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public fun seekFailure(player: Player) {
      seekingTimeVehicle = 0
      lockOnVehicle = false
      lockingEntityVehicle = null
      seekingEntityVehicle = null
      lockingPosVehicle = null
      seekingTime = 0
      lockOn = false
      lockingEntity = null
      seekingEntity = null
      lockingPos = null
      VehicleMainWeaponHudOverlay.lock = false
      stopVehicleSeekSound(player)
   }

   public fun playLockingSound(data: GunData, player: Player) {
      player.playSound((data.get(GunProp.SOUND_INFO) as SoundInfo).locking, 2.0F, 1.0F)
   }

   public fun playLockedSound(data: GunData, player: Player) {
      player.playSound((data.get(GunProp.SOUND_INFO) as SoundInfo).locked, 2.0F, 1.0F)
   }

   public fun noClip(entity: Entity, e: Entity): Boolean {
      return entity.level().clip(ClipContext(entity.getEyePosition(), e.getEyePosition(), Block.COLLIDER, Fluid.NONE, entity)).getType() != Type.BLOCK
   }

   public fun noClip(entity: Entity, pos: Vec3): Boolean {
      return entity.level().clip(ClipContext(entity.getEyePosition(), pos, Block.COLLIDER, Fluid.NONE, entity)).getType() != Type.BLOCK
   }

   public fun weaponZooming(stack: ItemStack) {
      if (stack.getItem() is GunItem) {
         MinecraftUtil.sendPacketToServer(WeaponZoomingMessage(zoomTime >= 0.7))
      }
   }

   public fun staminaSystem() {
      if (!mc.isPaused()) {
         if (localPlayer != null) {
            if (breath) {
               stamina += 0.5F
            } else if (stamina > 0.0F) {
               stamina = RangesKt.coerceAtLeast(stamina - 0.5F, 0.0F)
            }

            if (stamina >= 100.0F) {
               exhaustion = true
               breath = false
            }

            if (exhaustion && stamina <= 0.0F) {
               exhaustion = false
            }

            if (ModKeyMappings.BREATH.isDown() && zoom) {
               switchTime = RangesKt.coerceAtMost(switchTime + 0.65, 5.0)
            } else if (switchTime > 0.0 && stamina == 0.0F) {
               switchTime = RangesKt.coerceAtLeast(switchTime - 0.15, 0.0)
            }
         }
      }
   }

   public fun handlePlayerSprint() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (var10000.isShiftKeyDown() || var10000.isPassenger() || var10000.isInWater() || zoom) {
            noSprintTicks = 3.0F
         }

         if (noSprintTicks > 0.0F) {
            noSprintTicks += -1.0F
         }

         if (zoom || holdingFireKey) {
            var10000.setSprinting(false)
         }
      }
   }

   private fun handleVariableDecrease() {
      if (holdingFireKeyTicks > 0 && !holdingFireKey) {
         holdingFireKeyTicks += -1
         if (holdingFireKeyTicks == 0) {
            holdingFireKeyTicks0 = 0.0F
         }
      }

      if (dismountCountdown > 0) {
         dismountCountdown += -1
      }

      if (aimVillagerCountdown > 0) {
         aimVillagerCountdown += -1
      }

      if (switchVehicleWeaponCooldown > 0) {
         switchVehicleWeaponCooldown += -1
      }
   }

   @JvmStatic
   public fun isProne(player: Player): Boolean {
      val level: Level = player.level()
      if (player.getPose() === Pose.SWIMMING && !player.isSwimming()) {
         return true
      } else {
         val forward: Vec3 = Vec3(player.getLookAngle().x, 0.0, player.getLookAngle().z).normalize()
         return player.isCrouching()
            && level.getBlockState(BlockPos.containing(player.getX() + 0.7 * forward.x, player.getY() + 0.5, player.getZ() + 0.7 * forward.z)).canOcclude()
            && !level.getBlockState(BlockPos.containing(player.getX() + 0.7 * forward.x, player.getY() + 1.5, player.getZ() + 0.7 * forward.z)).canOcclude()
         }
   }

   public fun handleGunMelee(player: Player, stack: ItemStack) {
      val item: Item = stack.getItem()
      if (item is GunItem) {
         val data: GunData = GunData.Companion.from$default(GunData.Companion, stack, null, 2, null)
         val vehicle: Entity = player.getVehicle()
         if ((item as GunItem).hasMeleeAttack(data)
            && gunMelee == 0
            && drawTime < 0.01
            && (ModKeyMappings.MELEE.isDown() || data.meleeOnly() && holdingFireKey)
            && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(player as LivingEntity))
            && !holdFireVehicle
            && !notInGame
            && !isEditing
            && !GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.normal()
            && !GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.empty()
            && !data.reloading()
            && !data.charging()
            && !player.getCooldowns().isOnCooldown(item)) {
            gunMelee = data.get(GunProp.MELEE_DURATION).intValue()
            fireCooldown = gunMelee + 4.0
         }

         if (gunMelee == data.get(GunProp.MELEE_DURATION).intValue() - data.get(GunProp.MELEE_DAMAGE_TIME).intValue()) {
            this.doGunMeleeAttack(player, (double)data.get(GunProp.MELEE_ANGLE).intValue(), data.get(GunProp.MELEE_RANGE).doubleValue())
         }
      }

      if (gunMelee > 0) {
         gunMelee += -1
      }
   }

   public fun doGunMeleeAttack(player: Player, angle: Double, customRange: Double) {
      player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F)
      val lookingEntity: Entity = TraceTool.findMeleeEntity(player as Entity, player.entityInteractionRange() + customRange)
      val targetEntities: java.util.List = SeekTool.seekLivingEntities(player as Entity, player.entityInteractionRange() + customRange, angle / (double)2)
      val attackList: java.util.List = ArrayList()
      if (lookingEntity != null) {
         attackList.add(lookingEntity)
      }

      if (!targetEntities.isEmpty()) {
         val `destination$iv$iv`: java.lang.Iterable = targetEntities
         val `$i$f$mapTo`: java.util.Collection = ArrayList()

         for (it in `destination$iv$iv`) {
            if ((it as Entity).isAlive() && !(it as Entity == lookingEntity)) {
               `$i$f$mapTo`.add(it)
            }
         }

         CollectionsKt.addAll(
            attackList, CollectionsKt.sortedWith(`$i$f$mapTo` as java.util.List, ClientEventHandler$doGunMeleeAttack$$inlined$sortedBy$1(player))
         )
      }

      player.swing(InteractionHand.MAIN_HAND)
      val var25: java.lang.Iterable = attackList
      val var26: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(attackList, 10))

      for (var29 in var25) {
         var26.add((var29 as Entity).getUUID())
      }

      MinecraftUtil.sendPacketToServer(MeleeAttackMessage(var26 as MutableList<UUID>))
   }

   public fun handleLungeAttack(player: Player, stack: ItemStack) {
      if (stack.is(ModItems.LUNGE_MINE.get() as Item) && lungeAttack == 0 && lungeDraw == 0 && usingLunge) {
         lungeAttack = 18
         usingLunge = false
         player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 1.0F)
      }

      if (stack.is(ModItems.LUNGE_MINE.get() as Item) && (lungeAttack >= 9 && lungeAttack <= 10.5 || lungeSprint > 0)) {
         val lookingEntity: Entity = OverlayTraceHandler.playerReachEntity
         val result: BlockHitResult = player.level()
            .clip(
               ClipContext(
                  player.getEyePosition(),
                  player.getEyePosition().add(player.getLookAngle().scale(MinecraftUtil.getBlockReach(player) + 0.5)),
                  Block.OUTLINE,
                  Fluid.NONE,
                  player as Entity
               )
            )
            val looking: Vec3 = Vec3.atLowerCornerOf(
            player.level()
               .clip(
                  ClipContext(
                     player.getEyePosition(),
                     player.getEyePosition().add(player.getLookAngle().scale(MinecraftUtil.getBlockReach(player) + 0.5)),
                     Block.OUTLINE,
                     Fluid.NONE,
                     player as Entity
                  )
               )
               .getBlockPos() as Vec3i
         )
         val blockState: BlockState = player.level().getBlockState(BlockPos.containing(looking.x, looking.y, looking.z))
         if (lookingEntity != null) {
            val var10003: UUID = lookingEntity.getUUID()
            val var10004: Vec3 = result.getLocation()
            MinecraftUtil.sendPacketToServer(LungeMineAttackMessage(0, var10003, var10004))
            lungeSprint = 0
            lungeAttack = 0
            lungeDraw = 15
         } else if ((
               blockState.canOcclude()
                  || blockState.getBlock() is DoorBlock
                  || blockState.getBlock() is CrossCollisionBlock
                  || blockState.getBlock() is BellBlock
            )
            && lungeSprint == 0) {
            val var10: UUID = player.getUUID()
            val var11: Vec3 = result.getLocation()
            MinecraftUtil.sendPacketToServer(LungeMineAttackMessage(1, var10, var11))
            lungeSprint = 0
            lungeAttack = 0
            lungeDraw = 15
         }
      }

      if (lungeSprint > 0) {
         lungeSprint += -1
      }

      if (lungeAttack > 0) {
         lungeAttack += -1
      }

      if (lungeDraw > 0) {
         lungeDraw += -1
      }
   }

   @SubscribeEvent
   public fun handleWeaponFire(event: Pre) {
      if (mc.getFps() > 20) {
         this.handleVehicleGunShoot()
         this.handleGunShoot()
      }
   }

   public fun handleGunShoot() {
      if (clientLevel != null) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            val player: LocalPlayer = var10000
            if (notInGame) {
               holdingFireKey = false
            }

            val stack: ItemStack = var10000.getMainHandItem()
            val item: Item = stack.getItem()
            if (item !is GunItem) {
               clientTimer.stop()
               fireSpread = 0.0
               gunSpread = 0.0
            } else {
               val var40: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var40, stack, null, 2, null)
               val resource: DefaultGunResource = GunResource.compute(stack)
               val mode: FireMode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode
               val partialHoldingFireKeyTicks: Double = Mth.lerp((double)this.getDelta(), (double)holdingFireKeyTicks0, (double)holdingFireKeyTicks)
               holdingFireKeyTicks0 = holdingFireKeyTicks
               if (partialHoldingFireKeyTicks > holdingFireKeyTicks
                  && partialHoldingFireKeyTicks > data.get(GunProp.SHOOT_DELAY).doubleValue() * 0.25
                  && shouldPlayDischargeSound) {
                  if (resource.dischargeSound != null) {
                     var10000.playSound(resource.dischargeSound, (float)partialHoldingFireKeyTicks * 0.03F, 0.6F + (float)partialHoldingFireKeyTicks * 0.02F)
                  }

                  shouldPlayDischargeSound = false
                  burstFireAmount = 0
               }

               if (!(item as GunItem).canShoot(data, var10000 as Entity)) {
                  burstFireAmount = 0
               }

               val var39: Float = RangesKt.coerceAtMost(this.getDelta(), 0.8F)
               val basicDev: Double = data.get(GunProp.SPREAD).doubleValue()
               val walk: Double = if (this.isMoving()) 0.3 * basicDev else 0.0
               val sprint: Double = if (var10000.isSprinting()) 0.25 * basicDev else 0.0
               val crouching: Double = if (var10000.isCrouching()) -0.15 * basicDev else 0.0
               val prone: Double = if (isProne(var10000 as Player)) -0.3 * basicDev else 0.0
               val jump: Double = if (var10000.onGround()) 0.0 else 0.35 * basicDev
               val ride: Double = if (var10000.onGround()) -0.25 * basicDev else 0.0
               val zoomSpread: Double = 1 - (1 - data.get(GunProp.ZOOM_SPREAD_RATE).doubleValue()) * zoomTime
               gunSpread = Mth.lerp(
                  0.14 * (double)var39,
                  gunSpread,
                  if (!data.isShotgun && !stack.is(ModItems.MINIGUN.get() as Item))
                     zoomSpread * (0.7 * basicDev + walk + sprint + crouching + prone + jump + ride + 0.8 * fireSpread)
                     else
                     1.2 * zoomSpread * (basicDev + 0.2 * (walk + sprint + crouching + prone + jump + ride) + fireSpread)
               )
               fireCooldown = if (noSprintTicks == 0.0F && var10000.isSprinting() && !zoom && !holdingFireKey)
                  RangesKt.coerceIn(fireCooldown + (double)((float)3 * var39), 0.0, 24.0)
                  else
                  RangesKt.coerceIn(fireCooldown - (double)6 * ((double)5 / (data.get(GunProp.WEIGHT).doubleValue() + (double)4)) * (double)var39, 0.0, 40.0)
                  val cooldown: Int = MathKt.roundToInt(
                  (double)1000 / ((double)RangesKt.coerceIn(data.get(GunProp.RPM).intValue() + customRpm, 1, 114514) / 60.0)
               )
               if (clientTimer.progress == 0L && stack.is(ModItems.TRACHELIUM.get() as Item) && holdingFireKey) {
                  revolverPreTime = RangesKt.coerceIn(revolverPreTime + 0.3 * (double)var39, 0.0, 1.0)
                  revolverWheelPreTime = RangesKt.coerceIn(revolverWheelPreTime + 0.32 * (double)var39, 0.0, if (revolverPreTime > 0.7) 1.0 else 0.55)
               } else {
                  revolverPreTime = RangesKt.coerceIn(revolverPreTime - 1.2 * (double)var39, 0.0, 1.0)
               }

               val vehicle: Entity = var10000.getVehicle()
               if ((holdingFireKey || burstFireAmount > 0)
                  && holdingFireKeyTicks >= data.get(GunProp.SHOOT_DELAY).intValue()
                  && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(var10000 as LivingEntity))
                  && !holdFireVehicle
                  && (item as GunItem).canShoot(data, var10000 as Entity)
                  && !(item as GunItem).useSpecialFireProcedure(data)
                  && fireCooldown == 0.0
                  && sprintBasicRotX * sprintBasicRotY * sprintBasicRotZ < 1.0E-4
                  && drawTime < 0.01
                  && !notInGame
                  && !isEditing) {
                  if (mode === FireMode.SEMI) {
                     if (clientTimer.progress == 0L) {
                        clientTimer.start()
                        this.shootClient(var10000 as Player)
                     }
                  } else {
                     if (!clientTimer.started()) {
                        clientTimer.start()
                        clientTimer.progress = (long)cooldown + 1L
                     }

                     if (clientTimer.progress >= cooldown) {
                        var newProgress: Long = clientTimer.progress

                        do {
                           this.shootClient(player as Player)
                           newProgress -= cooldown
                        } while (newProgress - cooldown > 0L)

                        clientTimer.progress = newProgress
                     }
                  }

                  if (notInGame) {
                     clientTimer.stop()
                  }
               } else {
                  if (mode != FireMode.SEMI && clientTimer.progress >= cooldown) {
                     clientTimer.stop()
                  }

                  fireSpread = 0.0
               }

               if (mode === FireMode.SEMI && clientTimer.progress >= cooldown) {
                  clientTimer.stop()
               }

               if (GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.normal()
                  || GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).reload.empty()) {
                  customRpm = 0
               }

               data.save()
            }
         }
      }
   }

   public fun shootClient(player: Player) {
      val stack: ItemStack = player.getMainHandItem()
      val mode: Item = stack.getItem()
      val var10000: GunItem = mode as? GunItem
      if ((mode as? GunItem) != null) {
         val var18: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var18, stack, null, 2, null)
         if (var10000.canShoot(data, player as Entity) && !var10000.useSpecialFireProcedure(data)) {
            val var13: FireMode = GunData.selectedFireModeInfo$default(data, null, 1, null).mode
            if (var13 != FireMode.AUTO) {
               holdingFireKey = false
            }

            if (data.get(GunProp.CLEAR_HOLD_PROGRESS_AFTER_SHOOT)) {
               holdingFireKeyTicks = 0
            }

            if (var13 === FireMode.BURST && burstFireAmount == 1) {
               fireCooldown = data.get(GunProp.BURST_COOLDOWN).intValue()
            }

            if (burstFireAmount > 0) {
               burstFireAmount += -1
            }

            for (type in Perk.Type.getEntries()) {
               val var9: java.util.Iterator = data.perk.getInstances(type).iterator()
               val var19: java.lang.Comparable
               if (!var9.hasNext()) {
                  var19 = null
               } else {
                  val it: PerkInstance = var9.next() as PerkInstance
                  var var15: java.lang.Comparable = it.perk.getModifiedCustomRPM(customRpm, data, it)

                  while (var9.hasNext()) {
                     val itx: PerkInstance = var9.next() as PerkInstance
                     val var17: java.lang.Comparable = itx.perk.getModifiedCustomRPM(customRpm, data, itx)
                     if (var15.compareTo(var17) < 0) {
                        var15 = var17
                     }
                  }

                  var19 = var15
               }

               customRpm = if (var19 as Int != null) var19 as Int else customRpm
            }

            if (stack.is(ModItems.DEVOTION.get() as Item)) {
               customRpm = RangesKt.coerceAtMost(customRpm + 15, 500)
            }

            if (data.get(GunProp.BOLT_ACTION_TIME).intValue() > 0 && data.hasEnoughAmmoToShoot(player as Entity)) {
               data.bolt.needed.set(true)
            }

            revolverPreTime = 0.0
            revolverWheelPreTime = 0.0
            this.playGunClientSounds(player)
            this.handleClientShoot()
         }
      }
   }

   public fun handleClientShoot() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         if (stack.getItem() is GunItem) {
            val var8: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var8, stack, null, 2, null)
            val var9: ShootMessage = ShootMessage
            val var11: UUID
            if (lockedEntity != null) {
               val var10004: Entity = lockedEntity
               var11 = var10004.getUUID()
            } else {
               var11 = null
            }

            var9./* $VF: Unable to resugar constructor */<init>(gunSpread, zoom, var11, null)
            MinecraftUtil.sendPacketToServer(var9)
            fireRecoilTime = 10.0
            val flashParams: MuzzleFlashHelper.FlashParams = MuzzleFlashHelper.calculateFromStack(stack)
            if (flashParams != null) {
               val var10: Vec3 = var10000.getEyePosition()
               val var10001: Vec3 = var10000.getLookAngle()
               MuzzleFlashHelper.spawnFlashCone(var10, var10001, flashParams)
            }

            if (data.get(GunProp.RECOIL).doubleValue() != 0.0) {
               var10000.setDeltaMovement(var10000.getDeltaMovement().add(var10000.getViewVector(1.0F).scale(-data.get(GunProp.RECOIL).doubleValue())))
            }

            recoilY = (float)(2 * Math.random() - 1) * (data.get(GunProp.RECOIL_Y).doubleValue() * 10)
            if (shellIndex < 5) {
               val var7: Int = shellIndex++
            }

            noSprintTicks = 7.0F
            shellIndexTime[shellIndex] = 0.001
            randomShell[0] = 1 + 0.2 * (Math.random() - 0.5)
            randomShell[1] = 0.2 + (Math.random() - 0.5)
            randomShell[2] = 0.7 + (Math.random() - 0.5)
         }
      }
   }

   public fun playGunClientSounds(player: Player) {
      val stack: ItemStack = player.getMainHandItem()
      val item: Item = stack.getItem()
      if (item is GunItem) {
         if (item == ModItems.SENTINEL.get()) {
            val data: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
            if (data != null && data.getEnergyStored() > 0) {
               player.playSound(
                  ModSounds.SENTINEL_CHARGE_FIRE_1P.get() as SoundEvent, 2.0F, (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
               )
               return
            }
         }

         if (item == ModItems.SECONDARY_CATACLYSM.get()) {
            val var16: IEnergyStorage = stack.getCapability(EnergyStorage.ITEM) as IEnergyStorage
            if (zoom && var16 != null && var16.getEnergyStored() > 3000) {
               player.playSound(
                  ModSounds.SECONDARY_CATACLYSM_FIRE_1P_CHARGE.get() as SoundEvent,
                  2.0F,
                  (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
               )
               return
            }
         }

         val var10000: GunData.Companion = GunData.Companion
         val var17: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
         val var19: Perk = var17.perk.get(Perk.Type.AMMO)
         val var20: SoundInfo = var17.get(GunProp.SOUND_INFO)
         val pitch: Float = if (var17.heat.get() <= 75.0) 1.0F else (float)(1 - 0.02 * Math.abs((double)75 - var17.heat.get()))
         if (var19 == ModPerks.INSTANCE.BEAST_BULLET.get()) {
            player.playSound(ModSounds.HENG.get() as SoundEvent, 1.0F, (float)(((double)2 * Math.random() - (double)1) * (double)0.1F + (double)pitch))
         }

         val fire1p: SoundEvent = if (var17.attachment.get(AttachmentType.BARREL) == 2) var20.fire1PSilent else var20.fire1P
         if (fire1p != null) {
            player.playSound(fire1p, 4.0F, (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)pitch))
         }

         val shooterHeight: Double = player.getEyePosition()
            .distanceTo(
               Vec3.atLowerCornerOf(
                  player.level()
                     .clip(
                        ClipContext(
                           player.getEyePosition(), player.getEyePosition().add(Vec3(0.0, -1.0, 0.0).scale(10.0)), Block.OUTLINE, Fluid.NONE, player as Entity
                        )
                     )
                     .getBlockPos() as Vec3i
               )
            )
            val `delay$iv`: Int = (int)(1 + 1.5 * shooterHeight)
         if ((int)(1 + 1.5 * shooterHeight) > 0) {
            Mod.Companion
               .queueClientWork(`delay$iv`, ClientEventHandler$playGunClientSounds$$inlined$queueClientWorkIfDelayed$1(stack, var17, player, shooterHeight))
            } else if (GunResource.compute(stack).ejectShell) {
            if (GunData.selectedAmmoConsumer$default(var17, null, 1, null).type === AmmoConsumer.AmmoConsumeType.PLAYER_AMMO) {
               val var21: Ammo = GunData.selectedAmmoConsumer$default(var17, null, 1, null).playerAmmoType
               when (ClientEventHandler.WhenMappings.$EnumSwitchMapping$0[var21.ordinal()]) {
                  1 -> player.playSound(
                        ModSounds.SHELL_CASING_SHOTGUN.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast(0.75 - 0.12 * shooterHeight, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
                  2, 3 -> player.playSound(
                        ModSounds.SHELL_CASING_50CAL.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast((double)1 - 0.15 * shooterHeight, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
                  else -> player.playSound(
                        ModSounds.SHELL_CASING_NORMAL.get() as SoundEvent,
                        (float)RangesKt.coerceAtLeast(1.5 - 0.2 * shooterHeight, 0.0),
                        (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
                     )
               }
            } else {
               player.playSound(
                  ModSounds.SHELL_CASING_NORMAL.get() as SoundEvent,
                  (float)RangesKt.coerceAtLeast(1.5 - 0.2 * shooterHeight, 0.0),
                  (float)(((double)2 * Math.random() - (double)1) * (double)0.05F + (double)1.0F)
               )
            }
         }
      }
   }

   public fun handleVehicleGunShoot() {
      if (clientLevel != null) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            val player: LocalPlayer = var10000
            if (notInGame) {
               clientTimerVehicle.stop()
               holdFireVehicle = false
            }

            val vehicle: Entity = var10000.getVehicle()
            if (vehicle is VehicleEntity && (vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity))) {
               val var10: GunData = (vehicle as VehicleEntity).getGunData((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity))
               if (var10 == null) {
                  return
               }

               val gunData: GunData = var10
               if (!(vehicle as VehicleEntity).canShoot(var10000 as LivingEntity)) {
                  holdFireVehicle = false
                  return
               }

               var rpm: Int = (vehicle as VehicleEntity).vehicleWeaponRpm(var10000 as LivingEntity)
               if (rpm == 0) {
                  rpm = 240
               }

               val cooldown: Int = MathKt.roundToInt((double)1000 / ((double)rpm / 60.0))
               if (holdFireVehicle) {
                  if (var10.get(GunProp.DEFAULT_FIRE_MODE) == "Semi") {
                     if (clientTimerVehicle.progress == 0L) {
                        clientTimerVehicle.start()
                        this.clientShootVehicle(var10000 as Player, vehicle as VehicleEntity, var10)
                     }
                  } else {
                     if (!clientTimerVehicle.started()) {
                        clientTimerVehicle.start()
                        clientTimerVehicle.progress = (long)cooldown + 1L
                     }

                     if (clientTimerVehicle.progress >= cooldown) {
                        var newProgress: Long = clientTimerVehicle.progress

                        do {
                           this.clientShootVehicle(player as Player, vehicle as VehicleEntity, gunData)
                           newProgress -= cooldown
                        } while (newProgress - cooldown > 0L)

                        clientTimerVehicle.progress = newProgress
                     }
                  }

                  if (notInGame) {
                     clientTimerVehicle.stop()
                  }
               } else if (clientTimerVehicle.progress >= cooldown) {
                  clientTimerVehicle.stop()
               }
            } else {
               clientTimerVehicle.stop()
            }
         }
      }
   }

   public fun clientShootVehicle(player: Player, vehicle: VehicleEntity, gunData: GunData) {
      val var10000: VehicleFireMessage = VehicleFireMessage
      val var4: UUID
      if (lockingEntityVehicle != null) {
         val var10002: Entity = lockingEntityVehicle
         var4 = var10002.getUUID()
      } else {
         var4 = null
      }

      var var5: Vector3f
      if (lockingPosVehicle != null) {
         val var10003: Vec3 = lockingPosVehicle
         var5 = var10003.toVector3f()
      } else {
         val var6: SeekWeaponInfo = gunData.get(GunProp.SEEK_WEAPON_INFO)
         label49@
         if (var6 != null && var6.inputBlockPos) {
            if (missileLockingPos != null) {
               val var7: Vec3 = missileLockingPos.getCenter()
               if (var7 != null) {
                  var5 = var7.toVector3f()
                  break@label49
               }
            }

            var5 = null
         } else {
            var5 = null
         }
      }

      var10000./* $VF: Unable to resugar constructor */<init>(var4, var5, null, null, 12, null)
      MinecraftUtil.sendPacketToServer(var10000)
      if (mc.options.getCameraType() === CameraType.FIRST_PERSON || zoomVehicle) {
         this.playVehicleClientSounds(player, vehicle)
      }
   }

   public fun playVehicleClientSounds(player: Player, vehicle: VehicleEntity) {
      val var10000: GunData = vehicle.getGunData(vehicle.getSeatIndex(player as Entity))
      if (var10000 != null) {
         val var7: SoundEvent = (var10000.get(GunProp.SOUND_INFO) as SoundInfo).fire1P
         if (var7 != null) {
            player.playSound(
               var7,
               1.0F,
               if (vehicle.getWeaponHeat(player as LivingEntity) <= 60)
                  1.0F
                  else
                  (float)((double)1 - 0.011 * (double)Math.abs(60 - vehicle.getWeaponHeat(player as LivingEntity)))
            )
         }
      }
   }

   @SubscribeEvent
   public fun handleWeaponBreathSway(event: Pre) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         val data: Item = stack.getItem()
         val var16: GunItem = data as? GunItem
         if ((data as? GunItem) != null) {
            val vehicle: Entity = var10000.getVehicle()
            if (vehicle !is VehicleEntity
               || !(var10000 == (vehicle as VehicleEntity).getFirstPassenger())
               || !(vehicle as VehicleEntity).hidePassenger(var10000 as Entity)) {
               val var17: GunData.Companion = GunData.Companion
val var15: GunData = GunData.Companion.from$default(var17, stack, null, 2, null)
val times: Float = 2 * RangesKt.coerceAtMost(this.getDelta(), 0.8F)
val pose: Float = if (var10000.isCrouching() && var10000.getBbHeight() >= 1.0F && !isProne(var10000 as Player))
   0.85F
   else
   (if (isProne(var10000 as Player)) (if (var15.attachment.get(AttachmentType.GRIP) != 3 && !var16.hasBipod(var15)) 0.25F else 0.0F) else 1.0F)
   var var18: Double
               when (var15.attachment.get(AttachmentType.STOCK)) {
                  1 -> var18 = 1.0
                  2 -> var18 = 0.55
                  else -> var18 = 0.8
               }

               val customWeight: Float = RangesKt.coerceIn((float)var15.get(GunProp.WEIGHT).doubleValue(), 1.0F, 30.0F)
               if (!breath && zoom) {
                  var10000.setXRot(
                     (float)(
                        (double)var10000.getXRot()
                           - (double)0.01F
                              * Math.sin(0.03 * (double)var10000.tickCount)
                              * (double)pose
                              * Mth.nextDouble(RandomSource.create(), 0.1, 1.0)
                              * (double)times
                              * var18
                              * ((double)1 - 0.03 * (double)customWeight)
                     )
                  )
                  var10000.xRotO = var10000.getXRot()
                  var10000.setYRot(
                     (float)(
                        (double)var10000.getYRot()
                           - (double)0.005F
                              * Math.cos(0.025 * ((double)var10000.tickCount + (Math.PI * 2)))
                              * (double)pose
                              * Mth.nextDouble(RandomSource.create(), 0.05, 1.25)
                              * (double)times
                              * var18
                              * ((double)1 - 0.03 * (double)customWeight)
                     )
                  )
                  var10000.yRotO = var10000.getYRot()
               }
            }
         }
      }
   }

   private fun getDelta(): Float {
      return deltaFrameTime
   }

   @SubscribeEvent
   public fun computeCameraAngles(event: ComputeCameraAngles) {
      if (clientLevel != null) {
         val stack: Entity = event.getCamera().getEntity()
         val var10000: LivingEntity = stack as? LivingEntity
         if ((stack as? LivingEntity) != null) {
            val var12: LocalPlayer = localPlayer
            if (var12 != null) {
               val var11: ItemStack = var10000.getMainHandItem()
               if (var11.is(ModItems.MONITOR.get() as Item)) {
                  if (MinecraftUtil.getOrCreateTag(var11).getBoolean("Using") && MinecraftUtil.getOrCreateTag(var11).getBoolean("Linked")) {
                     this.handleDroneCamera(event, var10000)
                  }
               }

               val yaw: Float = event.getYaw()
               val pitch: Float = event.getPitch()
               val roll: Float = event.getRoll()
               shakeTime = Mth.lerp(0.05 * (double)this.getDelta(), shakeTime, 0.0)
               val vehicle: Entity = var12.getVehicle()
               if (shakeTime > 0.0) {
                  val shakeRadiusAmplitude: Float = RangesKt.coerceIn(
                     (float)((double)1 - var12.position().distanceTo(Vec3(shakePos[0], shakePos[1], shakePos[2])) / shakeRadius), 0.0F, 1.0F
                  )
                  val onVehicle: Boolean = vehicle != null
                  if (shakeType > 0.0) {
                     event.setYaw(
                        (float)(
                           (double)yaw
                              + shakeTime
                                 * Math.sin((Math.PI / 2) * shakeTime)
                                 * shakeAmplitude
                                 * (double)shakeRadiusAmplitude
                                 * shakeType
                                 * (if (onVehicle) 0.1 else 1.0)
                        )
                     )
                     event.setPitch(
                        (float)(
                           (double)pitch
                              - shakeTime
                                 * Math.sin((Math.PI / 2) * shakeTime)
                                 * shakeAmplitude
                                 * (double)shakeRadiusAmplitude
                                 * shakeType
                                 * (if (onVehicle) 0.1 else 1.0)
                        )
                     )
                     cameraRoll = (float)(
                        roll - shakeTime * Math.sin((Math.PI / 2) * shakeTime) * shakeAmplitude * shakeRadiusAmplitude * (if (onVehicle) 0.1 else 1.0)
                     )
                  } else {
                     event.setYaw(
                        (float)(
                           (double)yaw
                              - shakeTime
                                 * Math.sin((Math.PI / 2) * shakeTime)
                                 * shakeAmplitude
                                 * (double)shakeRadiusAmplitude
                                 * shakeType
                                 * (if (onVehicle) 0.1 else 1.0)
                        )
                     )
                     event.setPitch(
                        (float)(
                           (double)pitch
                              + shakeTime
                                 * Math.sin((Math.PI / 2) * shakeTime)
                                 * shakeAmplitude
                                 * (double)shakeRadiusAmplitude
                                 * shakeType
                                 * (if (onVehicle) 0.1 else 1.0)
                        )
                     )
                     cameraRoll = (float)(
                        roll + shakeTime * Math.sin((Math.PI / 2) * shakeTime) * shakeAmplitude * shakeRadiusAmplitude * (if (onVehicle) 0.1 else 1.0)
                     )
                  }
               }

               cameraPitch = event.getPitch()
               cameraYaw = event.getYaw()
               cameraRoll *= 0.99F
               if (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(var12 as LivingEntity)) {
                  if (var11.getItem() is GunItem) {
                     this.handleWeaponSway(var10000)
                     this.handleWeaponMove(var10000)
                     this.handleWeaponZoom(var10000)
                     this.handleWeaponFire(event, var10000)
                     this.handleWeaponShell()
                     this.handleGunRecoil()
                     this.handleBowPullAnimation(var10000, var11)
                     this.handleWeaponDraw(var10000)
                     this.handlePlayerCamera(event)
                  }

                  this.handleShockCamera(event, var10000)
               }
            }
         }
      }
   }

   private fun handleDroneCamera(event: ComputeCameraAngles, entity: LivingEntity) {
      val stack: ItemStack = entity.getMainHandItem()
      val var10000: Level = entity.level()
      val var10001: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("LinkedDrone")
      val var5: DroneEntity = EntityFindUtil.findDrone(var10000, var10001)
      if (var5 != null) {
         cameraRoll = var5.getRoll((float)event.getPartialTick() * ((float)1 - var5.getPitch((float)event.getPartialTick()) / (float)90))
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public fun onRenderHand(event: RenderHandEvent) {
      if (vehiclePoseStack === event.getPoseStack()) {
         event.getPoseStack().popPose()
         vehiclePoseStack = null
      }

      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val leftHand: InteractionHand = if (mc.options.mainHand().get() === HumanoidArm.RIGHT) InteractionHand.OFF_HAND else InteractionHand.MAIN_HAND
         val rightHand: InteractionHand = if (mc.options.mainHand().get() === HumanoidArm.RIGHT) InteractionHand.MAIN_HAND else InteractionHand.OFF_HAND
         val rightHandItem: ItemStack = var10000.getItemInHand(rightHand)
         if (event.getHand() === leftHand) {
            if (rightHandItem.getItem() is GunItem) {
               event.setCanceled(true)
            }

            if (rightHandItem.is(ModItems.LUNGE_MINE.get() as Item)) {
               event.setCanceled(true)
            }

            if (var10000.isUsingItem() && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
               event.setCanceled(true)
            }
         }

         if (event.getHand() === rightHand) {
            if (rightHandItem.getItem() is GunItem && drawTime > 0.15) {
               event.setCanceled(true)
            }

            if (var10000.isUsingItem() && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
               event.setCanceled(true)
            }
         }

         val stack: ItemStack = var10000.getMainHandItem()
         if (stack.is(ModItems.MONITOR.get() as Item)) {
            if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Using") && MinecraftUtil.getOrCreateTag(stack).getBoolean("Linked")) {
               val var8: Level = var10000.level()
               val var10001: java.lang.String = MinecraftUtil.getOrCreateTag(stack).getString("LinkedDrone")
               if (EntityFindUtil.findDrone(var8, var10001) != null) {
                  event.setCanceled(true)
               }
            }
         }

         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity
            && (
               (vehicle as VehicleEntity).banHand(var10000 as LivingEntity)
                  || !zoom && mc.options.getCameraType() === CameraType.FIRST_PERSON && ModKeyMappings.FREE_CAMERA.isDown()
            )) {
            event.setCanceled(true)
         }
      }
   }

   private fun handleWeaponSway(entity: LivingEntity) {
      val stack: ItemStack = entity.getMainHandItem()
      val var10000: Player = entity as? Player
      if ((entity as? Player) != null) {
         val times: Item = stack.getItem()
         val var10: GunItem = times as? GunItem
         if ((times as? GunItem) != null) {
            val var11: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var11, stack, null, 2, null)
            val var9: Float = 2 * RangesKt.coerceAtMost(this.getDelta(), 0.8F)
            val pose: Double = if (var10000.isShiftKeyDown() && var10000.getBbHeight() >= 1.0F && isProne(var10000))
               0.85
               else
               (if (isProne(var10000)) (if (data.attachment.get(AttachmentType.GRIP) != 3 && !var10.hasBipod(data)) 0.25 else 0.0) else 1.0)
               swayTime += 0.05 * var9
            swayX = pose * -0.008 * Math.sin(swayTime) * (1 - 0.95 * zoomTime)
            swayY = pose * 0.125 * Math.sin(swayTime - 1.585) * (1 - 0.95 * zoomTime) - 3 * moveRotZ
         }
      }
   }

   private fun handleWeaponMove(entity: LivingEntity) {
      val stack: ItemStack = entity.getMainHandItem()
      val var10000: Player = entity as? Player
      if ((entity as? Player) != null) {
         val times: Item = stack.getItem()
         val var20: GunItem = times as? GunItem
         if ((times as? GunItem) != null) {
            val var21: GunData.Companion = GunData.Companion
            val data: GunData = GunData.Companion.from$default(var21, stack, null, 2, null)
            val var19: Float = 3.7F * RangesKt.coerceAtMost(this.getDelta(), 0.8F)
            val moveSpeed: Double = (entity as Player).getDeltaMovement().horizontalDistance()
            val animSpeed: Double = if (entity.onGround()) (if ((entity as Player).isSprinting()) 1.8 else 2.0) else 0.005
            val customWeight: Double = RangesKt.coerceIn(data.get(GunProp.WEIGHT).doubleValue(), 1.0, 50.0)
            if (!isEditing) {
               moveRotZ = if (!(entity as Player).isSprinting() && mc.options.keyUp.isDown() && firePosTimer == 0.0 && var20 !is SuperStarShooterItem)
                  Mth.lerp(0.2 * (double)var19, moveRotZ, 0.14) * (1 - zoomTime)
                  else
                  Mth.lerp(0.2 * (double)var19, moveRotZ, 0.0) * (1 - zoomTime)
                  if ((entity as Player).isSprinting()
                  && !data.reloading()
                  && firePosTimer == 0.0
                  && !ModKeyMappings.FIRE.isDown()
                  && noSprintTicks == 0.0F
                  && zoomTime < 0.5) {
                  sprintBasicRotX = RangesKt.coerceIn(Mth.lerp((double)(0.3F * var19) / (customWeight + (double)4), sprintBasicRotX, 1.0), 0.0, 1.0)
                  sprintBasicRotY = RangesKt.coerceIn(Mth.lerp((double)(0.18F * var19) / (customWeight + (double)4), sprintBasicRotY, 1.0), 0.0, 1.0)
                  sprintBasicRotZ = RangesKt.coerceIn(Mth.lerp((double)(0.3F * var19) / (customWeight + (double)4), sprintBasicRotZ, 1.0), 0.0, 1.0)
                  sprintBasicPosX = RangesKt.coerceIn(Mth.lerp((double)(0.8F * var19) / (customWeight + (double)4), sprintBasicPosX, 1.0), 0.0, 1.0)
                  sprintBasicPosY = RangesKt.coerceIn(Mth.lerp((double)(0.25F * var19) / (customWeight + (double)4), sprintBasicPosY, 1.0), 0.0, 1.0)
                  sprintBasicPosZ = RangesKt.coerceIn(Mth.lerp((double)(0.8F * var19) / (customWeight + (double)4), sprintBasicPosZ, 1.0), 0.0, 1.0)
               } else {
                  sprintBasicRotX = RangesKt.coerceIn(Mth.lerp((double)(1.4F * var19) / customWeight, sprintBasicRotX, 0.0), 0.0, 1.0)
                  sprintBasicRotY = RangesKt.coerceIn(Mth.lerp((double)(0.96F * var19) / customWeight, sprintBasicRotY, 0.0), 0.0, 1.0)
                  sprintBasicRotZ = RangesKt.coerceIn(Mth.lerp((double)(1.4F * var19) / customWeight, sprintBasicRotZ, 0.0), 0.0, 1.0)
                  sprintBasicPosX = RangesKt.coerceIn(Mth.lerp((double)(0.8F * var19) / customWeight, sprintBasicPosX, 0.0), 0.0, 1.0)
                  sprintBasicPosY = RangesKt.coerceIn(Mth.lerp((double)(0.8F * var19) / customWeight, sprintBasicPosY, 0.0), 0.0, 1.0)
                  sprintBasicPosZ = RangesKt.coerceIn(Mth.lerp((double)(0.8F * var19) / customWeight, sprintBasicPosZ, 0.0), 0.0, 1.0)
               }
            }

            if (this.isMoving()) {
               moveTime = moveTime + 0.15 * animSpeed * var19 * moveSpeed * (if (firePosTimer != 0.0) 0.4 else 1.0)
               sprintTime = sprintTime
                  + 0.15 * animSpeed * var19 * moveSpeed * (if (var10000.isSprinting()) sprintBasicPosX else 1.0) * (if (firePosTimer != 0.0) 0.4 else 1.0)
                  moveFadeTime = Mth.lerp(0.13 * (double)var19, moveFadeTime, 1.0)
            } else {
               moveFadeTime = Mth.lerp(0.1 * (double)var19, moveFadeTime, 0.0)
            }

            if ((entity as Player).isSprinting() && !data.reloading() && firePosTimer == 0.0 && !ModKeyMappings.FIRE.isDown() && noSprintTicks == 0.0F) {
               sprintFadeTime = if (entity.onGround())
                  Mth.lerp(0.08 * (double)var19, sprintFadeTime, 1.0)
                  else
                  Mth.lerp(0.15 * (double)var19, sprintFadeTime, 0.0)
                  sprintPosX = 2 * Math.sin(Math.PI * sprintTime) * sprintFadeTime
               sprintPosY = 1 * Math.sin((Math.PI * 2) * sprintTime) * sprintFadeTime
            } else {
               sprintPosX = Mth.lerp(0.1 * (double)var19, sprintPosX, 0.0)
               sprintPosY = Mth.lerp(0.1 * (double)var19, sprintPosY, 0.0)
               sprintFadeTime = Mth.lerp(0.1 * (double)var19, sprintFadeTime, 0.0)
            }

            movePosX = 0.2 * Math.sin(Math.PI * moveTime) * (1 - 0.4 * zoomTime) * moveFadeTime
            movePosY = -0.135 * Math.sin((Math.PI * 2) * (moveTime - 0.25)) * (1 - 0.4 * zoomTime) * moveFadeTime
            val left: Boolean = mc.options.keyLeft.isDown()
            val right: Boolean = mc.options.keyRight.isDown()
            var pos: Double = 0.0
            if (left) {
               pos = -0.04
            }

            if (right) {
               pos = 0.04
            }

            if (left && right) {
               pos = 0.0
            }

            movePosHorizon = Mth.lerp(0.1 * (double)var19, movePosHorizon, pos * ((double)1 - (double)1 * zoomTime))
            velocityY = RangesKt.coerceIn(
               Mth.lerp(0.23 * (double)var19, velocityY, (entity as Player).getDeltaMovement().y + 0.078) * ((double)1 - 0.5 * zoomTime), -0.8, 0.8
            )
         }
      }
   }

   @JvmStatic
   public fun gunRootMove(animationProcessor: AnimationProcessor<*>, customX: Float, customY: Float, customZ: Float, useCustomAnim: Boolean) {
      val root: GeoBone = animationProcessor.getBone("root")
      val walkPosX: Float = (float)movePosX
      val walkPosY: Float = (float)(swayY + movePosY)
      val walkRotX: Float = (float)swayX
      val walkRotY: Float = (float)(0.2F * movePosX)
      val walkRotZ: Float = (float)(0.2F * movePosX)
      val i: Int = if (useCustomAnim) 0 else 1
      val basicSprintPosX: Float = (float)(sprintBasicPosX * (1.5 + customX)) * (if (useCustomAnim) 0 else 1)
      val var10000: Double = sprintBasicPosY
      val var10001: Double = -2.35 + customY
      val var10002: Double = 8
      val var10003: Any = AnimationCurves.PARABOLA.apply(sprintBasicPosY)
      val basicSprintPosY: Float = (float)(var10000 * (var10001 - var10002 * (var10003 as java.lang.Number).doubleValue())) * i
      val basicSprintPosZ: Float = (float)(sprintBasicPosZ * (-0.55 + customZ)) * i
      val basicSprintRotX: Float = (float)(sprintBasicRotX * 39 * (float) (Math.PI / 180.0)) * i
      val basicSprintRotY: Float = (float)(sprintBasicRotY * 35.6 * (float) (Math.PI / 180.0)) * i
      val basicSprintRotZ: Float = (float)(sprintBasicRotZ * 34.7 * (float) (Math.PI / 180.0)) * i
      val gunPosX: Float = (float)(walkPosX + basicSprintPosX + sprintPosX * i + 20 * drawTime + 9.3F * movePosHorizon) * (float)(1 - 0.5 * zoomTime)
      val gunPosY: Float = (float)(walkPosY + basicSprintPosY + sprintPosY * i - 40 * drawTime - 2.0F * velocityY) * (float)(1 - 0.5 * zoomTime)
      val gunPosZ: Float = (0.0F + basicSprintPosZ) * (float)(1 - 1 * zoomTime)
      val gunRotX: Float = (float)(
         (walkRotX + basicSprintRotX - (float) (Math.PI / 3) * drawTime - 0.15F * velocityY) * (1 - 0.5 * zoomTime) + (float) (Math.PI / 180.0) * turnRot[0]
      )
      val gunRotY: Float = (float)(
         (walkRotY + basicSprintRotY + 0.2F * sprintBasicPosX * i + (float) (Math.PI * 5.0 / 3.0) * drawTime) * (1 - 0.75 * zoomTime)
            + (float) (Math.PI / 180.0) * turnRot[1]
      )
      val gunRotZ: Float = (float)(
         (walkRotZ + basicSprintRotZ + moveRotZ + (float) (Math.PI / 2) * drawTime + 2.7F * movePosHorizon) * (1 - 0.5 * zoomTime)
            + (float) (Math.PI / 180.0) * turnRot[2]
      )
      root.setPosX(gunPosX)
      root.setPosY(gunPosY)
      root.setPosZ(gunPosZ)
      root.setRotX(gunRotX)
      root.setRotY(gunRotY)
      root.setRotZ(gunRotZ)
   }

   private fun handleWeaponZoom(entity: LivingEntity) {
      val var10000: Player = entity as? Player
      if ((entity as? Player) != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         val var11: GunData.Companion = GunData.Companion
         val data: GunData = GunData.Companion.from$default(var11, stack, null, 2, null)
         val times: Float = 5 * this.getDelta()
         val speed: Double = 7.0 / (data.get(GunProp.WEIGHT).doubleValue() + 2)
         val vehicle: Entity = var10000.getVehicle()
         if (zoom
            && (vehicle !is VehicleEntity || !(vehicle as VehicleEntity).banHand(var10000 as LivingEntity))
            && !notInGame
            && drawTime < 0.01
            && !isEditing
            && (!data.reloading() || data.get(GunProp.ZOOM_RELOAD))) {
            if (fireCooldown <= 10.0) {
               zoomTime = RangesKt.coerceIn(zoomTime + 0.03 * speed * (double)times, 0.0, 1.0)
            }
         } else {
            zoomTime = RangesKt.coerceIn(zoomTime - 0.04 * speed * (double)times, 0.0, 1.0)
         }

         if (zoomPos > 0.8) {
            noSprintTicks = 5.0F
         }

         var var12: Any = AnimationCurves.EASE_IN_OUT_QUINT.apply(zoomTime)
         zoomPos = (var12 as java.lang.Number).doubleValue()
         var12 = AnimationCurves.PARABOLA.apply(zoomTime)
         zoomPosZ = (var12 as java.lang.Number).doubleValue()
      }
   }

   private fun handleWeaponFire(event: ComputeCameraAngles, entity: LivingEntity) {
      val times: Float = (float)(1.65F * customAnimSpeed * RangesKt.coerceAtMost(deltaFrameTime, 0.48F))
      val stack: ItemStack = entity.getMainHandItem()
      val var10000: GunData.Companion = GunData.Companion
      val data: GunData = GunData.Companion.from$default(var10000, stack, null, 2, null)
      val amplitude: Double = 25000.0 * data.get(GunProp.RECOIL_Y).doubleValue() * data.get(GunProp.RECOIL_X).doubleValue()
      if (fireRecoilTime > 0.0) {
         firePosTimer = 0.001
         fireRotTimer = if (fireRotTimer > 0.0) 0.12 else 0.001
         fireRecoilTime -= 7 * times
         fireSpread += 0.1 * times
         firePosZ = firePosZ + (0.8 * firePosZ + 0.4) * (4 * Math.random() + 0.85) * times
         recoilForce += 0.5
      }

      fireSpread = RangesKt.coerceIn(fireSpread - 0.1 * (Math.pow(fireSpread, (double)2) * (double)times), 0.0, 2.0)
      firePosZ = RangesKt.coerceIn(firePosZ - 0.7 * (Math.pow(firePosZ, (double)2) * (double)times), 0.0, 2.5)
      firePosZ *= 0.99
      if (0.0 < firePosTimer) {
         firePosTimer += 0.16 * times
      }

      if (0.0 < fireRotTimer) {
         fireRotTimer += 0.24 * times
      }

      if (firePosTimer >= 2.0) {
         firePosTimer = 0.0
      }

      if (fireRotTimer >= 3.0) {
         fireRotTimer = 0.0
      }

      boltMove = if (firePosTimer > 0.0 && firePosTimer <= 0.5) 1.2 * Mth.sin((float) (Math.PI * 2) * (float)firePosTimer) else 0.0
      if (boltMove > 1.0) {
         boltMove = 1.0
      }

      if (entity !is Player || !(entity as Player).isSpectator()) {
         var shake: Double = MathTool.decayingOscillation(0.6F, 2.0F, 2.0F, (float)firePosTimer)
            * (1 + amplitude)
            * (float)((DisplayConfig.WEAPON_SCREEN_SHAKE.get() as java.lang.Number).doubleValue() / 100.0)
            if (recoilY > 0.0) {
            shake = -shake
         }

         lerpShake = Mth.lerp(event.getPartialTick() * 0.5, lerpShake, shake)
         cameraRot[2] = lerpShake
      }
   }

   @JvmStatic
   public fun handleShootAnimation(bone: GeoBone, x: Float, y: Float, z: Float, rotX: Float, rotY: Float, rotZ: Float, zoomMultiply: Float, customSpeed: Float) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         val barrelType: Item = stack.getItem()
         val var25: GunItem = barrelType as? GunItem
         if ((barrelType as? GunItem) != null) {
            customAnimSpeed = customSpeed
val var26: GunData.Companion = GunData.Companion
val data: GunData = GunData.Companion.from$default(var26, stack, null, 2, null)
val var23: Int = data.attachment.get(AttachmentType.BARREL)
val gripType: Int = data.attachment.get(AttachmentType.GRIP)
val scopeType: Int = data.attachment.get(AttachmentType.SCOPE)
var var27: Float
            when (var23) {
               1 -> var27 = 0.75F
               2 -> var27 = 0.95F
               else -> var27 = 1.0F
            }

            var var28: Float
            when (gripType) {
               1 -> var28 = 0.85F
               2 -> var28 = 0.95F
               else -> var28 = 1.0F
            }

            var var29: Float
            when (gripType) {
               1 -> var29 = 0.95F
               2 -> var29 = 0.85F
               else -> var29 = 1.0F
            }

            var var30: Float
            when (scopeType) {
               2 -> var30 = 1.25F - (float)(zoomTime * 0.8F)
               3 -> var30 = 1.25F - (float)zoomTime
               else -> var30 = 1.25F
            }

            val zoom: Float = (float)(1 - RangesKt.coerceIn(zoomMultiply, 0.0F, 1.0F) * zoomTime)
               * (
                  if (var10000.isShiftKeyDown() && var10000.getBbHeight() >= 1.0F && !isProne(var10000 as Player))
                     0.85F
                     else
                     (if (isProne(var10000 as Player)) (if (data.attachment.get(AttachmentType.GRIP) != 3 && !var25.hasBipod(data)) 0.75F else 0.5F) else 1.0F)
               )
               bone.setPosX(zoom * x * (float)(recoilHorizon * ((double)0.5F * firePosZ)))
            bone.setPosY(zoom * y * (float)((double)getBoneMoveY((float)firePosTimer) * 0.25 * ((double)1 - 0.25 * zoomTime)))
            bone.setPosZ(zoom * z * (float)((double)getBoneMoveZ((float)firePosTimer) * 0.05 + (double)1.1F * firePosZ) * (float)((double)1 - 0.5 * zoomTime))
            bone.setRotX(
               zoom
                  * rotX
                  * (float)((double)(-getBoneRotX((float)fireRotTimer) * (float) (Math.PI / 180.0) * 0.5F) + (double)0.01F * firePosZ)
                  * var28
                  * var27
                  * (float)((double)1 - 0.85 * zoomTime)
                  * var30
            )
            bone.setRotY(
               (float)(
                  (double)((float)3 * zoom * rotY * getBoneRotY((float)fireRotTimer) * (float) (Math.PI / 180.0))
                     * recoilHorizon
                     * (double)var29
                     * (double)var27
                     * ((double)1 - 0.3 * zoomTime)
                     * (double)var30
               )
            )
            bone.setRotZ(
               (float)(
                  (double)((float)2 * zoom * rotZ * getBoneRotZ((float)fireRotTimer) * (float) (Math.PI / 180.0))
                     * recoilHorizon
                     * (double)var29
                     * (double)var27
                     * ((double)1 - 0.5 * zoomTime)
                     * (double)var30
               )
            )
         }
      }
   }

   @JvmStatic
   public fun getBoneRotX(t: Float): Float {
      return if (t <= 0.25F)
         Mth.lerp(t / 0.25F, 0.0F, -5.82024F)
         else
         (
            if (t <= 0.5F)
               Mth.lerp((t - 0.25F) / 0.25F, -5.82024F, -6.38564F)
               else
               (
                  if (t <= 0.75F)
                     Mth.lerp((t - 0.5F) / 0.25F, -6.38564F, -6.0138F)
                     else
                     (
                        if (t <= 1.0F)
                           Mth.lerp((t - 0.75F) / 0.25F, -6.0138F, -3.22698F)
                           else
                           (
                              if (t <= 1.3333F)
                                 Mth.lerp((t - 1.0F) / 0.3333F, -3.22698F, -0.42425F)
                                 else
                                 (
                                    if (t <= 1.75F)
                                       Mth.lerp((t - 1.3333F) / 0.4167F, -0.42425F, 0.23068F)
                                       else
                                       (
                                          if (t <= 2.0833F)
                                             Mth.lerp((t - 1.75F) / 0.3333001F, 0.23068F, -0.09988F)
                                             else
                                             (
                                                if (t <= 2.4167F)
                                                   Mth.lerp((t - 2.0833F) / 0.33339977F, -0.09988F, 0.04509F)
                                                   else
                                                   Mth.lerp((t - 2.4167F) / 0.5833001F, 0.04509F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         )
      }

   @JvmStatic
   public fun getBoneRotY(t: Float): Float {
      return if (t <= 0.25F)
         Mth.lerp(t / 0.25F, 0.0F, 1.33042F)
         else
         (
            if (t <= 0.5F)
               Mth.lerp((t - 0.25F) / 0.25F, 1.33042F, -0.61289F)
               else
               (
                  if (t <= 0.75F)
                     Mth.lerp((t - 0.5F) / 0.25F, -0.61289F, -0.64862F)
                     else
                     (
                        if (t <= 1.0F)
                           Mth.lerp((t - 0.75F) / 0.25F, -0.64862F, -0.95049F)
                           else
                           (
                              if (t <= 1.3333F)
                                 Mth.lerp((t - 1.0F) / 0.3333F, -0.95049F, 0.27786F)
                                 else
                                 (
                                    if (t <= 1.75F)
                                       Mth.lerp((t - 1.3333F) / 0.4167F, 0.27786F, -0.21405F)
                                       else
                                       (
                                          if (t <= 2.0833F)
                                             Mth.lerp((t - 1.75F) / 0.3333001F, -0.21405F, 0.076F)
                                             else
                                             (
                                                if (t <= 2.4167F)
                                                   Mth.lerp((t - 2.0833F) / 0.33339977F, 0.076F, 0.01634F)
                                                   else
                                                   Mth.lerp((t - 2.4167F) / 0.5833001F, 0.01634F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         )
      }

   @JvmStatic
   public fun getBoneRotZ(t: Float): Float {
      return if (t <= 0.25F)
         Mth.lerp(t / 0.25F, 0.0F, 5.79388F)
         else
         (
            if (t <= 0.5F)
               Mth.lerp((t - 0.25F) / 0.25F, 5.79388F, -1.91761F)
               else
               (
                  if (t <= 0.75F)
                     Mth.lerp((t - 0.5F) / 0.25F, -1.91761F, -3.1926F)
                     else
                     (
                        if (t <= 1.0F)
                           Mth.lerp((t - 0.75F) / 0.25F, -3.1926F, 1.89646F)
                           else
                           (
                              if (t <= 1.3333F)
                                 Mth.lerp((t - 1.0F) / 0.3333F, 1.89646F, 0.43549F)
                                 else
                                 (
                                    if (t <= 1.75F)
                                       Mth.lerp((t - 1.3333F) / 0.4167F, 0.43549F, -0.46178F)
                                       else
                                       (
                                          if (t <= 2.0833F)
                                             Mth.lerp((t - 1.75F) / 0.3333001F, -0.46178F, 0.12379F)
                                             else
                                             (
                                                if (t <= 2.4167F)
                                                   Mth.lerp((t - 2.0833F) / 0.33339977F, 0.12379F, -0.04605F)
                                                   else
                                                   Mth.lerp((t - 2.4167F) / 0.5833001F, -0.04605F, 0.0F)
                                             )
                                       )
                                 )
                           )
                     )
               )
         )
      }

   @JvmStatic
   public fun getBoneMoveY(t: Float): Float {
      return if (t <= 0.1667F)
         Mth.lerp(t / 0.1667F, 0.0F, 0.25313F)
         else
         (
            if (t <= 0.3333F)
               Mth.lerp((t - 0.1667F) / 0.16659999F, 0.25313F, 0.69563F)
               else
               (
                  if (t <= 0.5F)
                     Mth.lerp((t - 0.3333F) / 0.1667F, 0.69563F, 0.54937F)
                     else
                     (
                        if (t <= 0.6667F)
                           Mth.lerp((t - 0.5F) / 0.1667F, 0.54937F, 0.05688F)
                           else
                           (
                              if (t <= 0.8333F)
                                 Mth.lerp((t - 0.6667F) / 0.16659999F, 0.05688F, -0.17F)
                                 else
                                 (
                                    if (t <= 1.0F)
                                       Mth.lerp((t - 0.8333F) / 0.1667F, -0.17F, -0.28F)
                                       else
                                       (
                                          if (t <= 1.1667F)
                                             Mth.lerp((t - 1.0F) / 0.1667F, -0.28F, -0.065F)
                                             else
                                             (
                                                if (t <= 1.3333F)
                                                   Mth.lerp((t - 1.1667F) / 0.16659999F, -0.065F, 0.05F)
                                                   else
                                                   (
                                                      if (t <= 1.5833F)
                                                         Mth.lerp((t - 1.3333F) / 0.25F, 0.05F, 0.03F)
                                                         else
                                                         Mth.lerp((t - 1.5833F) / 0.4167F, 0.03F, 0.0F)
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         )
      }

   @JvmStatic
   public fun getBoneMoveZ(t: Float): Float {
      return if (t <= 0.1667F)
         Mth.lerp(t / 0.1667F, 0.0F, 5.205F)
         else
         (
            if (t <= 0.3333F)
               Mth.lerp((t - 0.1667F) / 0.16659999F, 5.205F, 2.775F)
               else
               (
                  if (t <= 0.4167F)
                     Mth.lerp((t - 0.3333F) / 0.08340001F, 2.775F, 0.66F)
                     else
                     (
                        if (t <= 0.5833F)
                           Mth.lerp((t - 0.4167F) / 0.16659999F, 0.66F, -0.005F)
                           else
                           (
                              if (t <= 0.75F)
                                 Mth.lerp((t - 0.5833F) / 0.1667F, -0.005F, -0.485F)
                                 else
                                 (
                                    if (t <= 0.9167F)
                                       Mth.lerp((t - 0.75F) / 0.1667F, -0.485F, -0.095F)
                                       else
                                       (
                                          if (t <= 1.1667F)
                                             Mth.lerp((t - 0.9167F) / 0.25F, -0.095F, 0.06F)
                                             else
                                             (
                                                if (t <= 1.3333F)
                                                   Mth.lerp((t - 1.1667F) / 0.16659999F, 0.06F, 0.1F)
                                                   else
                                                   (
                                                      if (t <= 1.5833F)
                                                         Mth.lerp((t - 1.3333F) / 0.25F, 0.1F, -0.03F)
                                                         else
                                                         Mth.lerp((t - 1.5833F) / 0.4167F, -0.03F, 0.0F)
                                                   )
                                             )
                                       )
                                 )
                           )
                     )
               )
         )
      }

   private fun handleWeaponShell() {
      if (localPlayer != null) {
         val times: Float = RangesKt.coerceAtMost(this.getDelta(), 0.8F)
         if (shellIndex >= 5) {
            shellIndex = 0
            shellIndexTime[0] = 0.001
         }

         repeat(4) { i ->
            if (shellIndexTime[i] > 0.0) {
               shellIndexTime[i] = RangesKt.coerceAtMost(shellIndexTime[i] + (double)((float)8 * times), 50.0)
            }

            if (shellIndexTime[i] == 50.0) {
               shellIndexTime[i] = 0.0
            }
         }
      }
   }

   private fun handleGunRecoil() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val stack: ItemStack = var10000.getMainHandItem()
         val times: Item = stack.getItem()
         val var22: GunItem = times as? GunItem
         if ((times as? GunItem) != null) {
            val var23: GunData.Companion = GunData.Companion
val data: GunData = GunData.Companion.from$default(var23, stack, null, 2, null)
val var21: Float = RangesKt.coerceAtMost(this.getDelta(), 1.6F)
val barrelType: Int = data.attachment.get(AttachmentType.BARREL)
val gripType: Int = data.attachment.get(AttachmentType.GRIP)
var var24: Double
            when (barrelType) {
               1 -> var24 = 1.5
               2 -> var24 = 2.2
               else -> var24 = 2.4
            }

            var var25: Double
            when (gripType) {
               1 -> var25 = 1.25
               2 -> var25 = 0.25
               else -> var25 = 1.5
            }

            var var26: Double
            when (gripType) {
               1 -> var26 = 0.7
               2 -> var26 = 1.75
               else -> var26 = 2.0
            }

            val customWeight: Double = data.get(GunProp.WEIGHT).doubleValue()
            val gunRecoilX: Double = data.get(GunProp.RECOIL_X).doubleValue()
            recoilHorizon = Mth.lerp(0.2 * (double)var21, recoilHorizon, 0.0) + recoilY
            recoilY = 0.0
            val pose: Float = if (var10000.isShiftKeyDown() && var10000.getBbHeight() >= 1.0F && !isProne(var10000 as Player))
               0.7F
               else
               (if (isProne(var10000 as Player)) (if (data.attachment.get(AttachmentType.GRIP) != 3 && !var22.hasBipod(data)) 0.5F else 0.1F) else 1.0F)
               var10000.setYRot(
               var10000.getYRot()
                  - (float)(0.6 * recoilHorizon * (double)pose * (double)var21 * (0.5 + fireSpread) * var24 * ((double)4 / (customWeight + (double)4)) * var25)
            )
            var10000.yRotO = var10000.getYRot()
            if (firePosTimer > 0.0) {
               var rotateX: Float = (float)(
                     70 * pose * gunRecoilX * Math.sin(firePosTimer * Math.PI * (double)2) * (2.2 - firePosTimer) * var24 * (4 / (customWeight + 4)) * var26
                        + 2 * recoilForce * recoilForce * gunRecoilX * pose * var24 * (4 / (customWeight + 4))
                  )
                  * var21
                  if (rotateX < 0.0F) {
                  rotateX *= 1.8F
               }

               var10000.setXRot(var10000.getXRot() - rotateX)
               var10000.xRotO = var10000.getXRot()
            }
         }
      }
   }

   private fun handleShockCamera(event: ComputeCameraAngles, entity: LivingEntity) {
      val var10000: Player = entity as? Player
      if ((entity as? Player) != null) {
         if (!var10000.isSpectator()) {
            if (entity.hasEffect(ModMobEffects.SHOCK) && mc.options.getCameraType() === CameraType.FIRST_PERSON) {
               val shakeStrength: Float = (DisplayConfig.SHOCK_SCREEN_SHAKE.get() as java.lang.Number).intValue() / 100.0F
               if (shakeStrength <= 0.0F) {
                  return
               }

               event.setYaw(mc.gameRenderer.getMainCamera().getYRot() + (float)Mth.nextDouble(RandomSource.create(), -3.0, 3.0) * shakeStrength)
               event.setPitch(mc.gameRenderer.getMainCamera().getXRot() + (float)Mth.nextDouble(RandomSource.create(), -3.0, 3.0) * shakeStrength)
            }
         }
      }
   }

   @JvmStatic
   public fun handleReloadShake(boneRotX: Double, boneRotY: Double, boneRotZ: Double) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         if (!var10000.isSpectator()) {
            val shakeStrength: Float = (DisplayConfig.WEAPON_SCREEN_SHAKE.get() as java.lang.Number).intValue() / 100.0F
            if (!(shakeStrength <= 0.0F)) {
               cameraRot[0] = -boneRotX * shakeStrength
               cameraRot[1] = -boneRotY * shakeStrength
               cameraRot[2] = -boneRotZ * shakeStrength
            }
         }
      }
   }

   private fun handlePlayerCamera(event: ComputeCameraAngles) {
      val yaw: Float = event.getYaw()
      val pitch: Float = event.getPitch()
      val roll: Float = event.getRoll()
      val times: Float = RangesKt.coerceAtMost(this.getDelta(), 0.8F)
      val player: LocalPlayer = localPlayer
      if (GLFW.glfwGetKey(mc.getWindow().getWindow(), 262) == 1) {
         cameraLocation = RangesKt.coerceIn(cameraLocation - 0.05 * (double)this.getDelta(), -0.6, 0.6)
      }

      if (GLFW.glfwGetKey(mc.getWindow().getWindow(), 263) == 1) {
         cameraLocation = RangesKt.coerceIn(cameraLocation + 0.05 * (double)this.getDelta(), -0.6, 0.6)
      }

      if (player != null) {
         val lookingEntity: Entity = SeekTool.seekEntity(player as Entity, 520.0, 5.0)
         lookDistance = Mth.lerp(
            0.2 * (double)times,
            lookDistance,
            if (lookingEntity != null)
               (double)RangesKt.coerceAtLeast(player.distanceTo(lookingEntity), 0.01F)
               else
               RangesKt.coerceAtLeast(
                  player.position()
                     .distanceTo(
                        Vec3.atLowerCornerOf(
                           player.level()
                              .clip(
                                 ClipContext(
                                    player.getEyePosition(),
                                    player.getEyePosition().add(player.getLookAngle().scale(520.0)),
                                    Block.OUTLINE,
                                    Fluid.NONE,
                                    player as Entity
                                 )
                              )
                              .getBlockPos() as Vec3i
                        )
                     ),
                  0.01
               )
         )
         val angle: Double = if (lookDistance != 0.0 && cameraLocation != 0.0)
            Math.atan(Math.abs(cameraLocation) / (lookDistance + 2.9)) * (180.0F / (float)Math.PI)
            else
            0.0
            var r: Int = 1
         if (mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            r = 0
         }

         event.setPitch((float)((double)pitch + cameraRot[0] + (if (DisplayConfig.CAMERA_ROTATE.get()) 0.2 else 0.0) * turnRot[0] + (double)3 * velocityY))
         if (mc.options.getCameraType() === CameraType.THIRD_PERSON_BACK) {
            event.setYaw((float)((double)yaw + cameraRot[1] + (if (DisplayConfig.CAMERA_ROTATE.get()) 0.8 else 0.0) * turnRot[1] * (double)r - angle * zoomPos))
         } else {
            event.setYaw((float)((double)yaw + cameraRot[1] + (if (DisplayConfig.CAMERA_ROTATE.get()) 0.8 else 0.0) * turnRot[1]))
         }

         cameraRoll = (float)(roll + cameraRot[2] + (if (DisplayConfig.CAMERA_ROTATE.get()) 0.35 else 0.0) * turnRot[2])
      }
   }

   private fun handleBowPullAnimation(entity: LivingEntity, stack: ItemStack) {
      val times: Float = 4 * RangesKt.coerceAtMost(this.getDelta(), 0.8F)
      if (holdingFireKey
         && GunData.Companion.from$default(GunData.Companion, stack, null, 2, null).hasEnoughAmmoToShoot(entity as Entity)
         && !bowPull
         && stack.is(ModItems.BOCEK.get() as Item)) {
         entity.playSound(ModSounds.BOCEK_PULL_1P.get() as SoundEvent, 1.0F, 1.0F)
         bowPull = true
      }

      if (bowPull) {
         bowPullTimer = RangesKt.coerceAtMost(bowPullTimer + 0.024 * (double)times, 1.4)
         bowPower = RangesKt.coerceAtMost(bowPower + 0.018 * (double)times, 1.0)
      } else {
         bowPullTimer = RangesKt.coerceAtLeast(bowPullTimer - 0.021 * (double)times, 0.0)
         bowPower = RangesKt.coerceAtLeast(bowPower - 0.04 * (double)times, 0.0)
      }

      bowPullPos = 0.5 * Math.cos(Math.PI * Math.pow(Math.pow(RangesKt.coerceIn(bowPullTimer, 0.0, 1.0), (double)2) - (double)1, (double)2)) + 0.5
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun captureFov(event: ComputeFov) {
      if (event.usedConfiguredFov()) {
         fov = event.getFOV()
      }
   }

   @SubscribeEvent
   public fun onFovUpdate(event: ComputeFov) {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         val times: Float = RangesKt.coerceAtMost(this.getDelta(), 1.6F)
         val vehicle: Entity = var10000.getVehicle()
         if (vehicle is VehicleEntity && (vehicle as VehicleEntity).banHand(var10000 as LivingEntity) && zoomVehicle) {
            event.setFOV(event.getFOV() / (vehicle as VehicleEntity).getDefaultZoom(var10000 as Entity))
            currentFov = event.getFOV()
         } else {
            val stack: ItemStack = var10000.getMainHandItem()
            artilleryIndicatorZoom = Mth.lerp(
               0.3 * (double)times,
               artilleryIndicatorZoom,
               if (var10000.isUsingItem()
                     && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)
                     && mc.options.getCameraType() === CameraType.FIRST_PERSON)
                  4.0 + artilleryIndicatorCustomZoom
                  else
                  1.0
            )
            event.setFOV(event.getFOV() / artilleryIndicatorZoom)
            if (stack.getItem() is GunItem) {
               if (!event.usedConfiguredFov()) {
                  lastX = var10000.getXRot()
                  lastY = var10000.getYRot()
                  return
               }

               val p: Double = if (stack.is(ModItems.BOCEK.get() as Item)) bowPullPos * zoomTime else zoomPos
               val var20: GunData.Companion = GunData.Companion
               val data: GunData = GunData.Companion.from$default(var20, stack, null, 2, null)
               customZoom = Mth.lerp(0.6 * (double)times, customZoom, data.zoom() + (if (breath) 0.75 else 0.0))
               if (mc.options.getCameraType().isFirstPerson()) {
                  event.setFOV(event.getFOV() / ((double)1 + p * (customZoom - (double)1)))
               } else if (mc.options.getCameraType() === CameraType.THIRD_PERSON_BACK) {
                  event.setFOV(event.getFOV() / ((double)1 + p * 0.01))
               }

               currentFov = event.getFOV()
               if (!zoom || notInGame || !(drawTime < 0.01) || isEditing) {
                  lockedEntity = null
               } else if (var10000.isShiftKeyDown()) {
                  lockedEntity = null
               } else {
                  val intelligentChipLevel: Short = data.perk.getLevel(ModPerks.INSTANCE.INTELLIGENT_CHIP)
                  val seekRange: Double = 32.0 + 8.0 * (intelligentChipLevel - 1)
                  if (intelligentChipLevel > 0) {
                     run label144@{
                        if (lockedEntity != null) {
                           val var21: Entity = lockedEntity
                           if (var21.isAlive()) {
                              return@label144
                           }
                        }

                        run label143@{
                           val var22: Perks = data.perk
                           var var10001: Any = ModPerks.INSTANCE.PHASE_PENETRATING_BULLET.get()
                           if (!var22.has(var10001 as Perk)) {
                              val var23: Perks = data.perk
                              var10001 = ModPerks.INSTANCE.BEAST_BULLET.get()
                              if (!var23.has(var10001 as Perk)) {
                                 var24 = SeekTool.seekLivingEntity(var10000 as Entity, seekRange, (double)16 / customZoom)
                                 return@label143
                              }
                           }

                           var24 = SeekTool.seekEntityThroughWall(var10000 as Entity, seekRange, (double)16 / customZoom)
                        }

                        lockedEntity = var24
                     }

                     if (lockedEntity != null) {
                        val var25: Entity = lockedEntity
                        if (var25.isAlive()) {
                           val var26: Entity = lockedEntity
                           val targetVec: Vec3 = var26.getEyePosition((float)event.getPartialTick())
                           val playerVec: Vec3 = var10000.getEyePosition((float)event.getPartialTick())
                           val hasGravity: Boolean = data.perk.getLevel(ModPerks.INSTANCE.MICRO_MISSILE) <= 0
                           val velocity: Double = if (stack.is(ModItems.BOCEK.get() as Item)) zoomTime * 24 else data.get(GunProp.VELOCITY).doubleValue()
                           val var10002: Entity = lockedEntity
                           val var29: Vec3 = var10002.getDeltaMovement().scale(0.5)
                           this.look(
                              var10000 as Player,
                              RangeTool.calculateFiringSolution(
                                 playerVec, targetVec, var29, velocity, if (hasGravity) data.get(GunProp.GRAVITY).doubleValue() else 0.0
                              )
                           )
                           val var28: Entity = lockedEntity
                           if (var10000.distanceTo(var28) > seekRange) {
                              lockedEntity = null
                           }
                        }
                     }
                  }
               }

               lastX = var10000.getXRot()
               lastY = var10000.getYRot()
            }

            if (stack.is(ModItems.MONITOR.get() as Item)) {
               if (MinecraftUtil.getOrCreateTag(stack).getBoolean("Using") && MinecraftUtil.getOrCreateTag(stack).getBoolean("Linked")) {
                  droneFovLerp = Mth.lerp(0.1 * (double)this.getDelta(), droneFovLerp, droneFov)
                  event.setFOV(event.getFOV() / droneFovLerp)
                  currentFov = event.getFOV()
               }
            }
         }
      }
   }

   public fun look(player: Player, target: Vec3) {
      val d0: Double = target.x
      val d1: Double = target.y
      val d2: Double = target.z
      val d3: Double = Math.sqrt(target.x * target.x + target.z * target.z)
      val fromX: Float = lastX
      val fromY: Float = Mth.wrapDegrees(lastY)
      val toX: Float = (float)Mth.wrapDegrees(-(Mth.atan2(d1, d3) * 180.0F / (float)Math.PI))
      val finalY: Float = Mth.wrapDegrees(
         fromY + Mth.wrapDegrees((float)Mth.wrapDegrees(Mth.atan2(d2, d0) * 180.0F / (float)Math.PI - (double)90.0F) - fromY) * 0.2F
      )
      player.setXRot(Mth.wrapDegrees(Mth.lerp(0.2F, fromX, toX)))
      player.setYRot(Mth.wrapDegrees(finalY))
   }

   @SubscribeEvent
   public fun setPlayerInvisible(event: net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre) {
      val otherPlayer: Player = event.getEntity()
      val vehicle: Entity = otherPlayer.getVehicle()
      if (vehicle is VehicleEntity && (vehicle as VehicleEntity).hidePassenger(otherPlayer as Entity)) {
         event.setCanceled(true)
      }
   }

   @SubscribeEvent
   public fun handleRenderCrossHair(event: net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre) {
      if (event.getName() == VanillaGuiLayers.CROSSHAIR) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            if (MiscConfig.HIDE_COMBAT_HUD.get() as java.lang.Boolean) {
               if (var10000.getMainHandItem().getItem() is GunItem) {
                  event.setCanceled(true)
                  return
               }

               val vehicle: Entity = var10000.getVehicle()
               if (vehicle is VehicleEntity && (vehicle as VehicleEntity).hasWeapon((vehicle as VehicleEntity).getSeatIndex(var10000 as Entity))) {
                  event.setCanceled(true)
                  return
               }
            }

            if (mc.options.getCameraType().isFirstPerson()) {
               if (var10000.isUsingItem() && var10000.getUseItem().is(ModItems.ARTILLERY_INDICATOR.get() as Item)) {
                  event.setCanceled(true)
               }

               val var5: ItemStack = var10000.getMainHandItem()
               if (var5.getItem() is GunItem) {
                  event.setCanceled(true)
               }

               val var6: Entity = var10000.getVehicle()
               if (var6 is VehicleEntity && (var6 as VehicleEntity).hasWeapon((var6 as VehicleEntity).getSeatIndex(var10000 as Entity))) {
                  event.setCanceled(true)
               }

               if (var6 is VehicleEntity && (var6 as VehicleEntity).banHand(var10000 as LivingEntity)) {
                  event.setCanceled(true)
               }

               if (var5.is(ModItems.MONITOR.get() as Item)) {
                  if (MinecraftUtil.getOrCreateTag(var5).getBoolean("Using") && MinecraftUtil.getOrCreateTag(var5).getBoolean("Linked")) {
                     event.setCanceled(true)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public fun handleAvoidRenderingHotbar(event: net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre) {
      if (event.getName() == VanillaGuiLayers.HOTBAR) {
         val var10000: LocalPlayer = localPlayer
         if (var10000 != null) {
            val vehicle: Entity = var10000.getVehicle()
            if (vehicle is VehicleEntity && (vehicle as VehicleEntity).banHand(var10000 as LivingEntity)) {
               event.setCanceled(true)
            }
         }
      }
   }

   public fun resetGunStatus() {
      drawTime = 1.0

      repeat(4) { i ->
         shellIndexTime[i] = 0.0
      }

      clientTimer.stop()
      zoom = false
      holdingFireKeyTicks = 0
      holdingFireKeyTicks0 = 0.0F
      ClickEventHandler.switchZoom = false
      burstFireAmount = 0
      bowPullTimer = 0.0
      bowPower = 0.0
      noSprintTicks = 10.0F
      seekingTime = 0
      lockOn = false
      lockingEntity = null
      seekingEntity = null
      lockingPos = null
      isEditing = false
      zoomTime = 0.0
   }

   public fun resetLungeMineStatus() {
      lungeDraw = 30
      lungeSprint = 0
      lungeAttack = 0
      usingLunge = false
   }

   private fun handleWeaponDraw(entity: LivingEntity) {
      val times: Float = this.getDelta()
      val stack: ItemStack = entity.getMainHandItem()
      val var10000: GunData.Companion = GunData.Companion
      drawTime = RangesKt.coerceAtLeast(
         drawTime
            - RangesKt.coerceAtLeast(
               0.2
                  * ((double)20 / (GunData.Companion.from$default(var10000, stack, null, 2, null).get(GunProp.WEIGHT).doubleValue() + (double)5))
                  * (double)times
                  * drawTime,
               8.0E-4
            ),
         0.0
      )
   }

   @JvmStatic
   public fun handleShells(x: Float, y: Float, vararg shells: GeoBone) {
      var var3: Int = 0

      for (var4 in shells.length..var3) {
         val element: GeoBone = shells[var3]
         if (var3 >= 5) {
            break
         }

         element.setPosX((float)((double)(-x) * shellIndexTime[var3] * (((double)150 - shellIndexTime[var3]) / (double)150)))
         element.setPosY((float)((double)y * randomShell[0] * shellIndexTime[var3] - 0.025 * Math.pow(shellIndexTime[var3], (double)2)))
         element.setRotX((float)(randomShell[1] * shellIndexTime[var3]))
         element.setRotY((float)(randomShell[2] * shellIndexTime[var3]))
      }
   }

   public fun aimAtVillager(player: Player) {
      if (aimVillagerCountdown <= 0) {
         if (zoom) {
            val var4: Entity = OverlayTraceHandler.playerReachEntity
            val var10000: AbstractVillager = OverlayTraceHandler.playerReachEntity as? AbstractVillager
            if ((OverlayTraceHandler.playerReachEntity as? AbstractVillager) == null) {
               return
            }

            val entity: AbstractVillager = var10000

            for (e in SeekTool.seekLivingEntities(var10000 as Entity, 16.0, 120.0)) {
               if (e == player) {
                  MinecraftUtil.sendPacketToServer(AimVillagerMessage(entity.getId()))
                  aimVillagerCountdown = 80
               }
            }
         }
      }
   }

   @JvmStatic
   public fun canOpenEditScreen(stack: ItemStack, hand: InteractionHand?): Boolean {
      return burstFireAmount == 0 && stack.getItem() is GunItem && hand === InteractionHand.MAIN_HAND
   }

   @JvmStatic
   public fun onOpenEditScreen() {
      val var10000: LocalPlayer = localPlayer
      if (var10000 != null) {
         isEditing = true
         holdingFireKey = false
         var10000.playSound(ModSounds.EDIT_MODE.get() as SoundEvent, 1.0F, 1.0F)
      }
   }

   @JvmStatic
   public fun onCloseEditScreen() {
      isEditing = false
   }

   @JvmStatic
   public fun editModelShake() {
      velocityY = 0.2
   }

   @JvmStatic
   public fun stopSoundEvent(location: ResourceLocation, source: SoundSource) {
      mc.getSoundManager().stop(location, source)
   }

   @JvmStatic
   public fun stopVehicleSeekSound(player: Player?) {
      if (player != null) {
         val vehicle: Entity = player.getVehicle()
         if (vehicle is VehicleEntity) {
            val var10000: GunData = (vehicle as VehicleEntity).getGunData(player as Entity)
            if (var10000 == null) {
               return
            }

            val location: ResourceLocation = (var10000.get(GunProp.SOUND_INFO) as SoundInfo).locking.getLocation()
            stopSoundEvent(location, SoundSource.PLAYERS)
         }
      }
   }

   @JvmStatic
   public fun stopWeaponSeekSound(player: Player?) {
      if (player != null) {
         val stack: ItemStack = player.getMainHandItem()
         if (stack.getItem() is GunItem) {
            val var10000: GunData.Companion = GunData.Companion
            val location: ResourceLocation = (GunData.Companion.from$default(var10000, stack, null, 2, null).get(GunProp.SOUND_INFO) as SoundInfo).locking
               .getLocation()
               stopSoundEvent(location, SoundSource.PLAYERS)
         }
      }
   }

   @JvmStatic
   public fun stopVehicleReloadSound(player: Player?) {
      if (player != null) {
         val vehicle: Entity = player.getVehicle()
         if (vehicle is VehicleEntity) {
            val var10000: GunData = (vehicle as VehicleEntity).getGunData(player as Entity)
            if (var10000 == null) {
               return
            }

            val location: ResourceLocation = var10000.get(GunProp.SOUND_INFO).vehicleReload.getLocation()
            stopSoundEvent(location, SoundSource.PLAYERS)
         }
      }
   }

   @SubscribeEvent
   public fun onRenderNameTag(event: RenderNameTagEvent) {
      val var4: Entity = event.getEntity()
      val var10000: Player = var4 as? Player
      if ((var4 as? Player) != null) {
         val var5: LocalPlayer = localPlayer
         if (var5 != null) {
            if (!(var5 == var10000)) {
               if (var5.getVehicle() is VehicleEntity) {
                  if (var5.isPassengerOfSameVehicle(var10000 as Entity)) {
                     event.setCanRender(TriState.FALSE)
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun onPlayerLoggedIn(event: PlayerLoggedInEvent) {
      if (DisplayConfig.ENABLE_VERSION_CHECK_WARNING.get() as java.lang.Boolean) {
         val var10000: Player = event.getEntity()
         if (var10000 != null) {
            if (ModVersionEventHandler.currentVersion != null && ModVersionEventHandler.previousVersion != null) {
               var10000.displayClientMessage(
                  Component.translatable(
                        "tips.superbwarfare.vehicle_reset_kit_1",
                        arrayOf(
                           Component.literal("${ModVersionEventHandler.previousVersion}").withStyle(ChatFormatting.YELLOW),
                           Component.literal("${ModVersionEventHandler.currentVersion}").withStyle(ChatFormatting.YELLOW)
                        )
                     )
                     .withStyle(ChatFormatting.RED) as Component,
                  false
               )
               var10000.displayClientMessage(
                  Component.translatable(
                     "tips.superbwarfare.vehicle_reset_kit_2",
                     arrayOf(
                        Component.literal("[")
                           .append((ModItems.VEHICLE_RESET_KIT.get() as VehicleResetKitItem).getDefaultInstance().getHoverName())
                           .append("]")
                           .withStyle(ChatFormatting.GREEN)
                     )
                  ) as Component,
                  false
               )
               var10000.displayClientMessage(
                  Component.translatable("tips.superbwarfare.vehicle_reset_kit_3").withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.UNDERLINE) as Component,
                  false
               )
            }
         }
      }
   }

   @SubscribeEvent
   public fun onFogColor(event: ComputeFogColor) {
      if (activeThermalImaging) {
         event.setRed(0.1F)
         event.setGreen(0.1F)
         event.setBlue(0.1F)
      }
   }

   @SubscribeEvent
   public fun onClientVehicleFire(event: ClientVehicleFireEvent) {
      val shooter: Entity = event.shooter
      val vehicle: VehicleEntity = event.vehicle
      val index: Int = event.index
      VehicleLightingHandler.onVehicleFire(event)
      val var10000: VehicleAnimationInstance = vehicle.getAnimationInstance()
      if (var10000 != null) {
         var var7: java.lang.String = event.weaponName
         if (var7 == null) {
            var7 = vehicle.getGunName(vehicle.getSeatIndex(shooter))
            if (var7 == null) {
               return
            }
         }

         var10000.fire(FormatToolKt.camelToSnake(var7), index)
      }
   }

   @JvmStatic
   fun {
      var var10000: Vec3 = Vec3.ZERO
      bombHitPosO = var10000
      var10000 = Vec3.ZERO
      bombHitPos = var10000
   }
}

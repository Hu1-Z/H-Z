package com.atsuishio.superbwarfare.client.model.entity

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.event.ClientEventHandler
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.tools.RenderDistanceHelper
import com.atsuishio.superbwarfare.tools.ResourceOnceLogger
import java.util.ArrayList
import java.util.regex.Matcher
import java.util.regex.Pattern
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.client.Minecraft
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.Mth
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import org.apache.logging.log4j.Logger
import oshi.util.tuples.Pair
import software.bernie.geckolib.animatable.GeoAnimatable
import software.bernie.geckolib.animation.AnimationState
import software.bernie.geckolib.cache.object.GeoBone
import software.bernie.geckolib.model.GeoModel

/** @deprecated */
@Deprecated(message = "Geckolib will be removed since 0.8.10", replaceWith = @ReplaceWith(expression = "BedrockVehicleModel", imports = []))
@SourceDebugExtension(["SMAP\nVehicleModel.kt\nKotlin\n*S Kotlin\n*F\n+ 1 VehicleModel.kt\ncom/atsuishio/superbwarfare/client/model/entity/VehicleModel\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,358:1\n1869#2,2:359\n1869#2,2:361\n*S KotlinDebug\n*F\n+ 1 VehicleModel.kt\ncom/atsuishio/superbwarfare/client/model/entity/VehicleModel\n*L\n288#1:359,2\n326#1:361,2\n*E\n"])
public open class VehicleModel<T extends VehicleEntity & GeoAnimatable> : GeoModel<T> {
   protected final var pitch: Float
      internal set

   protected final var yaw: Float
      internal set

   protected final var roll: Float
      internal set

   protected final var leftWheelRot: Float
      internal set

   protected final var rightWheelRot: Float
      internal set

   protected final var leftTrack: Float
      internal set

   protected final var rightTrack: Float
      internal set

   protected final var turretYRot: Float
      internal set

   protected final var turretXRot: Float
      internal set

   protected final var turretYaw: Float
      internal set

   protected final var recoilShake: Float
      internal set

   protected final var hideForTurretControllerWhileZooming: Boolean
      internal set

   protected final var hideForPassengerWeaponStationControllerWhileZooming: Boolean
      internal set

   private final val LOGGER: ResourceOnceLogger = ResourceOnceLogger()

   protected final var modelCache: ResourceLocation?
      internal set

   protected final var textureCache: ResourceLocation?
      internal set

   protected final var init: Boolean
      internal set

   protected final val TRANSFORMS: MutableList<Pair<String, com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext<Any>>> =
      ArrayList() as java.util.List

   public open fun getAnimationResource(vehicle: Any): ResourceLocation? {
      return Companion.getDefault((T)vehicle).getModel().animation
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun getModelResource(vehicle: Any): ResourceLocation? {
      if (RenderDistanceHelper.isInGui()) {
         return Companion.getDefault((T)vehicle).getModel().model
      } else {
         val lodModel: ResourceLocation = Companion.getDefault((T)vehicle).getModel().getLODModel(this.getLODLevel((T)vehicle))
         if (lodModel == null) {
            if (this.modelCache != null) {
               return this.modelCache
            } else {
               this.LOGGER.log(vehicle, { logger: Logger ->
                  logger.error("failed to load model for {}!", `$vehicle`)
               })
               val loc: ResourceLocation = Mod.Companion.loc("geo/${EntityType.getKey(vehicle.getType()).getPath()}.geo.json")
               this.modelCache = loc
               return loc
            }
         } else {
            this.modelCache = lodModel
            return lodModel
         }
      }
   }

   public fun getPreciseModelResource(vehicle: Any): ResourceLocation? {
      return Companion.getDefault((T)vehicle).getModel().model
   }

   @Deprecated(message = "Deprecated in Java")
   public open fun getTextureResource(vehicle: Any): ResourceLocation? {
      if (RenderDistanceHelper.isInGui()) {
         return Companion.getDefault((T)vehicle).getModel().texture
      } else {
         val lodTexture: ResourceLocation = Companion.getDefault((T)vehicle).getModel().getLODTexture(this.getLODLevel((T)vehicle))
         if (lodTexture == null) {
            if (this.textureCache != null) {
               return this.textureCache
            } else {
               this.LOGGER.log(vehicle, { logger: Logger ->
                  logger.error("failed to load texture for {}!", `$vehicle`)
               })
               val loc: ResourceLocation = Mod.Companion.loc("textures/entity/${EntityType.getKey(vehicle.getType()).getPath()}.png")
               this.textureCache = loc
               return loc
            }
         } else {
            this.textureCache = lodTexture
            return lodTexture
         }
      }
   }

   public fun getPreciseTextureResource(vehicle: Any): ResourceLocation? {
      return Companion.getDefault((T)vehicle).getModel().texture
   }

   public fun getLODLevel(vehicle: Any): Int {
      val defaultData: DefaultVehicleResource = Companion.getDefault((T)vehicle)
      if (defaultData.lodDistance != null && !defaultData.lodDistance.list.isEmpty() && defaultData.getModel().hasLOD()) {
         val player: Player = Minecraft.getInstance().player as Player
         if (player != null && !player.isScoping()) {
            val distance: Double = player.position().distanceTo(vehicle.position())
            var i: Int = 0

            for (var8 in defaultData.lodDistance.list.size()..i) {
               if (distance <= defaultData.lodDistance.list.get(i).doubleValue()) {
                  return i
               }
            }

            return Integer.MAX_VALUE
         } else {
            return 0
         }
      } else {
         return 0
      }
   }

   public open fun collectTransform(boneName: String): com.atsuishio.superbwarfare.client.model.entity.VehicleModel.TransformContext<Any>? {
      if (boneName == "root" && this.hideForTurretControllerWhileZooming()) {
         return { bone: GeoBone, var2: VehicleEntity, var3: AnimationState ->
            bone.setHidden(`this$0`.hideForTurretControllerWhileZooming)
         }
      } else if (boneName == "passengerWeaponStation" && this.hideForTurretControllerWhileZooming()) {
         return { bone: GeoBone, var2: VehicleEntity, var3: AnimationState ->
            bone.setHidden(`this$0`.hideForPassengerWeaponStationControllerWhileZooming)
         }
      } else if (boneName == "laser") {
         return { bone: GeoBone, vehicle: VehicleEntity, state: AnimationState ->
            bone.setScaleZ((float)10 * vehicle.laserLength)
            val scale: Float = RangesKt.coerceAtMost(Mth.lerp(state.getPartialTick(), vehicle.laserScaleO, vehicle.laserScale), 1.2F)
            bone.setScaleX(scale)
            bone.setScaleY(scale)
         }
      } else {
         when (boneName.hashCode()) {
            -1737151343 -> {
               if (boneName.equals("passengerWeaponStationYaw")) {
                  return { bone: GeoBone, vehicle: VehicleEntity, state: AnimationState ->
                     bone.setRotY(
                        Mth.lerp(state.getPartialTick(), vehicle.gunYRotO, vehicle.gunYRot) * (float) (Math.PI / 180.0)
                           - `this$0`.turretYRot * (float) (Math.PI / 180.0)
                     )
                  }
               }
            }
            -1396219994 -> {
               if (boneName.equals("barrel")) {
                  return { bone: GeoBone, vehicle: VehicleEntity, var3: AnimationState ->
                     bone.setRotX(Mth.clamp(-`this$0`.turretXRot, vehicle.turretMinPitch, vehicle.turretMaxPitch) * (float) (Math.PI / 180.0))
                     val barrelLaser: GeoBone = `this$0`.getAnimationProcessor().getBone("barrelLaser")
                     if (barrelLaser != null) {
                        barrelLaser.setRotX(bone.getRotX())
                     }
                  }
               }
            }
            -862424848 -> {
               if (boneName.equals("turret")) {
                  return { bone: GeoBone, vehicle: VehicleEntity, var3: AnimationState ->
                     bone.setRotY(`this$0`.turretYRot * (float) (Math.PI / 180.0))
                     val turretLaser: GeoBone = `this$0`.getAnimationProcessor().getBone("turretLaser")
                     if (turretLaser != null) {
                        turretLaser.setRotY(bone.getRotY())
                     }

                     bone.setHidden(vehicle.isWreck && vehicle.hasTurret() && vehicle.sympatheticDetonated)
                  }
               }
            }
            3016401 -> {
               if (boneName.equals("base")) {
                  return { bone: GeoBone, vehicle: VehicleEntity, var3: AnimationState ->
                     val a: Float = vehicle.yawWhileShoot
                     val r: Float = (Mth.abs(a) - 90.0F) / 90.0F
                     val r2: Float = if (Mth.abs(a) <= 90.0F) a / 90.0F else (if (a < 0.0F) -(180.0F + a) / 90.0F else (180.0F - a) / 90.0F)
                     bone.setPosX(r2 * `this$0`.recoilShake * 0.5F)
                     bone.setPosZ(r * `this$0`.recoilShake * 1.0F)
                     bone.setRotX(r * `this$0`.recoilShake * (float) (Math.PI / 180.0))
                     bone.setRotZ(r2 * `this$0`.recoilShake * (float) (Math.PI / 180.0))
                  }
               }
            }
            1331764450 -> {
               if (boneName.equals("passengerWeaponStationPitch")) {
                  return { bone: GeoBone, vehicle: VehicleEntity, state: AnimationState ->
                     bone.setRotX(
                        Mth.clamp(
                           -Mth.lerp(state.getPartialTick(), vehicle.gunXRotO, vehicle.gunXRot) * (float) (Math.PI / 180.0),
                           vehicle.passengerWeaponMinPitch * (float) (Math.PI / 180.0),
                           vehicle.passengerWeaponMaxPitch * (float) (Math.PI / 180.0)
                        )
                     )
                  }
               }
            }
            else -> {}
         }

         var var10000: Matcher = TRACK_PATTERN.matcher(boneName)
         if (var10000.matches()) {
            val var7: Boolean = var10000.group("type") == "Rot"
            val var8: Boolean = var10000.group("direction") == "L"
            val var10: java.lang.String = var10000.group("id")
            val index: Int = Integer.parseInt(var10)
            if (var7) {
               return if (var8)
                  { bone: GeoBone, vehicle: VehicleEntity, var4: AnimationState ->
                     bone.setRotX(
                        -`this$0`.getBoneRotX(`this$0`.wrap(`this$0`.leftTrack + `this$0`.getTrackDistance() * (float)`$index`, vehicle))
                           * (float) (Math.PI / 180.0)
                     )
                  }
                  else
                  { bone: GeoBone, vehicle: VehicleEntity, var4: AnimationState ->
                     bone.setRotX(
                        -`this$0`.getBoneRotX(`this$0`.wrap(`this$0`.rightTrack + `this$0`.getTrackDistance() * (float)`$index`, vehicle))
                           * (float) (Math.PI / 180.0)
                     )
                  }
               } else {
               return if (var8) { bone: GeoBone, vehicle: VehicleEntity, var4: AnimationState ->
                  val t: Float = `this$0`.wrap(`this$0`.leftTrack + `this$0`.getTrackDistance() * (float)`$index`, vehicle)
                  bone.setPosY(`this$0`.getBoneMoveY(t))
                  bone.setPosZ(`this$0`.getBoneMoveZ(t))
               } else { bone: GeoBone, vehicle: VehicleEntity, var4: AnimationState ->
                  val t2: Float = `this$0`.wrap(`this$0`.rightTrack + `this$0`.getTrackDistance() * (float)`$index`, vehicle)
                  bone.setPosY(`this$0`.getBoneMoveY(t2))
                  bone.setPosZ(`this$0`.getBoneMoveZ(t2))
               }
            }
         } else {
            var10000 = WHEEL_PATTERN.matcher(boneName)
            if (var10000.matches()) {
               val isL: Boolean = var10000.group("direction") == "L"
               return if (StringsKt.endsWith$default(boneName, "Turn", false, 2, null)) { bone: GeoBone, vehicle: VehicleEntity, state: AnimationState ->
                  bone.setRotX(1.5F * (if (`$isL`) `this$0`.leftWheelRot else `this$0`.rightWheelRot))
                  bone.setRotY(Mth.lerp(state.getPartialTick(), vehicle.rudderRotO, vehicle.rudderRot))
               } else { bone: GeoBone, var3: VehicleEntity, var4: AnimationState ->
                  bone.setRotX(1.5F * (if (`$isL`) `this$0`.leftWheelRot else `this$0`.rightWheelRot))
               }
            } else {
               return null
            }
         }
      }
   }

   public open fun setCustomAnimations(vehicle: Any, instanceId: Long, animationState: AnimationState<Any>) {
      if (!this.init) {
         val var10000: java.util.Collection = this.getAnimationProcessor().getRegisteredBones()

         for (`element$iv` in var10000) {
            val var11: java.lang.String = (`element$iv` as GeoBone).getName()

            try {
               val name: VehicleModel.TransformContext = this.collectTransform(var11)
               if (name != null) {
                  this.TRANSFORMS.add(Pair(var11, name))
               }
            } catch (var14: Exception) {
               Mod.LOGGER.error("failed to collect transform for vehicle {} bone {}:", vehicle, var11, var14)
            }
         }

         this.init = true
      }

      val var15: Float = animationState.getPartialTick()
      this.pitch = vehicle.getPitch(var15)
      this.yaw = vehicle.getYaw(var15)
      this.roll = vehicle.getRoll(var15)
      this.leftWheelRot = Mth.lerp(var15, vehicle.leftWheelRotO, vehicle.leftWheelRot)
      this.rightWheelRot = Mth.lerp(var15, vehicle.rightWheelRotO, vehicle.rightWheelRot)
      this.leftTrack = Mth.lerp(var15, vehicle.leftTrackO, vehicle.leftTrack)
      this.rightTrack = Mth.lerp(var15, vehicle.rightTrackO, vehicle.rightTrack)
      this.turretYRot = Mth.lerp(var15, vehicle.turretYRotO, vehicle.turretYRot)
      this.turretXRot = Mth.lerp(var15, vehicle.turretXRotO, vehicle.turretXRot)
      this.turretYaw = vehicle.getTurretYaw(var15)
      this.recoilShake = Mth.lerp(var15, (float)vehicle.recoilShakeO, (float)vehicle.recoilShake)
      this.hideForTurretControllerWhileZooming = ClientEventHandler.zoomVehicle
         && vehicle.getNthEntity(vehicle.turretControllerIndex) === Minecraft.getInstance().player
         this.hideForPassengerWeaponStationControllerWhileZooming = ClientEventHandler.zoomVehicle
         && vehicle.getNthEntity(vehicle.passengerWeaponStationControllerIndex) === Minecraft.getInstance().player

      for (var19 in this.TRANSFORMS) {
         val var20: Pair = var19 as Pair
         val bone: GeoBone = this.getAnimationProcessor().getBone((var19 as Pair).getA() as java.lang.String)
         if (bone != null) {
            (var20.getB() as VehicleModel.TransformContext).transform(bone, (T)vehicle, animationState)
         }
      }
   }

   public open fun hideForTurretControllerWhileZooming(): Boolean {
      return false
   }

   public open fun getBoneRotX(t: Float): Float {
      return t
   }

   public open fun getBoneMoveY(t: Float): Float {
      return t
   }

   public open fun getBoneMoveZ(t: Float): Float {
      return t
   }

   public open fun getTrackDistance(): Float {
      return 2.0F
   }

   protected fun wrap(value: Float, range: Int): Float {
      return (value % range + range) % range
   }

   protected fun wrap(value: Float, vehicle: VehicleEntity): Float {
      return this.wrap(value, this.getDefaultWrapRange(vehicle))
   }

   public fun getDefaultWrapRange(vehicle: VehicleEntity): Int {
      return vehicle.getTrackAnimationLength()
   }

   @JvmStatic
   fun {
      var var10000: Pattern = Pattern.compile("^track(?<type>Mov|Rot)(?<direction>[LR])(?<id>\\d+)$")
      TRACK_PATTERN = var10000
      var10000 = Pattern.compile("^wheel(?<direction>[LR]).*$")
      WHEEL_PATTERN = var10000
   }

   public companion object {
      public final val TRACK_PATTERN: Pattern
      public final val WHEEL_PATTERN: Pattern

      private fun <T> getDefault(vehicle: T): DefaultVehicleResource where T : VehicleEntity, T : GeoAnimatable {
         return VehicleResource.Companion.getDefault(vehicle)
      }
   }

   public fun interface TransformContext<T extends VehicleEntity & GeoAnimatable> {
      public abstract fun transform(bone: GeoBone, vehicle: Any, animationState: AnimationState<Any>) {
      }
   }
}

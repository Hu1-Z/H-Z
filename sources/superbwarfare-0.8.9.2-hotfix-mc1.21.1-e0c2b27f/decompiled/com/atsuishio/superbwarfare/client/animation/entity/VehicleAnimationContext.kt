package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.entity.vehicle.BasicGeoVehicleEntity
import com.atsuishio.superbwarfare.resource.model.VehicleModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation
import com.maydaymemory.mae.basic.Animation
import com.maydaymemory.mae.basic.ArrayPoseBuilder
import com.maydaymemory.mae.basic.BoneTransform
import com.maydaymemory.mae.basic.DummyPose
import com.maydaymemory.mae.basic.Keyframe
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.basic.RotationView
import com.maydaymemory.mae.basic.ZYXRotationView
import com.maydaymemory.mae.blend.EulerAdditiveBlender
import com.maydaymemory.mae.control.runner.AnimationContext
import com.maydaymemory.mae.control.runner.AnimationRunner
import com.maydaymemory.mae.control.runner.IAnimationContext
import com.maydaymemory.mae.control.runner.StopState
import java.util.ArrayList
import java.util.HashMap
import java.util.LinkedHashMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity
import org.joml.Vector3f
import org.joml.Vector3fc

public class VehicleAnimationContext<T extends Entity & BasicGeoVehicleEntity>(entity: Any, location: ResourceLocation) {
   public final val entity: Any
   public final val animations: HashMap<String, BedrockAnimation>

   public final var partialTick: Float
      internal set

   private final val weaponRunners: LinkedHashMap<String, AnimationRunner>
   private final val weaponIndices: HashMap<String, Int>
   private final val fadeMap: HashMap<String, com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext.FadeInfo>

   init {
      this.entity = (T)entity
      this.animations = HashMap<>()
      this.weaponRunners = LinkedHashMap<>()
      this.weaponIndices = HashMap<>()
      this.fadeMap = HashMap<>()
      val ani: java.util.List = VehicleModelReloadListener.INSTANCE.getAnimation(location)
      if (ani != null) {
         for (entry in ani) {
            this.animations.put(entry.getName(), entry)
         }
      }

      this.startIdleAnimations()
   }

   private fun startIdleAnimations() {
      for (var2 in this.animations.entrySet()) {
         val name: java.lang.String = var2.getKey() as java.lang.String
         val namex: BedrockAnimation = var2.getValue() as BedrockAnimation
         if (StringsKt.startsWith$default(name, "animation.", false, 2, null) && StringsKt.endsWith$default(name, ".idle", false, 2, null)) {
            val animation: java.lang.String = StringsKt.removeSuffix(StringsKt.removePrefix(name, "animation."), ".idle")
            val match: AnimationRunner = AnimationRunner(namex as Animation, AnimationContext(namex.getSpecifiedEndTimeS()) as IAnimationContext)
            match.setState(AnimationPlayType.LOOP.state())
            this.weaponRunners.put(animation, match)
         }
      }

      val var12: Regex = Regex("^animation\\.(.+)\\.idle\\.(\\d+)$")

      for (var14 in this.animations.entrySet()) {
         val var15: java.lang.String = var14.getKey() as java.lang.String
         val var16: BedrockAnimation = var14.getValue() as BedrockAnimation
         val var10000: MatchResult = var12.matchEntire(var15)
         if (var10000 != null) {
            val weaponName: java.lang.String = var10000.getGroupValues().get(1) as java.lang.String
            val index: Int = Integer.parseInt(var10000.getGroupValues().get(2) as java.lang.String)
            val key: java.lang.String = "$weaponName#$index"
            val runner: AnimationRunner = AnimationRunner(var16 as Animation, AnimationContext(var16.getSpecifiedEndTimeS()) as IAnimationContext)
            runner.setState(AnimationPlayType.LOOP.state())
            this.weaponRunners.put(key, runner)
            this.weaponIndices.put(key, index)
         }
      }
   }

   public fun fire(weaponName: String, index: Int) {
      val var8: java.lang.String
      val var9: java.lang.String
      if (index == 0) {
         var9 = "animation.$weaponName.fire"
         var8 = weaponName
      } else {
         var8 = "$weaponName#$index"
         val fireAnimation: java.lang.String = "animation.$weaponName.fire.$index"
         if (!this.animations.containsKey("animation.$weaponName.fire.$index")) {
            return
         }

         var9 = fireAnimation
      }

      val var10000: BedrockAnimation = this.animations.get(var9)
      if (var10000 != null) {
         val runner: AnimationRunner = AnimationRunner(var10000 as Animation, AnimationContext(var10000.getSpecifiedEndTimeS()) as IAnimationContext)
         runner.setState(AnimationPlayType.PLAY_ONCE_STOP.state())
         this.weaponRunners.put(var8, runner)
         this.weaponIndices.put(var8, index)
      }
   }

   public fun playAnimation(animationName: String?, type: AnimationPlayType, fadeInTicks: Int = 0) {
      val var10000: BedrockAnimation = this.animations.get(animationName)
      if (var10000 != null) {
         val runner: AnimationRunner = AnimationRunner(var10000 as Animation, AnimationContext(var10000.getSpecifiedEndTimeS()) as IAnimationContext)
         runner.setState(type.state())
         val animKey: java.lang.String = StringsKt.removePrefix(animationName, "animation.")
         this.fadeMap.remove(animKey)
         this.weaponRunners.put(animKey, runner)
         if (fadeInTicks > 0) {
            this.fadeMap.put(animKey, VehicleAnimationContext.FadeInfo(animKey, true, fadeInTicks, 0, 8, null))
         }
      }
   }

   public fun stopAnimation(animationName: String, fadeOutTicks: Int = 0) {
      val animKey: java.lang.String = StringsKt.removePrefix(animationName, "animation.")
      if (fadeOutTicks > 0 && this.weaponRunners.containsKey(animKey)) {
         this.fadeMap.put(animKey, VehicleAnimationContext.FadeInfo(animKey, false, fadeOutTicks, 0, 8, null))
      } else {
         this.weaponRunners.remove(animKey)
         this.weaponIndices.remove(animKey)
         this.fadeMap.remove(animKey)
      }
   }

   private fun extractWeaponName(animationName: String?): String? {
      if (animationName == null) {
         return null
      } else {
         val name: java.lang.String = StringsKt.removePrefix(animationName, "animation.")
         val dotIndex: Int = StringsKt.lastIndexOf$default(name, '.', 0, false, 6, null)
         if (dotIndex <= 0) {
            return null
         } else {
            val var10000: java.lang.String = name.substring(0, dotIndex)
            return var10000
         }
      }
   }

   public fun tick() {
      val completedFades: java.util.List = ArrayList()

      for (toRemove in this.fadeMap.entrySet()) {
         val fade: java.lang.String = toRemove.getKey() as java.lang.String
         val runner: VehicleAnimationContext.FadeInfo = toRemove.getValue() as VehicleAnimationContext.FadeInfo
         runner.elapsed = runner.elapsed + 1
         if (runner.isDone()) {
            completedFades.add(fade)
         }
      }

      for (var13 in completedFades) {
         val var10000: VehicleAnimationContext.FadeInfo = this.fadeMap.remove(var13)
         if (var10000 != null && !var10000.isFadingIn) {
            val var20: Int = this.weaponIndices.get(var13)
            this.weaponRunners.remove(var13)
            this.weaponIndices.remove(var13)
            val var25: java.lang.String = StringsKt.substringBeforeLast$default(var13, '#', null, 2, null)
            if (if (var20 != null && var20 > 0)
               this.animations.containsKey("animation.$var25.idle.$var20") || this.animations.containsKey("animation.$var25.idle")
               else
               this.animations.containsKey("animation.$var25.idle")) {
               this.startIdle(var13)
            }
         }
      }

      val var12: java.util.List = ArrayList()
      val var14: java.util.List = ArrayList()

      for (var21 in this.weaponRunners.entrySet()) {
         val var26: java.lang.String = var21.getKey() as java.lang.String
         val var28: AnimationRunner = var21.getValue() as AnimationRunner
         val var29: VehicleAnimationContext.FadeInfo = this.fadeMap.get(var26)
         if (var29 == null || var29.isFadingIn) {
            var28.tick()
            if (var28.getState() is StopState) {
               val index: Int = this.weaponIndices.get(var26)
               val base: java.lang.String = StringsKt.substringBeforeLast$default(var26, '#', null, 2, null)
               if (if (index != null && index > 0)
                  this.animations.containsKey("animation.$base.idle.$index") || this.animations.containsKey("animation.$base.idle")
                  else
                  this.animations.containsKey("animation.$base.idle")) {
                  var12.add(var26)
               } else {
                  var14.add(var26)
               }
            }
         }
      }

      for (var22 in var12) {
         this.startIdle(var22)
      }

      for (var23 in var14) {
         this.weaponRunners.remove(var23)
      }

      for (var30 in this.weaponRunners.values()) {
         val var27: java.lang.Iterable = (var30 as AnimationRunner).clip("sound_effects")
         if (var27 != null) {
            this.processSounds(var27)
         }
      }
   }

   private fun startIdle(weaponName: String) {
      val index: Int = this.weaponIndices.get(weaponName)
      val var6: java.lang.String
      if (index != null && index > 0) {
         val var7: java.lang.String = StringsKt.substringBeforeLast$default(weaponName, '#', null, 2, null)
         var6 = if (this.animations.containsKey("animation.$var7.idle.$index")) "animation.$var7.idle.$index" else "animation.$var7.idle"
      } else {
         var6 = "animation.${StringsKt.substringBeforeLast$default(weaponName, '#', null, 2, null)}.idle"
      }

      val var10000: BedrockAnimation = this.animations.get(var6)
      if (var10000 != null) {
         val var9: AnimationRunner = AnimationRunner(var10000 as Animation, AnimationContext(var10000.getSpecifiedEndTimeS()) as IAnimationContext)
         var9.setState(AnimationPlayType.LOOP.state())
         this.weaponRunners.put(weaponName, var9)
      }
   }

   private fun processSounds(sounds: Iterable<Keyframe<ResourceLocation>>) {
      for (keyframe in sounds) {
         this.entity
            .level()
            .playSound(
               null,
               this.entity.getX(),
               this.entity.getY(),
               this.entity.getZ(),
               SoundEvent.createVariableRangeEvent(keyframe.getValue() as ResourceLocation),
               this.entity.getSoundSource(),
               1.0F,
               1.0F
            )
         }
   }

   public fun getPose(): Pose {
      if (this.weaponRunners.isEmpty()) {
         val var11: DummyPose = DummyPose.INSTANCE
         return var11 as Pose
      } else {
         val var10000: DummyPose = DummyPose.INSTANCE
         var result: Pose = var10000 as Pose

         for (var3 in this.weaponRunners.entrySet()) {
            val weaponName: java.lang.String = var3.getKey() as java.lang.String
            var pose: Pose = (var3.getValue() as AnimationRunner).evaluate()
            if (!(pose == DummyPose.INSTANCE)) {
               val var10: VehicleAnimationContext.FadeInfo = this.fadeMap.get(weaponName)
               val alpha: Float = if (var10 != null) var10.alpha() else 1.0F
               if (alpha < 1.0F) {
                  pose = this.scalePose(pose, alpha)
               }

               val var9: Pose = if (result == DummyPose.INSTANCE) pose else BLENDER.blend(result, pose)
               result = var9
            }
         }

         return result
      }
   }

   private fun scalePose(pose: Pose, alpha: Float): Pose {
      if (alpha >= 1.0F) {
         return pose
      } else if (alpha <= 0.0F) {
         val var10: DummyPose = DummyPose.INSTANCE
         return var10 as Pose
      } else {
         val builder: ArrayPoseBuilder = ArrayPoseBuilder()

         for (transform in pose.getBoneTransforms()) {
            val translation: Vector3f = Vector3f(transform.translation()).mul(alpha)
            val euler: Vector3f = Vector3f(transform.rotation().asEulerAngle())
            euler.mul(alpha)
            val origScale: Vector3fc = transform.scale()
            builder.addBoneTransform(
               BoneTransform(
                  transform.boneIndex(),
                  translation as Vector3fc,
                  ZYXRotationView(Vector3f(euler as Vector3fc) as Vector3fc) as RotationView,
                  Vector3f(1.0F + (origScale.x() - 1.0F) * alpha, 1.0F + (origScale.y() - 1.0F) * alpha, 1.0F + (origScale.z() - 1.0F) * alpha) as Vector3fc
               )
            )
         }

         val var10000: Pose = builder.toPose()
         return var10000
      }
   }

   public companion object {
      public final val BLENDER: EulerAdditiveBlender
      public const val DEFAULT_FADE_TICKS: Int = 10
   }

   private data class FadeInfo(weaponName: String, isFadingIn: Boolean, fadeTicks: Int, elapsed: Int = 0) {
      public final val weaponName: String
      public final val isFadingIn: Boolean
      public final val fadeTicks: Int

      public final var elapsed: Int
         internal set

      init {
         this.weaponName = weaponName
         this.isFadingIn = isFadingIn
         this.fadeTicks = fadeTicks
         this.elapsed = elapsed
      }

      public fun alpha(): Float {
         return if (this.isFadingIn)
            RangesKt.coerceIn((float)this.elapsed / (float)this.fadeTicks, 0.0F, 1.0F)
            else
            RangesKt.coerceIn(1.0F - (float)this.elapsed / (float)this.fadeTicks, 0.0F, 1.0F)
         }

      public fun isDone(): Boolean {
         return this.elapsed >= this.fadeTicks
      }

      public operator fun component1(): String {
         return this.weaponName
      }

      public operator fun component2(): Boolean {
         return this.isFadingIn
      }

      public operator fun component3(): Int {
         return this.fadeTicks
      }

      public operator fun component4(): Int {
         return this.elapsed
      }

      public fun copy(weaponName: String = this.weaponName, isFadingIn: Boolean = this.isFadingIn, fadeTicks: Int = this.fadeTicks, elapsed: Int = this.elapsed): com.atsuishio.superbwarfare.client.animation.entity.VehicleAnimationContext.FadeInfo {
         return VehicleAnimationContext.FadeInfo(weaponName, isFadingIn, fadeTicks, elapsed)
      }

      public override fun toString(): String {
         return "FadeInfo(weaponName=${this.weaponName}, isFadingIn=${this.isFadingIn}, fadeTicks=${this.fadeTicks}, elapsed=${this.elapsed})"
      }

      public override fun hashCode(): Int {
         return ((this.weaponName.hashCode() * 31 + java.lang.Boolean.hashCode(this.isFadingIn)) * 31 + Integer.hashCode(this.fadeTicks)) * 31
            + Integer.hashCode(this.elapsed)
         }

      public override operator fun equals(other: Any?): Boolean {
         label40@
         if (this === other) {
            return true
         } else {
            return other is VehicleAnimationContext.FadeInfo
               && this.weaponName == (other as VehicleAnimationContext.FadeInfo).weaponName
               && this.isFadingIn == (other as VehicleAnimationContext.FadeInfo).isFadingIn
               && this.fadeTicks == (other as VehicleAnimationContext.FadeInfo).fadeTicks
               && this.elapsed == (other as VehicleAnimationContext.FadeInfo).elapsed
            }
      }
   }
}

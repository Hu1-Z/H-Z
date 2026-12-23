package com.atsuishio.superbwarfare.client.animation.entity

import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.resource.model.EntityModelReloadListener
import com.github.mcmodderanchor.simplebedrockmodel.v1.common.animation.BedrockAnimation
import com.maydaymemory.mae.basic.Animation
import com.maydaymemory.mae.basic.DummyPose
import com.maydaymemory.mae.basic.Keyframe
import com.maydaymemory.mae.basic.Pose
import com.maydaymemory.mae.control.runner.AnimationContext
import com.maydaymemory.mae.control.runner.AnimationRunner
import com.maydaymemory.mae.control.runner.IAnimationContext
import java.util.HashMap
import net.minecraft.resources.ResourceLocation
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.entity.Entity

public open class BasicEntityContext<T extends Entity>(entity: Any, location: ResourceLocation) {
   public final val entity: Any
   public final val animations: HashMap<String, BedrockAnimation>

   public final var partialTick: Float
      internal set

   private final var animationRunner: AnimationRunner?

   init {
      this.entity = (T)entity
      this.animations = HashMap<>()
      this.init(location)
   }

   public open fun init(location: ResourceLocation) {
      val ani: java.util.List = EntityModelReloadListener.INSTANCE.getAnimation(location)

      for (entry in ani) {
         this.animations.put(entry.getName(), entry)
      }
   }

   public fun tick() {
      if (this.animationRunner != null) {
         var var10000: AnimationRunner = this.animationRunner
         var10000.tick()
         var10000 = this.animationRunner
         val namedSounds: java.lang.Iterable = var10000.clip("sound_effects")
         if (namedSounds != null) {
            this.processSounds(namedSounds)
         }
      }
   }

   public fun processSounds(sounds: Iterable<Keyframe<ResourceLocation>>) {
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

   public fun playAnimation(animationName: String?, type: AnimationPlayType) {
      val animation: BedrockAnimation = this.animations.get(animationName)
      if (animation != null) {
         this.animationRunner = AnimationRunner(animation as Animation, AnimationContext(animation.getSpecifiedEndTimeS()) as IAnimationContext)
         val var10000: AnimationRunner = this.animationRunner
         var10000.setState(type.state())
      }
   }

   public fun getPose(): Pose {
      if (this.animationRunner != null) {
         val var10000: Pose = this.animationRunner.evaluate()
         if (var10000 != null) {
            return var10000
         }
      }

      val var1: DummyPose = DummyPose.INSTANCE
      return var1 as Pose
   }
}

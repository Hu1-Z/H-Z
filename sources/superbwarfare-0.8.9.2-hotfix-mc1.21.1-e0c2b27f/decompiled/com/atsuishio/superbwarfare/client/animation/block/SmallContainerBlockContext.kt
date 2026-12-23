package com.atsuishio.superbwarfare.client.animation.block

import com.atsuishio.superbwarfare.block.SmallContainerBlock
import com.atsuishio.superbwarfare.block.entity.SmallContainerBlockEntity
import com.atsuishio.superbwarfare.client.animation.AnimationPlayType
import com.atsuishio.superbwarfare.resource.model.BlockModelReloadListener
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
import net.minecraft.sounds.SoundSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.properties.Property

public class SmallContainerBlockContext(entity: SmallContainerBlockEntity) {
   public final val entity: SmallContainerBlockEntity
   public final val animations: HashMap<String, BedrockAnimation>

   public final var partialTick: Float
      internal set

   private final var animationRunner: AnimationRunner?

   init {
      this.entity = entity
      this.animations = HashMap<>()
      this.init(ANIM)
   }

   public fun init(location: ResourceLocation) {
      val var10000: java.util.List = BlockModelReloadListener.INSTANCE.getAnimation(location)
      if (var10000 != null) {
         for (entry in var10000) {
            this.animations.put(entry.getName(), entry)
         }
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
         val soundEvent: SoundEvent = SoundEvent.createVariableRangeEvent(keyframe.getValue() as ResourceLocation)
         val var10000: Level = this.entity.getLevel()
         if (var10000 != null) {
            var10000.playSound(
               null,
               (double)this.entity.getBlockPos().getX(),
               (double)this.entity.getBlockPos().getY(),
               (double)this.entity.getBlockPos().getZ(),
               soundEvent,
               SoundSource.BLOCKS,
               1.0F,
               1.0F
            )
         }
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

   public fun isOpen(): Boolean {
      val var10000: java.lang.Comparable = this.entity.getBlockState().getValue(SmallContainerBlock.OPENED as Property)
      return var10000 as java.lang.Boolean
   }

   public companion object {
      public final val ANIM: ResourceLocation
   }
}

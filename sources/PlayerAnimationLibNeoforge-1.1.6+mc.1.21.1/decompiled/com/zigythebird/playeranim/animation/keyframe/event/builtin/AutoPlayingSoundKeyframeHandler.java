package com.zigythebird.playeranim.animation.keyframe.event.builtin;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.util.ClientUtil;
import com.zigythebird.playeranimcore.animation.AnimationController;
import com.zigythebird.playeranimcore.animation.AnimationData;
import com.zigythebird.playeranimcore.animation.keyframe.event.CustomKeyFrameEvents;
import com.zigythebird.playeranimcore.animation.keyframe.event.data.SoundKeyframeData;
import com.zigythebird.playeranimcore.event.EventResult;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

public class AutoPlayingSoundKeyframeHandler implements CustomKeyFrameEvents.CustomKeyFrameHandler<SoundKeyframeData> {
   public EventResult handle(float animationTick, AnimationController controller, SoundKeyframeData keyFrameData, AnimationData animationData) {
      Vec3 position = controller instanceof PlayerAnimationController player ? player.getPlayer().position() : null;
      if (position == null) {
         return EventResult.PASS;
      }

      String[] segments = keyFrameData.getSound().split("\\|");
      ResourceLocation rl = ResourceLocation.tryParse(segments[0]);
      if (rl == null) {
         return EventResult.PASS;
      }

      SoundEvent soundEvent = (SoundEvent)BuiltInRegistries.SOUND_EVENT.get(rl);
      if (soundEvent == null) {
         return EventResult.PASS;
      }

      float volume = segments.length > 1 ? Float.parseFloat(segments[1]) : 1.0F;
      float pitch = segments.length > 2 ? Float.parseFloat(segments[2]) : 1.0F;
      ClientUtil.getLevel().playSound(null, position.x, position.y, position.z, soundEvent, SoundSource.PLAYERS, volume, pitch);
      return EventResult.SUCCESS;
   }
}

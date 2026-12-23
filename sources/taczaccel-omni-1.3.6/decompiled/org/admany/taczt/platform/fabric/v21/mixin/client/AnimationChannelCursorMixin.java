package org.admany.taczt.platform.fabric.v21.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.tacz.guns.api.client.animation.ObjectAnimationChannel;
import java.util.Arrays;
import org.admany.taczt.platform.fabric.v21.client.AnimationKeyframeCursor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = ObjectAnimationChannel.class, remap = false)
public abstract class AnimationChannelCursorMixin {
   @Unique
   private final AnimationKeyframeCursor taczt$keyframes = new AnimationKeyframeCursor();

   @Redirect(method = "computeIndex", at = @At(value = "INVOKE", target = "Ljava/util/Arrays;binarySearch([FF)I"), require = 1)
   private int taczt$nearbyKeyframe(float[] times, float time) {
      return RenderSystem.isOnRenderThread() ? this.taczt$keyframes.find(times, time) : Arrays.binarySearch(times, time);
   }
}

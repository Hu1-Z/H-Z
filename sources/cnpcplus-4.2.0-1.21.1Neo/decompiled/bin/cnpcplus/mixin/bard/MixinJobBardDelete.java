package bin.cnpcplus.mixin.bard;

import bin.cnpcplus.bard.BardRangeGuard;
import noppes.npcs.client.controllers.MusicController;
import noppes.npcs.roles.JobBard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = JobBard.class, remap = false)
public class MixinJobBardDelete {
   @Inject(method = "delete", at = @At("HEAD"), cancellable = true, require = 1)
   private void cnpcplus$keepPlaying(CallbackInfo ci) {
      JobBard self = (JobBard)this;
      if (self.npc.isClientSide()) {
         MusicController c = MusicController.Instance;
         if (!self.npc.isDeadOrDying() && !self.npc.isKilled()) {
            if (self.isLooping) {
               ci.cancel();
            } else {
               if (c != null && c.playing != null && c.playingEntity != null && c.playingEntity != self.npc) {
                  ci.cancel();
               }
            }
         } else {
            if (c != null && c.playingEntity == self.npc) {
               c.stopMusic();
               BardRangeGuard.forget();
            }

            ci.cancel();
         }
      }
   }
}

package dev.rilith.swinginglanterns.mixin.create;

import dev.rilith.swinginglanterns.util.CreateContraptionColliders;
import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {"com.simibubi.create.content.contraptions.Contraption", "com.zurrtum.create.content.contraptions.Contraption"}, remap = false)
public abstract class ContraptionCollidersMixin {
   @Unique
   private int swinginglanterns$passThroughStamp = LanternPlayerCollisionControl.contraptionColliderStamp();

   @Inject(method = "getSimplifiedEntityColliders", at = @At("HEAD"), remap = false, require = 0)
   private void swinginglanterns$rebuildAfterPassThroughChange(CallbackInfoReturnable<Object> cir) {
      int stamp = LanternPlayerCollisionControl.contraptionColliderStamp();
      if (stamp != this.swinginglanterns$passThroughStamp) {
         this.swinginglanterns$passThroughStamp = stamp;
         CreateContraptionColliders.invalidate(this);
      }
   }
}

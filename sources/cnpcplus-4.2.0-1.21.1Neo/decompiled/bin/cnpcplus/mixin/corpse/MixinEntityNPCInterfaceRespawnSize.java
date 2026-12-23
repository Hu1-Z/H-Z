package bin.cnpcplus.mixin.corpse;

import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceRespawnSize {
   @Inject(method = "reset", at = @At("TAIL"))
   private void cnpcplus$syncSizeOnRespawn(CallbackInfo ci) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (self.level() != null && !self.level().isClientSide) {
         self.setCurrentAnimation(0);
         self.deathTime = 0;
         self.refreshDimensions();
         self.updateClient = true;
      }
   }
}

package bin.cnpcplus.mixin.perf;

import bin.cnpcplus.perf.CollideEventGate;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.entity.data.DataScript;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCCollide {
   @Shadow(remap = false)
   @Final
   public DataScript script;

   @Inject(method = "onCollide", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$skipWhenNoConsumer(CallbackInfo ci) {
      EntityNPCInterface npc = (EntityNPCInterface)this;
      if (npc.level().isClientSide) {
         ci.cancel();
      } else {
         DataScript s = this.script;
         if (s == null || !s.getEnabled()) {
            if (!CollideEventGate.apiMayListen()) {
               ci.cancel();
            }
         }
      }
   }
}

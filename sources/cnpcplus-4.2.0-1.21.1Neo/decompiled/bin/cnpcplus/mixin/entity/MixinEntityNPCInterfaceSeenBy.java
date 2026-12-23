package bin.cnpcplus.mixin.entity;

import net.minecraft.server.level.ServerPlayer;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityNPCInterface.class, remap = false)
public class MixinEntityNPCInterfaceSeenBy {
   @Inject(method = "startSeenByPlayer", at = @At("TAIL"), remap = false)
   private void cnpcplus$forceResync(ServerPlayer player, CallbackInfo ci) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (!self.level().isClientSide) {
         self.updateClient = true;
      }
   }
}

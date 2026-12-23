package top.cnpcplus.mixin;

import net.minecraft.world.entity.LivingEntity;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.ai.UntargetableAccess;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class MixinEntityNPCUntargetable {
   @Inject(method = "setTarget", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$blockUntargetable(LivingEntity target, CallbackInfo ci) {
      if (this.cnpcplus$isBlocked(target)) {
         ci.cancel();
      }
   }

   @Inject(method = "onAttack", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$blockUntargetableOnAttack(LivingEntity target, CallbackInfo ci) {
      if (this.cnpcplus$isBlocked(target)) {
         ci.cancel();
      }
   }

   @Inject(method = "tick", at = @At("HEAD"), remap = false)
   private void cnpcplus$dropUntargetable(CallbackInfo ci) {
      EntityNPCInterface self = (EntityNPCInterface)this;
      if (!self.level().isClientSide) {
         if (this.cnpcplus$isBlocked(self.getTarget())) {
            self.setTarget(null);
         }
      }
   }

   @Unique
   private boolean cnpcplus$isBlocked(LivingEntity target) {
      return target instanceof EntityNPCInterface targetNpc && targetNpc.advanced != null && ((UntargetableAccess)targetNpc.advanced).cnpcplus$isUntargetable();
   }
}

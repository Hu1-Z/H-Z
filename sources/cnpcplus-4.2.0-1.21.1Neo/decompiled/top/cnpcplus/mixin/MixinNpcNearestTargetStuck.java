package top.cnpcplus.mixin;

import net.minecraft.world.entity.Mob;
import noppes.npcs.ai.target.NpcNearestAttackableTargetGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcplus.ai.NpcAiOptimizerAccess;

@Mixin(value = NpcNearestAttackableTargetGoal.class, remap = false)
public abstract class MixinNpcNearestTargetStuck {
   @Inject(method = "canContinueToUse", at = @At("HEAD"), cancellable = true, remap = false)
   private void cnpcplus$forceRescanIfNoTarget(CallbackInfoReturnable<Boolean> cir) {
      if (NpcAiOptimizerAccess.enabled()) {
         if (this instanceof TargetGoalAccessor accessor) {
            Mob mob = accessor.customnpcsaioptimizer$getMob();
            if (mob != null && mob.getTarget() == null) {
               cir.setReturnValue(false);
            }
         }
      }
   }
}

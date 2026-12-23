package bincnpc.gun.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TargetGoal.class)
public abstract class NpcFollowDistanceMixin {
   @Shadow
   @Final
   protected Mob mob;

   @Inject(method = "getFollowDistance", at = @At("HEAD"), cancellable = true)
   private void cnpcgun$range(CallbackInfoReturnable<Double> cir) {
      if (this.mob instanceof EntityNPCInterface npc) {
         cir.setReturnValue((double)npc.stats.aggroRange);
      }
   }
}

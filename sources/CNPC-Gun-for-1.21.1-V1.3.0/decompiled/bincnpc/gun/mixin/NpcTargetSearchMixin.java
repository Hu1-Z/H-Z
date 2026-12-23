package bincnpc.gun.mixin;

import bincnpc.gun.common.combat.LongRangeTargets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import noppes.npcs.ai.target.NpcNearestAttackableTargetGoal;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = NearestAttackableTargetGoal.class, priority = 1100)
public abstract class NpcTargetSearchMixin extends TargetGoal {
   @Shadow
   @Final
   protected Class<? extends LivingEntity> targetType;
   @Shadow
   protected LivingEntity target;
   @Shadow
   protected TargetingConditions targetConditions;
   @Unique
   private final LongRangeTargets.Search cnpcgun$search = new LongRangeTargets.Search();

   protected NpcTargetSearchMixin(Mob mob, boolean mustSee) {
      super(mob, mustSee);
   }

   @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
   private void cnpcgun$find(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof NpcNearestAttackableTargetGoal && this.mob instanceof EntityNPCInterface npc) {
         int var4 = npc.stats.aggroRange;
         this.targetConditions.range(var4);
         if (var4 <= 64 && var4 != 0) {
            this.cnpcgun$search.cancel();
         } else {
            this.target = this.cnpcgun$search.find(npc, this.targetType, this.targetConditions);
            cir.setReturnValue(this.target != null);
         }
      }
   }
}

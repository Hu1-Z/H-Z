package net.geforcemods.securitycraft.entity.sentry;

import java.util.EnumSet;
import java.util.function.Supplier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.monster.RangedAttackMob;

public class AttackRangedIfEnabledGoal extends Goal {
   private Sentry sentry;
   private LivingEntity attackTarget;
   private int rangedAttackTime;
   private final Supplier<Integer> maxAttackTime;
   private final float attackRadius;

   public AttackRangedIfEnabledGoal(RangedAttackMob attacker, Supplier<Integer> maxAttackTime, float maxAttackDistance) {
      this.sentry = (Sentry)attacker;
      this.rangedAttackTime = -1;
      this.maxAttackTime = maxAttackTime;
      this.attackRadius = maxAttackDistance;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntity potentialTarget = this.sentry.getTarget();
      if (potentialTarget != null && !this.sentry.isShutDown()) {
         this.attackTarget = potentialTarget;
         return this.sentry.getMode() != Sentry.SentryMode.IDLE;
      } else {
         return false;
      }
   }

   public void stop() {
      this.attackTarget = null;
      this.rangedAttackTime = -3;
   }

   public void tick() {
      double targetDistance = this.sentry.distanceToSqr(this.attackTarget.getX(), this.attackTarget.getBoundingBox().minY, this.attackTarget.getZ());
      this.sentry.getLookControl().setLookAt(this.attackTarget, 30.0F, 30.0F);
      if (--this.rangedAttackTime == 0) {
         if (!this.sentry.getSensing().hasLineOfSight(this.attackTarget)) {
            return;
         }

         float f = Mth.sqrt((float)targetDistance) / this.attackRadius;
         float distanceFactor = Mth.clamp(f, 0.1F, 1.0F);
         this.sentry.performRangedAttack(this.attackTarget, distanceFactor);
         this.rangedAttackTime = Mth.floor(this.maxAttackTime.get().intValue());
      } else if (this.rangedAttackTime < 0) {
         this.rangedAttackTime = Mth.floor(this.maxAttackTime.get().intValue());
      }
   }
}

package net.mehvahdjukaar.supplementaries.common.entities.goals;

import java.util.EnumSet;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import org.jetbrains.annotations.Nullable;

public class UseCannonBoatGoal extends Goal {
   private final int maxTimeWithoutShooting;
   private final int minCannonRange;
   private final int shootingCooldownMin;
   private final int shootingCooldownMax;
   private final Mob mob;
   private final int maxUseTime;
   private int time;
   @Nullable
   private LivingEntity target;
   private int igniteCannonCooldown;
   private int ticksSinceShot;
   private CannonBlockTile cannon;

   public UseCannonBoatGoal(Mob mob) {
      this(mob, 300, 16, 50, 80, 300);
   }

   public UseCannonBoatGoal(Mob mob, int maxDuration, int minRange, int minShootingCooldown, int maxShootingCooldown, int maxTimeWithoutShooting) {
      this.mob = mob;
      this.maxUseTime = maxDuration;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
      this.minCannonRange = minRange;
      this.shootingCooldownMin = minShootingCooldown;
      this.shootingCooldownMax = maxShootingCooldown;
      this.maxTimeWithoutShooting = maxTimeWithoutShooting;
   }

   public boolean canUse() {
      if (this.mob.getNavigation().isStuck()) {
         return false;
      } else if (this.mob.getControlledVehicle() instanceof CannonBoatEntity ac
         && ac.getInternalCannon().hasSomeFuelAndProjectiles()
         && PlundererAICommon.hasValidTargetInCannonRange(this.mob, this.minCannonRange)) {
         this.cannon = ac.getInternalCannon();
         this.target = this.mob.getTarget();
         return true;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return super.canContinueToUse() && this.time < this.maxUseTime && this.ticksSinceShot < this.maxTimeWithoutShooting;
   }

   public void stop() {
      this.target = null;
      this.cannon = null;
      this.ticksSinceShot = 0;
      this.igniteCannonCooldown = 0;
      this.time = 0;
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      this.time++;
      this.mob.getLookControl().setLookAt(this.target, 90.0F, 90.0F);
      this.ticksSinceShot++;
      if (this.igniteCannonCooldown > 0) {
         this.igniteCannonCooldown--;
      }

      if (PlundererAICommon.aimCannonAndShoot(this.cannon, this.mob, this.target, this.igniteCannonCooldown <= 0)) {
         this.igniteCannonCooldown = this.shootCooldown();
         this.ticksSinceShot = 0;
      }
   }

   private int shootCooldown() {
      return Mth.randomBetweenInclusive(this.mob.getRandom(), this.shootingCooldownMin, this.shootingCooldownMax);
   }
}

package net.mehvahdjukaar.supplementaries.common.entities.goals;

import java.util.EnumSet;
import net.mehvahdjukaar.supplementaries.common.entities.data.LivingEntityTamableAttachment;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.level.pathfinder.PathType;
import org.jetbrains.annotations.Nullable;

public class FollowLivingOwnerGoal extends Goal {
   private final Mob mob;
   private final double speedModifier;
   private final float stopDistance;
   private final float startDistance;
   @Nullable
   public LivingEntity owner;
   private int timeToRecalcPath;
   private float oldWaterCost;

   public FollowLivingOwnerGoal(Mob mob, double speedModifier, float startDistance, float stopDistance) {
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.startDistance = startDistance;
      this.stopDistance = stopDistance;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   public boolean canUse() {
      LivingEntityTamableAttachment livingTamable = (LivingEntityTamableAttachment)ModData.LIVING_TAMABLE.getOrNull(this.mob);
      if (livingTamable == null) {
         return false;
      }

      LivingEntity owner = livingTamable.getOwner(this.mob);
      if (owner == null) {
         return false;
      }

      if (livingTamable.unableToMoveToOwner(this.mob)) {
         return false;
      }

      if (this.mob.distanceToSqr(owner) < this.startDistance * this.startDistance) {
         return false;
      }

      this.owner = owner;
      return true;
   }

   public boolean canContinueToUse() {
      LivingEntityTamableAttachment livingTamable = (LivingEntityTamableAttachment)ModData.LIVING_TAMABLE.getOrCreate(this.mob);
      if (this.mob.getNavigation().isDone()) {
         return false;
      } else {
         return livingTamable.unableToMoveToOwner(this.mob) ? false : !(this.mob.distanceToSqr(this.owner) <= this.stopDistance * this.stopDistance);
      }
   }

   public void start() {
      this.timeToRecalcPath = 0;
      this.oldWaterCost = this.mob.getPathfindingMalus(PathType.WATER);
      this.mob.setPathfindingMalus(PathType.WATER, 0.0F);
   }

   public void stop() {
      this.owner = null;
      this.mob.getNavigation().stop();
      this.mob.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
   }

   public void tick() {
      this.mob.getLookControl().setLookAt(this.owner, 10.0F, this.mob.getMaxHeadXRot());
      if (--this.timeToRecalcPath <= 0) {
         this.timeToRecalcPath = this.adjustedTickDelay(10);
         this.mob.getNavigation().moveTo(this.owner, this.speedModifier);
      }
   }
}

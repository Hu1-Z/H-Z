package net.mehvahdjukaar.supplementaries.common.entities.goals;

import java.util.EnumSet;
import java.util.List;
import net.mehvahdjukaar.supplementaries.mixins.EntityAccessor;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.vehicle.Boat;

public class BoardBoatGoal extends Goal {
   private static final int MAX_GOAL_TICKS = 400;
   private static final int REPATH_INTERVAL = 40;
   private static final double SEARCH_RADIUS = 8.0;
   private final Mob mob;
   private final double speedModifier;
   private final int tryInterval;
   private final boolean needsCaptain;
   private int goalTick;
   private Boat boat;

   public BoardBoatGoal(Mob mob, double speedModifier, int tryInterval) {
      this(mob, speedModifier, tryInterval, false);
   }

   public BoardBoatGoal(Mob mob, double speedModifier, int tryInterval, boolean needsCaptain) {
      this.mob = mob;
      this.speedModifier = speedModifier;
      this.tryInterval = tryInterval;
      this.needsCaptain = needsCaptain;
      this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
   }

   private Boat getNearestBoardableBoat() {
      List<? extends Boat> list = this.mob.level().getEntitiesOfClass(Boat.class, this.mob.getBoundingBox().inflate(8.0), this::isBoardable);
      Boat nearest = null;
      double nearestDistance = Double.MAX_VALUE;

      for (Boat boat : list) {
         double distance = this.mob.distanceToSqr(boat);
         if (distance < nearestDistance) {
            nearestDistance = distance;
            nearest = boat;
         }
      }

      return nearest;
   }

   private boolean isBoardable(Boat boat) {
      if (this.needsCaptain) {
         LivingEntity captain = boat.getControllingPassenger();
         if (captain == null || !captain.getType().is(ModTags.CAN_STEER_BOAT)) {
            return false;
         }
      }

      return this.hasFreeSeat(boat);
   }

   private boolean hasFreeSeat(Boat boat) {
      return boat instanceof EntityAccessor ea && this.mob instanceof EntityAccessor em ? ea.invokeCanAddPassenger(this.mob) && em.invokeCanRide(boat) : true;
   }

   public boolean canUse() {
      if (this.mob.getVehicle() != null) {
         return false;
      } else if (this.needsCaptain && !this.mob.isInWater()) {
         return false;
      } else {
         LivingEntity target = this.mob.getTarget();
         boolean selfOrTargetInWater = this.mob.isInWater() || target != null && target.isInWater();
         if (target != null && !selfOrTargetInWater) {
            return false;
         } else if (this.mob.getRandom().nextInt(this.tryInterval) == 0) {
            this.boat = this.getNearestBoardableBoat();
            return this.boat != null;
         } else {
            return false;
         }
      }
   }

   public boolean canContinueToUse() {
      return this.mob.getVehicle() == null && this.goalTick < 400 && this.boat != null && this.boat.isAlive() && this.isBoardable(this.boat);
   }

   public void start() {
      this.mob.getLookControl().setLookAt(this.boat);
      this.mob.getNavigation().moveTo(this.boat, this.speedModifier);
   }

   public void stop() {
      this.boat = null;
      this.goalTick = 0;
   }

   public void tick() {
      this.goalTick++;
      if (this.mob.closerThan(this.boat, this.boat.getBbWidth() / 2.0F + this.mob.getBbWidth() / 2.0F)) {
         this.mob.startRiding(this.boat);
         this.boat = null;
      } else if (this.goalTick % 40 == 0) {
         this.mob.getNavigation().moveTo(this.boat, this.speedModifier);
      }
   }
}

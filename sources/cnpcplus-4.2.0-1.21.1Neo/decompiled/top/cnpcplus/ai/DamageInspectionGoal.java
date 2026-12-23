package top.cnpcplus.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import noppes.npcs.entity.EntityNPCInterface;

public final class DamageInspectionGoal extends Goal {
   private static final double ARRIVAL_DISTANCE_SQR = 0.25;
   private static final int OBSERVE_TICKS = 20;
   private static final int MAX_TRAVEL_TICKS = 800;
   private final EntityNPCInterface npc;
   private boolean pending;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int ticks;
   private int observeTicks;
   private int idleTicks;

   public DamageInspectionGoal(EntityNPCInterface npc) {
      this.npc = npc;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public void request(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
      this.pending = true;
   }

   public void cancel() {
      this.pending = false;
      this.observeTicks = 0;
      this.ticks = 0;
      PathNavigation navigation = this.npc.getNavigation();
      if (navigation != null) {
         navigation.stop();
      }
   }

   public void updateTarget(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
      this.ticks = 0;
      this.observeTicks = 0;
      this.idleTicks = 0;
      PathNavigation navigation = this.npc.getNavigation();
      if (navigation != null) {
         navigation.moveTo(x, y, z, 1.0);
      }
   }

   public boolean isPending() {
      return this.pending;
   }

   public boolean canUse() {
      return this.pending && this.npc.isAlive() && !this.npc.isKilled() && !this.npc.isPassenger() && !this.npc.isFollower();
   }

   public boolean canContinueToUse() {
      return this.pending
         && this.npc.isAlive()
         && !this.npc.isKilled()
         && !this.npc.isPassenger()
         && !this.npc.isAttacking()
         && !this.npc.isInteracting()
         && (this.observeTicks > 0 || this.ticks < 800);
   }

   public void start() {
      this.ticks = 0;
      this.observeTicks = 0;
      this.idleTicks = 0;
      PathNavigation navigation = this.npc.getNavigation();
      if (navigation != null) {
         navigation.moveTo(this.targetX, this.targetY, this.targetZ, 1.0);
      }
   }

   public void tick() {
      this.ticks++;
      LivingEntity target = this.npc.getTarget();
      if (target != null && target.isAlive() && target.distanceToSqr(this.npc) <= 64.0) {
         this.pending = false;
      } else {
         double dx = this.npc.getX() - this.targetX;
         double dz = this.npc.getZ() - this.targetZ;
         if (dx * dx + dz * dz <= 0.25) {
            PathNavigation navigation = this.npc.getNavigation();
            if (navigation != null) {
               navigation.stop();
            }

            if (this.observeTicks == 0) {
               this.observeTicks = 20;
            }

            if (this.observeTicks > 0) {
               this.observeTicks--;
            } else {
               this.pending = false;
            }
         } else if (this.ticks >= 800) {
            this.pending = false;
         }

         if (this.npc.getNavigation() != null && !this.npc.getNavigation().isDone()) {
            this.idleTicks = 0;
         } else {
            this.npc.getMoveControl().setWantedPosition(this.targetX, this.targetY, this.targetZ, 1.0);
            this.idleTicks++;
         }
      }
   }

   public void stop() {
      PathNavigation navigation = this.npc.getNavigation();
      if (navigation != null) {
         navigation.stop();
      }

      if (!this.npc.isAttacking() && !this.npc.isInteracting()) {
         this.npc.setCurrentAnimation(this.npc.ais.getAnimation());
         this.npc.refreshDimensions();
      }
   }
}

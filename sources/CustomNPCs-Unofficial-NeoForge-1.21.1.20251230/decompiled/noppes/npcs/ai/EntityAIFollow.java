package noppes.npcs.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIFollow extends Goal {
   private EntityNPCInterface npc;
   private LivingEntity owner;
   public int updateTick = 0;

   public EntityAIFollow(EntityNPCInterface npc) {
      this.npc = npc;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      return !this.canExcute() ? false : !this.npc.isInRange(this.owner, this.npc.followRange());
   }

   public boolean canExcute() {
      return this.npc.isAlive()
         && this.npc.isFollower()
         && !this.npc.isAttacking()
         && (this.owner = this.npc.getOwner()) != null
         && this.npc.ais.animationType != 1;
   }

   public void start() {
      this.updateTick = 10;
   }

   public boolean canContinueToUse() {
      return !this.npc.getNavigation().isDone() && !this.npc.isInRange(this.owner, 2.0) && this.canExcute();
   }

   public void stop() {
      this.owner = null;
      this.npc.getNavigation().stop();
   }

   public void tick() {
      this.updateTick++;
      if (this.updateTick >= 10) {
         this.updateTick = 0;
         this.npc.getLookControl().setLookAt(this.owner, 10.0F, this.npc.getMaxHeadXRot());
         double distance = this.npc.distanceToSqr(this.owner);
         double speed = 1.0 + distance / 150.0;
         if (speed > 3.0) {
            speed = 3.0;
         }

         if (this.owner.isSprinting()) {
            speed += 0.5;
         }

         if (!this.npc.getNavigation().moveTo(this.owner, speed) && !this.npc.isInRange(this.owner, 16.0)) {
            this.npc.tpTo(this.owner);
         }
      }
   }
}

package noppes.npcs.ai;

import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIMovingPath extends Goal {
   private EntityNPCInterface npc;
   private int[] pos;
   private int retries = 0;

   public EntityAIMovingPath(EntityNPCInterface iNpc) {
      this.npc = iNpc;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      if (!this.npc.isAttacking()
         && !this.npc.isInteracting()
         && (this.npc.getRandom().nextInt(40) == 0 || !this.npc.ais.movingPause)
         && this.npc.getNavigation().isDone()) {
         List<int[]> list = this.npc.ais.getMovingPath();
         if (list.size() < 2) {
            return false;
         }

         this.npc.ais.incrementMovingPath();
         this.pos = this.npc.ais.getCurrentMovingPath();
         this.retries = 0;
         return true;
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      if (this.npc.isAttacking() || this.npc.isInteracting()) {
         this.npc.ais.decreaseMovingPath();
         return false;
      }

      if (this.npc.getNavigation().isDone()) {
         this.npc.getNavigation().stop();
         if (this.npc.distanceToSqr(this.pos[0], this.pos[1], this.pos[2]) < 3.0) {
            return false;
         } else if (this.retries++ < 3) {
            this.start();
            return true;
         } else {
            return false;
         }
      } else {
         return true;
      }
   }

   public void start() {
      this.npc.getNavigation().moveTo(this.pos[0] + 0.5, this.pos[1], this.pos[2] + 0.5, 1.0);
   }
}

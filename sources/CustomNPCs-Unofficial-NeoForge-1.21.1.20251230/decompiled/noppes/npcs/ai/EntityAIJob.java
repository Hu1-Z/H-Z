package noppes.npcs.ai;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import noppes.npcs.entity.EntityNPCInterface;

public class EntityAIJob extends Goal {
   private EntityNPCInterface npc;

   public EntityAIJob(EntityNPCInterface npc) {
      this.npc = npc;
   }

   public boolean canUse() {
      return this.npc.isKilled() ? false : this.npc.job.aiShouldExecute();
   }

   public void start() {
      this.npc.job.aiStartExecuting();
   }

   public boolean canContinueToUse() {
      return this.npc.isKilled() ? false : this.npc.job.aiContinueExecute();
   }

   public void tick() {
      this.npc.job.aiUpdateTask();
   }

   public void stop() {
      this.npc.job.stop();
   }

   public EnumSet<Flag> getFlags() {
      return this.npc.job.getFlags();
   }
}

package top.npcpathfindinglegacy.tactics.group;

import java.util.EnumSet;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;

public final class FormationFollowGoal extends Goal {
   private final EntityNPCInterface npc;

   public FormationFollowGoal(EntityNPCInterface npc) {
      this.npc = npc;
      this.setFlags(EnumSet.of(Flag.MOVE));
   }

   public boolean canUse() {
      return TacticsRuntime.formationFollower(this.npc) && this.npc.getTarget() == null;
   }

   public boolean canContinueToUse() {
      return this.canUse();
   }

   public void start() {
      TacticsRuntime.keepMoving(this.npc);
   }
}

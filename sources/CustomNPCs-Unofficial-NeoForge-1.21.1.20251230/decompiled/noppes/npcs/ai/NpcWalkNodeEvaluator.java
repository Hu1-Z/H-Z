package noppes.npcs.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.PathfindingContext;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class NpcWalkNodeEvaluator extends WalkNodeEvaluator {
   public PathType getCachedBlockType(Mob mob, int p_77569_, int p_77570_, int p_77571_) {
      this.mob = mob;
      return super.getCachedPathType(p_77569_, p_77570_, p_77571_);
   }

   public void done() {
      PathfindingContext context = this.currentContext;
      super.done();
      this.currentContext = context;
   }
}

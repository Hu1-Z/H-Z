package top.npcpathfindinglegacy.tactics;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class TacticsState {
   public long nextDecision;
   public long actionUntil;
   public UUID target;
   public UUID leader;
   public BlockPos destination;
   public BlockPos moveTarget;
   public double moveSpeed = 1.0;
   public BlockPos coverDestination;
   public BlockPos ambushOrigin;
   public Vec3 approach;
   public int coverCursor;
   public long nextCoverSearch;
   public long engagedUntil;
   public long counterUntil;
   public final TacticalTiming timing = new TacticalTiming();
   public boolean enemySwinging;
   public boolean meleeEngaged;
   public boolean ambushTriggered;
   public boolean concealing;
   public boolean formationReady;
   public TacticType active = TacticType.ASSAULT;
   public boolean activeMovement;
   public boolean allowAttack = true;

   public void reset() {
      this.target = null;
      this.leader = null;
      this.destination = null;
      this.moveTarget = null;
      this.moveSpeed = 1.0;
      this.coverDestination = null;
      this.ambushOrigin = null;
      this.approach = null;
      this.coverCursor = 0;
      this.nextCoverSearch = 0L;
      this.engagedUntil = 0L;
      this.counterUntil = 0L;
      this.meleeEngaged = false;
      this.ambushTriggered = false;
      this.timing.reset();
      this.enemySwinging = false;
      this.concealing = false;
      this.formationReady = false;
      this.activeMovement = false;
      this.allowAttack = true;
      this.nextDecision = 0L;
      this.actionUntil = 0L;
      this.active = TacticType.ASSAULT;
   }
}

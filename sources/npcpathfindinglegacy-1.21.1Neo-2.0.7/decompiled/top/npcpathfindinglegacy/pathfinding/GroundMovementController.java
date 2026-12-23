package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

final class GroundMovementController {
   private final EnhancedPathNavigator navigation;
   private final EntityNPCInterface npc;
   private Vec3 ladderMotion;

   GroundMovementController(EnhancedPathNavigator navigation, EntityNPCInterface npc) {
      this.navigation = navigation;
      this.npc = npc;
   }

   void reset() {
      this.ladderMotion = null;
   }

   boolean directMovement() {
      return this.ladderMotion != null;
   }

   void follow() {
      this.reset();
      Vec3 target = this.navigation.nextPosition();
      if (this.navigation.nextAction() != PlannedRoute.Action.LADDER && !this.npc.onClimbable()) {
         boolean sprint = this.navigation.maySprint()
            && (this.navigation.chaseEntity() != null || this.navigation.combatMode())
            && this.navigation.nextAction() == PlannedRoute.Action.WALK
            && !this.npc.horizontalCollision;
         this.npc.setSprinting(sprint);
         double speed = this.navigation.moveSpeed() * (sprint ? 1.15 : 1.0);
         this.npc.getMoveControl().setWantedPosition(target.x, target.y, target.z, speed);
      } else {
         double dx = target.x - this.npc.getX();
         double dz = target.z - this.npc.getZ();
         double dy = target.y - this.npc.getBoundingBox().minY;
         this.ladderMotion = new Vec3(Mth.clamp(dx * 0.4, -0.12, 0.12), Mth.clamp(dy * 0.6, -0.12, 0.22), Mth.clamp(dz * 0.4, -0.12, 0.12));
         this.applyLadder();
      }
   }

   private void applyLadder() {
      this.navigation.haltMovement();
      this.npc.setDeltaMovement(this.ladderMotion);
      this.npc.fallDistance = 0.0F;
      this.npc.hasImpulse = true;
   }

   void applyPostAiMovement() {
      if (!this.navigation.maySprint()) {
         this.npc.setSprinting(false);
      }

      if (this.ladderMotion != null && this.navigation.getPath() != null && !this.navigation.getPath().isDone()) {
         this.applyLadder();
      }
   }
}

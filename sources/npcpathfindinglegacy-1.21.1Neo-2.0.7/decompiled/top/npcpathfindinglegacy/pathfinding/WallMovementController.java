package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

final class WallMovementController {
   private final EnhancedPathNavigator navigation;
   private final EntityNPCInterface npc;
   private final TerrainSampler terrain;
   private Vec3 climbMotion;

   WallMovementController(EnhancedPathNavigator navigation, EntityNPCInterface npc, TerrainSampler terrain) {
      this.navigation = navigation;
      this.npc = npc;
      this.terrain = terrain;
   }

   void reset() {
      this.climbMotion = null;
   }

   boolean directMovement() {
      return this.climbMotion != null;
   }

   void follow() {
      this.reset();
      this.npc.setSprinting(false);
      Vec3 target = this.navigation.nextPosition();
      if (this.navigation.nextAction() != PlannedRoute.Action.WALL) {
         this.npc.getMoveControl().setWantedPosition(target.x, target.y, target.z, Math.min(1.0, this.navigation.moveSpeed()));
      } else {
         BlockPos feet = this.navigation.currentFeetPos();
         Direction wall = this.terrain.wallDirection(feet);
         if (wall == null) {
            wall = this.terrain.wallDirection(feet.below());
         }

         if (wall == null && !this.npc.onGround()) {
            this.navigation.recoverJump(null, null);
         } else {
            double dx = target.x - this.npc.getX();
            double dz = target.z - this.npc.getZ();
            double dy = target.y - this.npc.getBoundingBox().minY;
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            double speed = Math.min(0.12, horizontal * 0.4);
            double x = horizontal > 1.0E-4 ? dx / horizontal * speed : 0.0;
            double z = horizontal > 1.0E-4 ? dz / horizontal * speed : 0.0;
            boolean ledgeExit = horizontal > 0.35 && target.y > this.npc.getBoundingBox().minY - 0.1;
            double y = Mth.clamp((dy + (ledgeExit ? 0.08 : 0.0)) * 0.5, -0.12, 0.16);
            if (ledgeExit && this.npc.getBoundingBox().minY < target.y + 0.02) {
               x = 0.0;
               z = 0.0;
            }

            if (wall != null) {
               x += wall.getStepX() * 0.035;
               z += wall.getStepZ() * 0.035;
            }

            this.climbMotion = new Vec3(x, y, z);
            this.applyClimb();
         }
      }
   }

   private void applyClimb() {
      this.navigation.haltMovement();
      this.npc.setDeltaMovement(this.climbMotion);
      this.npc.fallDistance = 0.0F;
      this.npc.hasImpulse = true;
   }

   void applyPostAiMovement() {
      this.npc.setSprinting(false);
      if (this.climbMotion != null && this.navigation.getPath() != null && !this.navigation.getPath().isDone()) {
         this.applyClimb();
      }
   }
}

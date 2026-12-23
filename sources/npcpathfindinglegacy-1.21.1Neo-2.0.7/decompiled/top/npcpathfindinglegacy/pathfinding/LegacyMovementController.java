package top.npcpathfindinglegacy.pathfinding;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;

final class LegacyMovementController {
   private static final Direction[] HORIZONTAL = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
   private final EnhancedPathNavigator navigation;
   private final EntityNPCInterface npc;
   private BlockPos jumpTakeoff;
   private BlockPos jumpTarget;
   private BlockPos landingSettleTarget;
   private int movementLockTicks;
   private int jumpAirTicks;
   private int jumpLaunchGroundTicks;
   private int landingSettleTicks;
   private boolean parkourJump;
   private double jumpMaxHorizontalSpeed;
   private double lockedMotionX;
   private double lockedMotionZ;
   private int jumpCooldown;
   private int flatJumpCooldown;
   private boolean ownsSprint;

   LegacyMovementController(EnhancedPathNavigator navigation, EntityNPCInterface npc) {
      this.navigation = navigation;
      this.npc = npc;
   }

   boolean busy() {
      return this.jumpTarget != null || this.landingSettleTarget != null;
   }

   boolean tick() {
      if (this.jumpCooldown > 0) {
         this.jumpCooldown--;
      }

      if (this.flatJumpCooldown > 0) {
         this.flatJumpCooldown--;
      }

      if (this.jumpTarget != null) {
         this.updateControlledJump();
         return true;
      } else {
         return this.landingSettleTarget != null && this.settleLanding();
      }
   }

   void reset() {
      this.clearJumpState();
      this.clearLandingSettle();
      this.jumpCooldown = 0;
      this.flatJumpCooldown = 0;
      this.releaseSprint();
   }

   void applyEnhancedMovement() {
      if (this.navigation.getPath() != null && !this.navigation.getPath().isDone()) {
         int index = this.navigation.getPath().getNextNodeIndex();
         if (index < this.navigation.getPath().getNodeCount()) {
            Node point = this.navigation.getPath().getNode(index);
            Vec3 target = this.navigation.nextPosition();
            int feetY = this.navigation.currentFeetPos().getY();
            double dx = target.x - this.npc.getX();
            double dz = target.z - this.npc.getZ();
            double horizontal = Math.sqrt(dx * dx + dz * dz);
            int dy = point.y - feetY;
            if (!this.handleLadder(point, target, dy)) {
               if (this.jumpCooldown <= 0 && this.npc.onGround() && this.isParkourTransition(point, horizontal, dy)) {
                  if (!this.centerOnNarrowTakeoff(point)) {
                     this.startParkourJump(point, horizontal, dy);
                  }
               } else if (this.jumpCooldown <= 0 && this.npc.onGround() && dy >= 1 && dy <= 1 && horizontal <= 1.8) {
                  this.startClimbJump(point, horizontal, dy);
               } else {
                  double moveSpeed = this.navigation.moveSpeed() <= 0.0 ? 1.0 : this.navigation.moveSpeed();
                  if (this.navigation.chaseEntity() != null && horizontal > 0.2) {
                     moveSpeed *= this.walkSpeedMultiplier();
                     this.npc.setSprinting(this.navigation.maySprint() && !this.npc.horizontalCollision);
                     this.ownsSprint = true;
                     this.npc.getMoveControl().setWantedPosition(target.x, target.y, target.z, moveSpeed);
                  } else if (this.ownsSprint && this.npc.onGround()) {
                     this.releaseSprint();
                  }

                  this.faceToward(target.x, target.z);
                  this.handleFlatChaseJump(target, feetY);
               }
            }
         }
      }
   }

   private boolean handleLadder(Node point, Vec3 target, int dy) {
      BlockPos feet = BlockPos.containing(Mth.floor(this.npc.getX()), Mth.floor(this.npc.getBoundingBox().minY + 0.05), Mth.floor(this.npc.getZ()));
      BlockPos node = new BlockPos(point.x, point.y, point.z);
      if (!this.npc.onClimbable() && !this.navigation.isClimbable(feet) && !this.navigation.isClimbable(node)) {
         return false;
      }

      double moveY = dy > 0 ? 0.22 : (dy < 0 ? -0.12 : 0.05);
      double dx = target.x - this.npc.getX();
      double dz = target.z - this.npc.getZ();
      double length = Math.sqrt(dx * dx + dz * dz);
      double scale = length > 1.0E-4 ? Math.min(0.12, length) / length : 0.0;
      this.haltMoveHelper();
      this.setMotionX(dx * scale);
      this.setMotionY(moveY);
      this.setMotionZ(dz * scale);
      this.npc.hasImpulse = true;
      this.faceToward(target.x, target.z);
      return true;
   }

   private boolean isParkourTransition(Node point, double horizontal, int dy) {
      if (this.navigation.nextAction() != PlannedRoute.Action.PARKOUR) {
         return false;
      } else if (this.parkourMaxGap() > 0 && !(horizontal < 0.1) && dy >= -4 && dy <= 1) {
         BlockPos landing = new BlockPos(point.x, point.y, point.z);
         return this.navigation.canStand(landing);
      } else {
         return false;
      }
   }

   private void startParkourJump(Node point, double horizontal, int dy) {
      if (!(horizontal < 1.0E-4)) {
         double verticalSpeed = JumpTrajectoryPlanner.parkourVelocity(this.jumpTendency(), dy);
         this.beginControlledJump(new BlockPos(point.x, point.y, point.z), verticalSpeed, 0.54, true);
      }
   }

   private void startClimbJump(Node point, double horizontal, int dy) {
      if (horizontal < 0.35) {
         this.npc.getJumpControl().jump();
      } else {
         double verticalSpeed = this.jumpVelocity() + 0.045;
         verticalSpeed = JumpTrajectoryPlanner.ensureReachableVerticalSpeed(verticalSpeed, dy);
         this.beginControlledJump(new BlockPos(point.x, point.y, point.z), verticalSpeed, 0.34, false);
      }
   }

   private void handleFlatChaseJump(Vec3 target, int feetY) {
      if (!this.navigation.combatMode()) {
         int interval = this.chaseJumpInterval();
         if (this.navigation.chaseEntity() != null
            && interval > 0
            && this.flatJumpCooldown <= 0
            && this.jumpCooldown <= 0
            && this.npc.onGround()
            && !this.npc.horizontalCollision
            && this.navigation.getPath() != null
            && !this.navigation.getPath().isDone()) {
            if (!(this.npc.distanceToSqr(this.navigation.chaseEntity()) < 16.0) && this.nextNodesAreFlat(feetY)) {
               double dx = target.x - this.npc.getX();
               double dz = target.z - this.npc.getZ();
               double length = Math.sqrt(dx * dx + dz * dz);
               if (!(length < 1.0E-4)) {
                  double takeoff = Math.max(0.3, Math.sqrt(this.motionX() * this.motionX() + this.motionZ() * this.motionZ()));
                  this.setMotionX(dx / length * takeoff);
                  this.setMotionY(this.jumpVelocity() * 0.85);
                  this.setMotionZ(dz / length * takeoff);
                  this.npc.hasImpulse = true;
                  this.flatJumpCooldown = Math.max(12, interval);
                  this.jumpCooldown = 4;
                  this.npc.setSprinting(true);
                  this.ownsSprint = true;
               }
            }
         }
      }
   }

   private boolean nextNodesAreFlat(int feetY) {
      int end = Math.min(this.navigation.getPath().getNodeCount(), this.navigation.getPath().getNextNodeIndex() + 6);

      for (int i = this.navigation.getPath().getNextNodeIndex(); i < end; i++) {
         if (this.navigation.getPath().getNode(i).y != feetY) {
            return false;
         }
      }

      return true;
   }

   private boolean centerOnNarrowTakeoff(Node landing) {
      BlockPos feet = this.navigation.currentFeetPos();
      int adjacentSupports = 0;

      for (Direction facing : HORIZONTAL) {
         if (this.navigation.canStand(feet.relative(facing))) {
            adjacentSupports++;
         }
      }

      if (adjacentSupports > 1) {
         return false;
      }

      double dx = feet.getX() + 0.5 - this.npc.getX();
      double dz = feet.getZ() + 0.5 - this.npc.getZ();
      if (dx * dx + dz * dz <= 0.04) {
         return false;
      }

      this.landingSettleTarget = feet;
      this.landingSettleTicks = 12;
      this.faceToward(landing.x + 0.5, landing.z + 0.5);
      return this.settleLanding();
   }

   private void beginControlledJump(BlockPos landing, double verticalSpeed, double maxHorizontalSpeed, boolean parkour) {
      double dx = landing.getX() + 0.5 - this.npc.getX();
      double dz = landing.getZ() + 0.5 - this.npc.getZ();
      double distance = Math.sqrt(dx * dx + dz * dz);
      if (!(distance < 1.0E-4)) {
         int flightTicks = JumpTrajectoryPlanner.estimateFlightTicks(this.npc.getBoundingBox().minY, verticalSpeed, this.navigation.standY(landing));
         double horizontalSpeed = JumpTrajectoryPlanner.horizontalSpeed(distance, flightTicks, maxHorizontalSpeed);
         this.clearLandingSettle();
         this.jumpTarget = landing;
         this.jumpTakeoff = this.navigation.currentFeetPos();
         this.jumpAirTicks = 0;
         this.jumpLaunchGroundTicks = 0;
         this.parkourJump = parkour;
         this.jumpMaxHorizontalSpeed = maxHorizontalSpeed;
         this.movementLockTicks = 32;
         this.jumpCooldown = 6;
         this.lockedMotionX = dx / distance * horizontalSpeed;
         this.lockedMotionZ = dz / distance * horizontalSpeed;
         this.haltMoveHelper();
         this.setMotionX(this.lockedMotionX);
         this.setMotionY(Math.min(0.5, verticalSpeed));
         this.setMotionZ(this.lockedMotionZ);
         this.npc.hasImpulse = true;
         this.npc.setSprinting(true);
         this.ownsSprint = true;
         this.faceToward(landing.getX() + 0.5, landing.getZ() + 0.5);
      }
   }

   private void updateControlledJump() {
      BlockPos landing = this.jumpTarget;
      if (landing != null) {
         this.movementLockTicks--;
         this.haltMoveHelper();
         this.faceToward(landing.getX() + 0.5, landing.getZ() + 0.5);
         if (this.npc.onGround()) {
            if (this.jumpAirTicks <= 0) {
               this.jumpLaunchGroundTicks++;
               if (this.jumpLaunchGroundTicks <= 3 && this.movementLockTicks > 0) {
                  this.setMotionX(this.lockedMotionX);
                  this.setMotionZ(this.lockedMotionZ);
                  this.npc.hasImpulse = true;
               } else {
                  this.failControlledJump();
               }
            } else {
               this.finishControlledLanding(landing);
            }
         } else {
            this.jumpAirTicks++;
            double currentY = this.npc.getBoundingBox().minY;
            double targetY = this.navigation.standY(landing);
            double dx = landing.getX() + 0.5 - this.npc.getX();
            double dz = landing.getZ() + 0.5 - this.npc.getZ();
            double distance = Math.sqrt(dx * dx + dz * dz);
            boolean unrecoverableWallHit = this.npc.horizontalCollision && this.jumpAirTicks >= 5 && distance > 0.85 && currentY < targetY + 0.2;
            boolean fellBelowLanding = this.motionY() < -0.05 && currentY < targetY - 0.55;
            if (this.movementLockTicks > 0 && !unrecoverableWallHit && !fellBelowLanding) {
               int remainingTicks = JumpTrajectoryPlanner.estimateFlightTicks(currentY, this.motionY(), targetY);
               double desiredSpeed = JumpTrajectoryPlanner.horizontalSpeed(distance, remainingTicks, this.jumpMaxHorizontalSpeed);
               if (distance < 0.02) {
                  desiredSpeed = 0.0;
               }

               if (distance > 1.0E-4) {
                  this.lockedMotionX = dx / distance * desiredSpeed;
                  this.lockedMotionZ = dz / distance * desiredSpeed;
               } else {
                  this.lockedMotionX = 0.0;
                  this.lockedMotionZ = 0.0;
               }

               this.setMotionX(this.lockedMotionX);
               this.setMotionZ(this.lockedMotionZ);
               this.npc.hasImpulse = true;
               this.npc.setSprinting(true);
               this.ownsSprint = true;
            } else {
               this.failControlledJump();
            }
         }
      }
   }

   private void finishControlledLanding(BlockPos landing) {
      boolean landed = this.isStandingNearLanding(landing);
      boolean wasParkour = this.parkourJump;
      if (!landed) {
         this.failControlledJump();
      } else {
         this.advancePastLanding(landing);
         this.clearJumpState();
         this.landingSettleTarget = landing;
         this.landingSettleTicks = wasParkour ? 12 : 8;
         this.jumpCooldown = 1;
         this.settleLanding();
      }
   }

   private boolean isStandingNearLanding(BlockPos landing) {
      double dx = this.npc.getX() - (landing.getX() + 0.5);
      double dz = this.npc.getZ() - (landing.getZ() + 0.5);
      return this.npc.onGround()
         && this.navigation.currentFeetPos().equals(landing)
         && Math.abs(dx) <= 0.72
         && Math.abs(dz) <= 0.72
         && Math.abs(this.npc.getBoundingBox().minY - this.navigation.standY(landing)) <= 0.35
         && this.navigation.canStand(landing);
   }

   private boolean settleLanding() {
      BlockPos landing = this.landingSettleTarget;
      if (landing == null) {
         return false;
      }

      if (this.npc.onGround() && !(Math.abs(this.npc.getBoundingBox().minY - this.navigation.standY(landing)) > 0.35)) {
         double dx = landing.getX() + 0.5 - this.npc.getX();
         double dz = landing.getZ() + 0.5 - this.npc.getZ();
         double distance = Math.sqrt(dx * dx + dz * dz);
         if (this.landingSettleTicks-- <= 0 && distance > 0.2) {
            this.clearLandingSettle();
            this.releaseSprint();
            this.navigation.recoverJump(null, null);
            return true;
         } else if (!(distance <= 0.1) && this.landingSettleTicks > 0) {
            double speed = Math.min(0.16, distance * 0.6);
            this.lockedMotionX = dx / distance * speed;
            this.lockedMotionZ = dz / distance * speed;
            this.haltMoveHelper();
            this.setMotionX(this.lockedMotionX);
            this.setMotionZ(this.lockedMotionZ);
            this.npc.hasImpulse = true;
            return true;
         } else {
            this.haltMoveHelper();
            this.lockedMotionX = 0.0;
            this.lockedMotionZ = 0.0;
            this.setMotionX(0.0);
            this.setMotionZ(0.0);
            this.npc.hasImpulse = true;
            this.clearLandingSettle();
            return false;
         }
      } else {
         this.clearLandingSettle();
         return false;
      }
   }

   private void failControlledJump() {
      BlockPos takeoff = this.jumpTakeoff;
      BlockPos landing = this.jumpTarget;
      this.clearJumpState();
      this.clearLandingSettle();
      this.releaseSprint();
      this.navigation.recoverJump(takeoff, landing);
   }

   private void clearJumpState() {
      this.jumpTakeoff = null;
      this.jumpTarget = null;
      this.jumpAirTicks = 0;
      this.jumpLaunchGroundTicks = 0;
      this.parkourJump = false;
      this.jumpMaxHorizontalSpeed = 0.0;
      this.movementLockTicks = 0;
      this.lockedMotionX = 0.0;
      this.lockedMotionZ = 0.0;
   }

   private void clearLandingSettle() {
      this.landingSettleTarget = null;
      this.landingSettleTicks = 0;
   }

   private void advancePastLanding(BlockPos landing) {
      if (this.navigation.getPath() != null) {
         int index = this.navigation.getPath().getNextNodeIndex();
         int end = Math.min(this.navigation.getPath().getNodeCount(), index + 5);

         for (int i = Math.max(0, index - 1); i < end; i++) {
            Node point = this.navigation.getPath().getNode(i);
            if (point.x == landing.getX() && point.z == landing.getZ() && Math.abs(point.y - landing.getY()) <= 1) {
               if (i >= index) {
                  this.navigation.getPath().setNextNodeIndex(i + 1);
               }

               return;
            }
         }
      }
   }

   private void haltMoveHelper() {
      this.navigation.haltMovement();
   }

   private void faceToward(double x, double z) {
      double dx = x - this.npc.getX();
      double dz = z - this.npc.getZ();
      if (!(dx * dx + dz * dz < 1.0E-4)) {
         float desired = (float)(Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0F;
         float delta = Mth.wrapDegrees(desired - this.npc.getYRot());
         float yaw = this.npc.getYRot() + Mth.clamp(delta, -40.0F, 40.0F);
         this.npc.setYRot(yaw);
         this.npc.setYHeadRot(yaw);
         this.npc.yBodyRot = yaw;
      }
   }

   private void releaseSprint() {
      if (this.ownsSprint) {
         this.npc.setSprinting(false);
         this.ownsSprint = false;
      }
   }

   private double jumpVelocity() {
      return 0.37 + 0.13 * (this.jumpTendency() / 100.0);
   }

   private double walkSpeedMultiplier() {
      return 1.05 + 0.28 * (this.walkTendency() / 100.0);
   }

   private int walkTendency() {
      return this.pathfindingData().npcpathfindinglegacy$getWalkTendency();
   }

   private int jumpTendency() {
      return this.pathfindingData().npcpathfindinglegacy$getJumpTendency();
   }

   private int parkourMaxGap() {
      return this.pathfindingData().npcpathfindinglegacy$getParkourMaxDist();
   }

   private int chaseJumpInterval() {
      return this.pathfindingData().npcpathfindinglegacy$getChaseJumpInterval();
   }

   private IDataAIPathfinding pathfindingData() {
      return (IDataAIPathfinding)this.npc.ais;
   }

   private double motionX() {
      return this.npc.getDeltaMovement().x;
   }

   private double motionY() {
      return this.npc.getDeltaMovement().y;
   }

   private double motionZ() {
      return this.npc.getDeltaMovement().z;
   }

   private void setMotionX(double x) {
      Vec3 m = this.npc.getDeltaMovement();
      this.npc.setDeltaMovement(x, m.y, m.z);
   }

   private void setMotionY(double y) {
      Vec3 m = this.npc.getDeltaMovement();
      this.npc.setDeltaMovement(m.x, y, m.z);
   }

   private void setMotionZ(double z) {
      Vec3 m = this.npc.getDeltaMovement();
      this.npc.setDeltaMovement(m.x, m.y, z);
   }

   public void applyPostAiMovementLock() {
      boolean jumping = this.jumpTarget != null && this.movementLockTicks > 0 && !this.npc.onGround();
      boolean settling = this.landingSettleTarget != null && this.landingSettleTicks > 0 && this.npc.onGround();
      if (jumping || settling) {
         this.haltMoveHelper();
         this.setMotionX(this.lockedMotionX);
         this.setMotionZ(this.lockedMotionZ);
         this.npc.hasImpulse = true;
         if (jumping) {
            this.npc.setSprinting(true);
            this.ownsSprint = true;
         }
      }
   }
}

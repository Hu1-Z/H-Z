package top.npcpathfindinglegacy.pathfinding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.NpcPathfindingConfig;
import top.npcpathfindinglegacy.NpcPathfindingLegacy;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;
import top.npcpathfindinglegacy.traffic.TrafficController;

public final class EnhancedPathNavigator extends GroundPathNavigation {
   private final EntityNPCInterface npc;
   private final TerrainSampler terrain;
   private final LegacyMovementController legacyMovement;
   private final WallMovementController wallMovement;
   private final GroundMovementController groundMovement;
   private final ParkourRecovery parkourRecovery = new ParkourRecovery();
   private final Map<PlannedRoute.Edge, Long> failedEdges = new HashMap<>();
   private boolean wallMode;
   private boolean trafficFallback;
   private int mode = 1;
   private boolean waitingForLanding;
   private BlockPos requestedTarget;
   private Entity chaseEntity;
   private PlannedRoute activeRoute;
   private BlockPos pendingTarget;
   private BlockPos pendingFinalTarget;
   private BlockPos readyFinalTarget;
   private BlockPos activeFinalTarget;
   private boolean pendingPrefetch;
   private boolean readyPrefetch;
   private GridPos pendingStart;
   private int pendingAccuracy;
   private int pendingTieSeed;
   private RoutePlanner.Settings pendingSettings;
   private CombatTactics pendingTactics;
   private CombatTactics readyTactics;
   private CombatTactics activeTactics;
   private Set<PlannedRoute.Edge> pendingFailures;
   private TerrainSampler.Builder snapshot;
   private Future<PlannedRoute> calculation;
   private PlannedRoute readyRoute;
   private long readyTick;
   private long workStartedTick;
   private int retryTicks;
   private int failedSearches;
   private int recoveryTicks;
   private Vec3 recoveryMotion = Vec3.ZERO;

   public EnhancedPathNavigator(EntityNPCInterface npc, Level level) {
      super(npc, level);
      this.npc = npc;
      this.terrain = new TerrainSampler(npc, level);
      this.legacyMovement = new LegacyMovementController(this, npc);
      this.wallMovement = new WallMovementController(this, npc, this.terrain);
      this.groundMovement = new GroundMovementController(this, npc);
      this.refreshCapabilities();
   }

   public void refreshCapabilities() {
      int newMode = this.npc.ais instanceof IDataAIPathfinding data ? data.npcpathfindinglegacy$getMode() : 1;
      if (this.mode != newMode) {
         this.stop();
         this.mode = newMode;
      }

      this.wallMode = this.mode == 2;
      this.setCanFloat(this.npc.ais != null && this.npc.ais.canSwim);
      this.setCanOpenDoors(this.npc.ais != null && (this.npc.ais.doorInteract == 0 || this.npc.ais.doorInteract == 1));
   }

   public boolean wallMode() {
      return this.wallMode;
   }

   public boolean legacyMode() {
      return this.mode == 1;
   }

   public boolean combatMode() {
      return this.mode == 4;
   }

   public boolean controlledMode() {
      return this.legacyMode() || this.combatMode();
   }

   public boolean controlsJump() {
      return this.waitingForLanding || this.wallMode || this.controlledMode() && this.legacyMovement.busy();
   }

   public boolean trafficDirectMotion() {
      return this.legacyMovement.busy() || this.wallMovement.directMovement() || this.groundMovement.directMovement() || this.recoveryTicks > 0;
   }

   public boolean trafficLockedMotion() {
      return this.legacyMovement.busy() || this.recoveryTicks > 0;
   }

   public boolean maySprint() {
      boolean allowed = !this.wallMode && (this.mode != 3 && this.mode < 5 || ((IDataAIPathfinding)this.npc.ais).npcpathfindinglegacy$getAllowSprint());
      return allowed && this.requestedTarget != null && this.path != null && !this.path.isDone() && !this.waitingForLanding;
   }

   double moveSpeed() {
      return this.speedModifier;
   }

   Entity chaseEntity() {
      return this.chaseEntity;
   }

   BlockPos currentFeetPos() {
      return this.terrain.feetPosition();
   }

   double standY(BlockPos pos) {
      return this.terrain.standY(pos);
   }

   boolean canStand(BlockPos pos) {
      return this.terrain.standable(pos, !this.wallMode);
   }

   boolean isClimbable(BlockPos pos) {
      return this.terrain.ladder(pos);
   }

   private boolean serverThread() {
      return !this.level.isClientSide && this.level.getServer() != null && this.level.getServer().isSameThread();
   }

   public Path createPath(BlockPos target, int accuracy) {
      if (this.serverThread() && target != null && this.terrain.loaded(target)) {
         BlockPos goal = this.terrain.resolveTarget(target, this.wallMode);
         if (TacticsRuntime.redirects(this.npc)) {
            return new EnhancedPathNavigator.DeferredPath(goal, this.currentFeetPos());
         }

         if (this.mode == 7
            && !this.trafficFallback
            && this.activeRoute != null
            && this.path != null
            && !this.path.isDone()
            && sameGoal(this.activeFinalTarget, goal)) {
            return new EnhancedPathNavigator.DeferredPath(goal, this.currentFeetPos());
         }

         BlockPos planningGoal = this.parkourRecovery.returning() ? this.planningTarget() : goal;
         if (!this.parkourRecovery.returning() && this.readyRoute != null && this.readyRoute.target().equals(grid(goal)) && this.readyIsUsable()) {
            return toPath(this.readyRoute);
         }

         this.prepare(planningGoal, accuracy);
         return new EnhancedPathNavigator.DeferredPath(goal, this.currentFeetPos());
      } else {
         return null;
      }
   }

   public Path createPath(Entity entity, int accuracy) {
      if (this.serverThread() && entity != null && !entity.isRemoved()) {
         Path result = this.createPath(this.predictTarget(entity), accuracy);
         return result == null ? null : new EnhancedPathNavigator.EntityQueryPath(result, entity);
      } else {
         return null;
      }
   }

   public Path createPath(BlockPos pos, int accuracy, int range) {
      return this.createPath(pos, accuracy);
   }

   public Path createPath(Set<BlockPos> targets, int accuracy) {
      return this.createPath(targets.stream(), accuracy);
   }

   public Path createPath(Stream<BlockPos> targets, int accuracy) {
      if (!this.serverThread()) {
         return null;
      }

      BlockPos feet = this.currentFeetPos();
      return targets.filter(this.terrain::loaded).min(Comparator.comparingDouble(feet::distSqr)).map(pos -> this.createPath(pos, accuracy)).orElse(null);
   }

   protected Path createPath(Set<BlockPos> targets, int range, boolean offsetUp, int accuracy) {
      return this.createPath(targets, accuracy);
   }

   protected Path createPath(Set<BlockPos> targets, int range, boolean offsetUp, int accuracy, float distance) {
      return this.createPath(targets, accuracy);
   }

   public boolean moveTo(double x, double y, double z, double speed) {
      if (!this.serverThread() || !Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
         return false;
      }

      if (TacticsRuntime.redirects(this.npc)) {
         return true;
      }

      this.chaseEntity = null;
      return this.requestMove(BlockPos.containing(x, y, z), speed);
   }

   public boolean moveTo(Entity entity, double speed) {
      if (!this.serverThread() || entity == null || entity.isRemoved()) {
         return false;
      }

      if (TacticsRuntime.redirects(this.npc)) {
         return true;
      }

      this.chaseEntity = entity;
      return this.requestMove(this.predictTarget(entity), speed);
   }

   public boolean moveTo(Path supplied, double speed) {
      if (!this.serverThread()) {
         return false;
      } else if (TacticsRuntime.redirects(this.npc)) {
         return true;
      } else if (supplied == null) {
         this.stop();
         return false;
      } else {
         this.chaseEntity = supplied instanceof EnhancedPathNavigator.EntityQueryPath query ? query.entity : null;
         return this.requestMove(supplied.getTarget(), speed);
      }
   }

   public void setSpeedModifier(double speed) {
      this.speedModifier = this.normalizeSpeed(speed);
   }

   private double normalizeSpeed(double speed) {
      double normalized = Double.isFinite(speed) ? Mth.clamp(speed, 0.05, 4.0) : 1.0;
      boolean walkingOnly = this.wallMode || (this.mode == 3 || this.mode >= 5) && !((IDataAIPathfinding)this.npc.ais).npcpathfindinglegacy$getAllowSprint();
      return walkingOnly ? Math.min(1.0, normalized) : normalized;
   }

   private boolean requestMove(BlockPos target, double speed) {
      if (this.serverThread() && target != null && this.terrain.loaded(target)) {
         BlockPos goal = this.terrain.resolveTarget(target, this.wallMode);
         boolean changed = this.requestedTarget == null || this.requestedTarget.distSqr(goal) > 4.0;
         this.requestedTarget = goal;
         this.speedModifier = this.normalizeSpeed(speed);
         if (this.combatMode() && this.holdFiringPosition()) {
            return true;
         }

         if (changed) {
            this.failedSearches = 0;
            this.retryTicks = 0;
         }

         if (this.hasArrived()) {
            this.finishNavigation();
            return true;
         } else if (this.controlledMode() && this.legacyMovement.busy()) {
            return true;
         } else {
            goal = this.planningTarget();
            if (this.activeRoute != null
               && this.path != null
               && !this.path.isDone()
               && (this.mode == 7 ? sameGoal(this.activeFinalTarget, goal) : this.activeRoute.target().distanceSquared(grid(goal)) <= 4.0)
               && tacticsCompatible(this.activeTactics, this.combatTactics())) {
               this.prefetchSegment();
               return true;
            } else if (this.readyRoute != null
               && (this.mode == 7 ? sameGoal(this.readyFinalTarget, goal) : this.readyRoute.target().equals(grid(goal)))
               && this.readyIsUsable()) {
               this.install(this.readyRoute);
               this.readyRoute = null;
               return true;
            } else {
               this.prepare(goal, 0);
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private RoutePlanner.Settings settings() {
      IDataAIPathfinding data = (IDataAIPathfinding)this.npc.ais;
      return new RoutePlanner.Settings(
         this.trafficFallback && this.mode >= 5 ? 3 : this.mode,
         data.npcpathfindinglegacy$getWalkTendency(),
         data.npcpathfindinglegacy$getJumpTendency(),
         data.npcpathfindinglegacy$getParkourMaxDist(),
         NpcPathfindingConfig.maxDropHeight,
         NpcPathfindingConfig.maxSearchNodes
      );
   }

   private void prepare(BlockPos target, int accuracy) {
      this.prepareFrom(this.currentFeetPos(), target, accuracy, false);
   }

   private static boolean sameGoal(BlockPos previous, BlockPos current) {
      return previous != null && previous.distSqr(current) <= 4.0;
   }

   private void prefetchSegment() {
      if (this.mode == 7
         && !this.trafficFallback
         && this.activeRoute != null
         && this.requestedTarget != null
         && this.readyRoute == null
         && sameGoal(this.activeFinalTarget, this.requestedTarget)) {
         GridPos end = this.activeRoute.steps().get(this.activeRoute.steps().size() - 1).position();
         if (!end.equals(grid(this.requestedTarget))) {
            this.prepareFrom(block(end), this.requestedTarget, 0, true);
         }
      }
   }

   private void prepareFrom(BlockPos start, BlockPos target, int accuracy, boolean prefetch) {
      if (this.serverThread() && this.retryTicks <= 0 && !this.waitingForLanding) {
         RoutePlanner.Settings current = this.settings();
         CombatTactics currentTactics = this.combatTactics();
         if (this.pendingTarget == null
            || this.pendingPrefetch
            || prefetch
            || !TacticsRuntime.active(this.npc)
            || !current.equals(this.pendingSettings)
            || !tacticsCompatible(this.pendingTactics, currentTactics)) {
            if (this.pendingTarget == null
               || !sameGoal(this.pendingFinalTarget, target)
               || !current.equals(this.pendingSettings)
               || this.pendingPrefetch != prefetch && !this.pendingStart.equals(grid(start))
               || prefetch && !this.pendingStart.equals(grid(start))
               || !tacticsCompatible(this.pendingTactics, currentTactics)) {
               this.cancelWork();
               this.readyRoute = null;
               if (PathComputationBudget.tryAcquire(this.level) && AsyncPathService.beginSnapshot()) {
                  try {
                     this.pendingTarget = this.mode == 7 && !this.trafficFallback
                        ? this.terrain.resolveTarget(block(SegmentedPlanning.nextGoal(grid(start), grid(target))), false)
                        : target.immutable();
                     this.pendingFinalTarget = target.immutable();
                     this.pendingPrefetch = prefetch;
                     this.pendingStart = grid(start);
                     this.pendingAccuracy = Math.max(0, Math.min(4, accuracy));
                     this.pendingTieSeed = this.chaseEntity == null && !TacticsRuntime.active(this.npc) ? 0 : this.npc.getRandom().nextInt();
                     this.pendingSettings = current;
                     this.pendingTactics = currentTactics;
                     this.failedEdges.entrySet().removeIf(entry -> entry.getValue() <= this.level.getGameTime());
                     this.pendingFailures = Set.copyOf(this.failedEdges.keySet());
                     this.snapshot = this.terrain.begin(start, this.pendingTarget);
                     this.workStartedTick = this.level.getGameTime();
                  } catch (RuntimeException error) {
                     AsyncPathService.endSnapshot();
                     this.pendingTarget = null;
                     this.retryTicks = 20;
                     NpcPathfindingLegacy.LOG.warn("Cannot capture NPC terrain", error);
                  }
               } else {
                  this.retryTicks = 2;
               }
            }
         }
      }
   }

   private void pollWork() {
      if (this.pendingTarget != null) {
         if (!this.settings().equals(this.pendingSettings)
            || !tacticsCompatible(this.pendingTactics, this.combatTactics())
            || this.mode == 7
               && this.requestedTarget != null
               && !sameGoal(this.pendingFinalTarget, this.requestedTarget)
               && (!TacticsRuntime.active(this.npc) || this.pendingPrefetch)
            || this.level.getGameTime() - this.workStartedTick > (this.snapshot != null ? 800 : 200)) {
            this.cancelWork();
            this.retryTicks = 2;
         } else if (this.snapshot != null) {
            int count = PathComputationBudget.acquireSnapshotBlocks(this.level);
            if (count != 0) {
               try {
                  if (!this.snapshot.capture(count)) {
                     return;
                  }

                  TerrainSnapshot input = this.snapshot.freeze();
                  this.snapshot = null;
                  AsyncPathService.endSnapshot();
                  this.calculation = AsyncPathService.submit(
                     input,
                     this.pendingSettings,
                     this.pendingStart,
                     grid(this.pendingTarget),
                     this.pendingAccuracy,
                     this.pendingFailures,
                     this.pendingTactics,
                     this.pendingTieSeed
                  );
                  if (this.calculation == null) {
                     this.cancelWork();
                     this.retryTicks = 4;
                  }
               } catch (RuntimeException error) {
                  this.cancelWork();
                  this.retryTicks = 20;
                  NpcPathfindingLegacy.LOG.warn("Cannot sample NPC terrain", error);
               }
            }
         } else if (this.calculation != null && this.calculation.isDone()) {
            try {
               PlannedRoute result = this.calculation.get();
               if (result != null && result.steps().size() >= 2) {
                  this.readyRoute = result;
                  this.readyTactics = this.pendingTactics;
                  this.readyTick = this.level.getGameTime();
                  this.readyFinalTarget = this.pendingFinalTarget;
                  this.readyPrefetch = this.pendingPrefetch;
               } else {
                  this.failedSearches++;
                  this.retryTicks = Math.min(60, 6 + this.failedSearches * 4);
               }
            } catch (CancellationException ignored) {
               this.retryTicks = 2;
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               this.retryTicks = 20;
            } catch (ExecutionException error) {
               this.failedSearches++;
               this.retryTicks = 20;
               NpcPathfindingLegacy.LOG.warn("NPC route calculation failed", error.getCause());
            } finally {
               this.calculation = null;
               this.pendingTarget = null;
               this.pendingFinalTarget = null;
               this.pendingFailures = null;
            }
         }
      }
   }

   private boolean readyIsUsable() {
      return this.readyRoute != null
         && this.level.getGameTime() - this.readyTick <= (this.readyPrefetch ? 200 : 40)
         && this.readyRoute.steps().get(0).position().equals(grid(this.currentFeetPos()))
         && tacticsCompatible(this.readyTactics, this.combatTactics())
         && this.routeIsValid(this.readyRoute);
   }

   private boolean routeIsValid(PlannedRoute route) {
      for (PlannedRoute.Step step : route.steps()) {
         BlockPos pos = block(step.position());
         boolean valid = step.action() == PlannedRoute.Action.WALL
            ? this.terrain.bodyClear(pos) && (this.terrain.wallDirection(pos) != null || this.terrain.standable(pos, false))
            : this.terrain.standable(pos, !this.wallMode);
         if (!valid) {
            return false;
         }
      }

      return true;
   }

   private void install(PlannedRoute route) {
      this.path = toPath(route);
      this.activeRoute = route;
      this.failedSearches = 0;
      this.trafficFallback = false;
      this.activeTactics = this.readyTactics;
      this.activeFinalTarget = this.readyFinalTarget;
   }

   private BlockPos planningTarget() {
      return block(this.parkourRecovery.target(grid(this.requestedTarget)));
   }

   private void finishReturn() {
      this.parkourRecovery.returned();
      this.path = null;
      this.activeRoute = null;
      this.readyRoute = null;
      this.cancelWork();
      this.legacyMovement.reset();
      this.retryTicks = 0;
      this.failedSearches = 0;
      this.haltMovement();
   }

   public void tick() {
      if (this.serverThread()) {
         if (this.npc.isAlive() && !this.npc.isRemoved()) {
            this.tick++;
            if (this.retryTicks > 0) {
               this.retryTicks--;
            }

            this.pollWork();
            if (this.requestedTarget != null) {
               if (this.chaseEntity != null) {
                  if (this.chaseEntity.isRemoved() || !this.chaseEntity.isAlive()) {
                     this.stop();
                     return;
                  }

                  this.requestedTarget = this.terrain.resolveTarget(this.predictTarget(this.chaseEntity), this.wallMode);
               }

               if (!this.combatMode() || !this.holdFiringPosition()) {
                  if (this.hasArrived()) {
                     this.finishNavigation();
                  } else if (TrafficController.holdNavigation(this.npc)) {
                     this.haltMovement();
                  } else if (!this.controlledMode() || !this.legacyMovement.tick()) {
                     if (this.waitingForLanding) {
                        if (!this.npc.onGround()) {
                           this.haltMovement();
                           return;
                        }

                        this.waitingForLanding = false;
                     }

                     if (this.parkourRecovery.returning() && this.arrivedAt(this.planningTarget(), 0.1)) {
                        this.finishReturn();
                     }

                     if (this.recoveryTicks > 0) {
                        this.applyRecovery();
                     } else {
                        if (this.readyRoute != null) {
                           boolean targetMatches = this.mode == 7 && !this.trafficFallback
                              ? sameGoal(this.readyFinalTarget, this.planningTarget())
                              : this.readyRoute.target().distanceSquared(grid(this.planningTarget())) <= 4.0;
                           if (!targetMatches && (!TacticsRuntime.active(this.npc) || this.readyPrefetch)
                              || !this.readyIsUsable()
                              || this.readyPrefetch && this.path != null && !this.path.isDone()) {
                              if (!targetMatches || this.level.getGameTime() - this.readyTick > (this.readyPrefetch ? 200 : 40) || !this.readyPrefetch) {
                                 this.readyRoute = null;
                              }
                           } else {
                              this.install(this.readyRoute);
                              this.readyRoute = null;
                           }
                        }

                        if (this.path != null && !this.path.isDone()) {
                           if (!this.nextStepValid()) {
                              this.recoverJump(null, null);
                           } else {
                              this.prefetchSegment();
                              this.followRoute();
                              if (this.path != null && !this.path.isDone()) {
                                 if (this.wallMode) {
                                    this.wallMovement.follow();
                                 } else if (this.mode != 3 && this.mode < 5) {
                                    if (this.combatMode() && this.nextAction() != PlannedRoute.Action.PARKOUR && this.nextAction() != PlannedRoute.Action.STEP) {
                                       this.groundMovement.follow();
                                    } else {
                                       if (this.combatMode()) {
                                          this.groundMovement.reset();
                                       }

                                       Vec3 next = this.nextPosition();
                                       this.npc.getMoveControl().setWantedPosition(next.x, next.y, next.z, this.speedModifier);
                                       this.legacyMovement.applyEnhancedMovement();
                                    }
                                 } else {
                                    this.groundMovement.follow();
                                 }
                              }
                           }
                        } else if (this.failedSearches >= 8 && this.retryTicks == 0) {
                           this.finishNavigation();
                        } else {
                           this.activeRoute = null;
                           this.prepare(this.planningTarget(), 0);
                           this.haltMovement();
                        }
                     }
                  }
               }
            }
         } else {
            this.stop();
         }
      }
   }

   private boolean nextStepValid() {
      BlockPos pos = this.path.getNextNodePos();
      if (this.mode == 5
         && this.nextAction() == PlannedRoute.Action.WALK
         && pos.distSqr(this.currentFeetPos()) > 2.0
         && !this.terrain.groundLineClear(this.npc.position(), this.nextPosition())) {
         return false;
      } else {
         return this.nextAction() == PlannedRoute.Action.WALL
            ? this.terrain.bodyClear(pos) && (this.terrain.wallDirection(pos) != null || this.terrain.standable(pos, false))
            : this.terrain.standable(pos, !this.wallMode);
      }
   }

   private void followRoute() {
      while (this.path != null && !this.path.isDone()) {
         Vec3 next = this.nextPosition();
         double dx = this.npc.getX() - next.x;
         double dz = this.npc.getZ() - next.z;
         boolean returningToTakeoff = this.parkourRecovery.returning() && this.path.getNextNodePos().equals(this.planningTarget());
         double radiusSquared = returningToTakeoff ? 0.01 : 0.09;
         if (dx * dx + dz * dz > radiusSquared || Math.abs(this.npc.getBoundingBox().minY - next.y) > 0.35) {
            return;
         }

         if (!this.wallMode && this.nextAction() == PlannedRoute.Action.PARKOUR && !this.npc.onGround()) {
            return;
         }

         this.path.advance();
      }

      this.wallMovement.reset();
      if (this.activeRoute != null && this.activeRoute.reached() && this.activeRoute.target().equals(grid(this.planningTarget()))) {
         if (this.parkourRecovery.returning()) {
            this.finishReturn();
         } else {
            this.finishNavigation();
         }
      }
   }

   Vec3 nextPosition() {
      BlockPos pos = this.path.getNextNodePos();
      return new Vec3(pos.getX() + 0.5, this.nextAction() == PlannedRoute.Action.WALL ? pos.getY() : this.standY(pos), pos.getZ() + 0.5);
   }

   PlannedRoute.Action nextAction() {
      int index = this.path == null ? -1 : this.path.getNextNodeIndex();
      return this.activeRoute != null && index >= 0 && index < this.activeRoute.steps().size()
         ? this.activeRoute.steps().get(index).action()
         : PlannedRoute.Action.WALK;
   }

   public BlockPos getTargetPos() {
      return this.requestedTarget != null ? this.planningTarget() : this.pendingTarget;
   }

   public void recomputePath() {
      if (this.serverThread() && this.requestedTarget != null) {
         this.cancelWork();
         this.readyRoute = null;
         if (!this.legacyMovement.busy()) {
            this.path = null;
            this.activeRoute = null;
         }

         this.retryTicks = 0;
         this.prepare(this.planningTarget(), 0);
      }
   }

   public void trafficReplan() {
      if (this.serverThread() && this.requestedTarget != null) {
         this.trafficFallback = true;
         this.recomputePath();
      }
   }

   public boolean isDone() {
      return this.requestedTarget == null && (this.path == null || this.path.isDone());
   }

   private boolean hasArrived() {
      return this.requestedTarget != null && (!this.controlledMode() || !this.legacyMovement.busy()) && (this.npc.onGround() || this.npc.isInWater())
         ? this.arrivedAt(this.requestedTarget, this.controlledMode() ? 0.1 : 0.8)
         : false;
   }

   private boolean arrivedAt(BlockPos target, double radius) {
      if (!this.npc.onGround() && !this.npc.isInWater()) {
         return false;
      }

      double dx = this.npc.getX() - target.getX() - 0.5;
      double dz = this.npc.getZ() - target.getZ() - 0.5;
      return dx * dx + dz * dz <= radius * radius && Math.abs(this.npc.getBoundingBox().minY - this.standY(target)) < 0.35;
   }

   private void finishNavigation() {
      this.stop();
   }

   public void stop() {
      this.trafficFallback = false;
      super.stop();
      this.requestedTarget = null;
      this.chaseEntity = null;
      this.activeRoute = null;
      this.readyRoute = null;
      this.pendingFinalTarget = null;
      this.readyFinalTarget = null;
      this.activeFinalTarget = null;
      this.activeTactics = null;
      this.readyTactics = null;
      this.cancelWork();
      this.retryTicks = 0;
      this.failedSearches = 0;
      this.recoveryTicks = 0;
      this.failedEdges.clear();
      this.waitingForLanding = false;
      this.parkourRecovery.reset();
      if (this.legacyMovement != null) {
         this.legacyMovement.reset();
      }

      if (this.wallMovement != null) {
         this.wallMovement.reset();
      }

      if (this.groundMovement != null) {
         this.groundMovement.reset();
      }

      if (this.npc != null && !this.level.isClientSide) {
         this.haltMovement();
      }
   }

   private void cancelWork() {
      if (this.snapshot != null) {
         this.snapshot = null;
         AsyncPathService.endSnapshot();
      }

      AsyncPathService.cancel(this.calculation);
      this.calculation = null;
      this.pendingTarget = null;
      this.pendingFinalTarget = null;
      this.pendingFailures = null;
   }

   void recoverJump(BlockPos takeoff, BlockPos landing) {
      if (takeoff != null && landing != null) {
         this.parkourRecovery.failed(grid(takeoff));
         if (this.failedEdges.size() >= 32) {
            this.failedEdges.clear();
         }

         this.failedEdges.put(new PlannedRoute.Edge(grid(takeoff), grid(landing)), this.level.getGameTime() + 80L);
      }

      this.cancelWork();
      this.readyRoute = null;
      this.path = null;
      this.activeRoute = null;
      this.legacyMovement.reset();
      this.wallMovement.reset();
      this.groundMovement.reset();
      this.retryTicks = 2;
      this.haltMovement();
      this.npc.setDeltaMovement(0.0, this.npc.getDeltaMovement().y, 0.0);
      this.waitingForLanding = !this.npc.onGround();
      if (!this.waitingForLanding && !this.parkourRecovery.returning()) {
         for (int[] d : TerrainSnapshot.HORIZONTAL) {
            BlockPos side = this.currentFeetPos().offset(d[0], 0, d[1]);
            if (this.terrain.standable(side, false)) {
               this.recoveryMotion = new Vec3(d[0] * 0.12, 0.0, d[1] * 0.12);
               this.recoveryTicks = 5;
               break;
            }
         }
      }
   }

   private void applyRecovery() {
      this.recoveryTicks--;
      this.haltMovement();
      this.npc.setDeltaMovement(this.recoveryMotion.x, this.npc.getDeltaMovement().y, this.recoveryMotion.z);
      this.npc.hasImpulse = true;
      if (this.recoveryTicks == 0) {
         this.retryTicks = 0;
      }
   }

   void haltMovement() {
      this.npc.getMoveControl().setWantedPosition(this.npc.getX(), this.npc.getY(), this.npc.getZ(), 0.0);
      this.npc.setZza(0.0F);
      this.npc.setXxa(0.0F);
      this.npc.setJumping(false);
      this.npc.setSprinting(false);
   }

   public void applyPostAiMovementLock() {
      if (this.serverThread()) {
         if (!TrafficController.overridesMovement(this.npc)) {
            if (this.wallMode) {
               this.wallMovement.applyPostAiMovement();
            } else if (this.mode != 3 && this.mode < 5 && (!this.combatMode() || this.legacyMovement.busy())) {
               if (this.recoveryTicks > 0) {
                  this.haltMovement();
                  this.npc.setDeltaMovement(this.recoveryMotion.x, this.npc.getDeltaMovement().y, this.recoveryMotion.z);
                  this.npc.hasImpulse = true;
               } else {
                  this.legacyMovement.applyPostAiMovementLock();
               }
            } else {
               this.groundMovement.applyPostAiMovement();
            }

            if (!this.maySprint()) {
               this.npc.setSprinting(false);
            }
         }
      }
   }

   private BlockPos predictTarget(Entity entity) {
      BlockPos feet = this.terrain.feetPosition(entity);
      Vec3 lead = entity.getDeltaMovement().scale(4.0);
      double horizontal = Math.sqrt(lead.x * lead.x + lead.z * lead.z);
      double scale = horizontal > 4.0 ? 4.0 / horizontal : 1.0;
      BlockPos predicted = BlockPos.containing(entity.getX() + lead.x * scale, feet.getY(), entity.getZ() + lead.z * scale);
      return !entity.onGround()
            || this.terrain.standable(predicted, !this.wallMode) && !(Math.abs(this.standY(predicted) - entity.getBoundingBox().minY) > 0.35)
         ? predicted
         : feet;
   }

   private CombatTactics combatTactics() {
      if (this.combatMode() && !this.parkourRecovery.returning() && !TacticsRuntime.active(this.npc) && !TacticsRuntime.noTactic(this.npc)) {
         Entity threat = this.npc.getTarget();
         if (threat != null && threat.isAlive() && !threat.isRemoved()) {
            boolean retreat = this.npc.ais.onAttack == 1 || this.npc.ais.onAttack == 2;
            if (retreat) {
               return new CombatTactics(grid(this.terrain.feetPosition(threat)), true, 0.0, 0.0);
            } else if (this.npc.ais.onAttack == 0 && this.chaseEntity == threat && this.npc.inventory.getProjectile() != null) {
               double maxRange = Math.min(32, this.npc.stats.ranged.getRange()) * 0.9;
               double minRange = Math.min(maxRange * 0.6, Math.max(2, this.npc.stats.ranged.getMeleeRange() + 1));
               return maxRange <= 1.0 ? null : new CombatTactics(grid(this.terrain.feetPosition(threat)), false, minRange, maxRange);
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static boolean tacticsCompatible(CombatTactics previous, CombatTactics current) {
      return previous != null && current != null
         ? previous.retreat() == current.retreat()
            && previous.minimumRange() == current.minimumRange()
            && previous.maximumRange() == current.maximumRange()
            && previous.threat().distanceSquared(current.threat()) <= 4.0
         : previous == current;
   }

   private boolean holdFiringPosition() {
      if (this.npc.onGround() && !this.legacyMovement.busy() && !this.parkourRecovery.returning()) {
         CombatTactics tactics = this.combatTactics();
         if (tactics != null && tactics.ranged()) {
            double distance = Math.sqrt(this.npc.distanceToSqr(this.chaseEntity));
            if (!(distance < tactics.minimumRange()) && !(distance > tactics.maximumRange()) && this.npc.getSensing().hasLineOfSight(this.chaseEntity)) {
               this.cancelWork();
               this.readyRoute = null;
               this.path = null;
               this.activeRoute = null;
               this.haltMovement();
               this.npc.setDeltaMovement(0.0, this.npc.getDeltaMovement().y, 0.0);
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static GridPos grid(BlockPos pos) {
      return new GridPos(pos.getX(), pos.getY(), pos.getZ());
   }

   private static BlockPos block(GridPos pos) {
      return new BlockPos(pos.x(), pos.y(), pos.z());
   }

   private static Path toPath(PlannedRoute route) {
      ArrayList<Node> nodes = new ArrayList<>();

      for (PlannedRoute.Step step : route.steps()) {
         GridPos pos = step.position();
         nodes.add(new Node(pos.x(), pos.y(), pos.z()));
      }

      return new Path(nodes, block(route.target()), route.reached());
   }

   private static final class DeferredPath extends Path {
      DeferredPath(BlockPos target, BlockPos start) {
         super(List.of(new Node(start.getX(), start.getY(), start.getZ())), target, false);
      }
   }

   private static final class EntityQueryPath extends Path {
      final Entity entity;

      EntityQueryPath(Path query, Entity entity) {
         super(copyNodes(query), query.getTarget(), query.canReach());
         this.entity = entity;
      }

      private static ArrayList<Node> copyNodes(Path query) {
         ArrayList<Node> nodes = new ArrayList<>(query.getNodeCount());

         for (int i = 0; i < query.getNodeCount(); i++) {
            nodes.add(query.getNode(i));
         }

         return nodes;
      }
   }
}

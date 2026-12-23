package dev.rilith.swinginglanterns.client.render;

import dev.rilith.swinginglanterns.SwingingLanterns;
import dev.rilith.swinginglanterns.api.SwingEvent;
import dev.rilith.swinginglanterns.api.SwingListener;
import dev.rilith.swinginglanterns.client.addon.AddonBodies;
import dev.rilith.swinginglanterns.client.compat.aurora.AuroraWallLanterns;
import dev.rilith.swinginglanterns.client.util.AddonSwingMath;
import dev.rilith.swinginglanterns.client.util.ClientWallLanterns;
import dev.rilith.swinginglanterns.client.util.CreateCompatClientHelper;
import dev.rilith.swinginglanterns.client.util.FreeChainColumns;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.client.util.LanternRenderClock;
import dev.rilith.swinginglanterns.config.LanternConfig;
import dev.rilith.swinginglanterns.physics.LanternAssemblyMapping;
import dev.rilith.swinginglanterns.physics.LanternCollisionMath;
import dev.rilith.swinginglanterns.physics.LanternEntityCollisionProbe;
import dev.rilith.swinginglanterns.physics.LanternExplosionBurstQueue;
import dev.rilith.swinginglanterns.physics.LanternFrameTransform;
import dev.rilith.swinginglanterns.physics.LanternHandHitQueue;
import dev.rilith.swinginglanterns.physics.LanternHitForce;
import dev.rilith.swinginglanterns.physics.LanternNeighbourRegistry;
import dev.rilith.swinginglanterns.physics.LanternPhysicsDebug;
import dev.rilith.swinginglanterns.physics.LanternPhysicsMath;
import dev.rilith.swinginglanterns.physics.LanternPhysicsTuning;
import dev.rilith.swinginglanterns.physics.LanternPhysicsTuningCache;
import dev.rilith.swinginglanterns.physics.LanternRemoteSwingCooldown;
import dev.rilith.swinginglanterns.physics.LanternServerSwingQueue;
import dev.rilith.swinginglanterns.physics.LanternSimulationClock;
import dev.rilith.swinginglanterns.physics.LanternWindForce;
import dev.rilith.swinginglanterns.physics.LanternXpbdSolver;
import dev.rilith.swinginglanterns.registry.AddonSwingEvents;
import dev.rilith.swinginglanterns.util.LanternChainHelper;
import dev.rilith.swinginglanterns.util.LanternPlayerCollisionControl;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

final class LanternCollisionPhysics {
   private static final double ENTITY_COLLISION_MAX_LANTERN_IMPULSE = 0.14;
   private static final double PROJECTILE_SWEEP_PADDING = 4.0;
   private static final double PROJECTILE_SWEEP_MAX_IMPULSE = 0.32;
   private static final double STRUCK_TWIST_PER_TORQUE = 4.0;
   private static final double MAX_STRUCK_TWIST_KICK = 0.12;
   private static final double MAX_STRUCK_TWIST_VELOCITY = 0.3;
   private static final double MAX_STRUCK_TWIST = Math.toRadians(45.0);
   private static final double STRUCK_TWIST_STIFFNESS = Math.pow(Math.PI / 14, 2.0);
   private static final double STRUCK_TWIST_DAMPING = 0.053855874061539306;
   private static long projectileCacheTick = Long.MIN_VALUE;
   private static long diagnosticHeaderTick = Long.MIN_VALUE;
   private static final double DIAGNOSTIC_NEAR_DISTANCE = 3.0;
   private static final double VANISH_LOOKAHEAD_TICKS = 3.0;
   private static final double VANISH_LOOKAHEAD_MAX_BLOCKS = 1.5;
   private static Level projectileCacheLevel;
   private static List<Entity> projectileCache = List.of();
   private static final Map<Integer, double[]> LAST_SEEN_PROJECTILES = new HashMap<>();
   private static List<double[]> vanishedProjectiles = List.of();
   private static final Set<Integer> CREDITED_PROJECTILES = new HashSet<>();
   private static final int COLLISION_COOLDOWN_TICKS = 2;
   private static final float BLOCK_HIT_IMPULSE = 3.55F;
   private static final float PENDULUM_GRAVITY = 1.36F;
   private static final float PENDULUM_DAMPING = 0.058F;
   private static final float CHAIN_VELOCITY_TO_RELATIVE_LAG = 0.043F;
   private static final float LANTERN_RELATIVE_DAMPING_MULTIPLIER = 0.96F;
   private static final float CHAIN_CAPSULE_RADIUS = 0.055F;
   private static final double NEIGHBOUR_REACH_MARGIN = 0.5;
   private static final float LANTERN_NEIGHBOUR_RESTITUTION = 0.05F;
   private static final float LANTERN_NEIGHBOUR_FRICTION = 0.3F;
   private static final float ENVIRONMENT_RESTITUTION = 0.08F;
   private static final float ENVIRONMENT_FRICTION = 0.22F;
   private static final float MOVING_FRAME_AIR_DRAG = 0.038F;
   private static final double MOVING_FRAME_AWAKE_SPEED_SQ = 4.0E-4;
   private static final float MAX_FRAME_FORCE_TILT = 38.0F;
   private static final float MOVING_FRAME_ACCELERATION_SMOOTHING = 0.38F;
   private static final float COLLIDER_CHECK_SKIP_ANGLE = 0.35F;
   private static final float COLLIDER_CHECK_SKIP_SPEED = 0.07F;
   private static final float COLLIDER_CHECK_MEDIUM_ANGLE = 12.0F;
   private static final float COLLIDER_CHECK_MEDIUM_SPEED = 2.4F;
   private static final float IDLE_ANGLE_EPSILON = 8.0E-4F;
   private static final float IDLE_SPEED_EPSILON = 0.0015F;
   private static final float COLLIDER_CHECK_SKIP_ANGLE_SQ = 0.122499995F;
   private static final float COLLIDER_CHECK_SKIP_SPEED_SQ = 0.0049F;
   private static final float COLLIDER_CHECK_MEDIUM_ANGLE_SQ = 144.0F;
   private static final float COLLIDER_CHECK_MEDIUM_SPEED_SQ = 5.76F;
   private static final float IDLE_ANGLE_EPSILON_SQ = 6.3999994E-7F;
   private static final float IDLE_SPEED_EPSILON_SQ = 2.25E-6F;
   private static final float BOX_MAX_EPSILON = 1.0E-7F;
   private static final float WIND_SUPPRESSION_DECAY_PER_TICK = 0.02F;
   private static final float WIND_SUPPRESSION_FROM_HAND_HIT = 0.98F;
   private static final float WIND_SUPPRESSION_FROM_COLLISION_MIN = 0.3F;
   private static final float WIND_SUPPRESSION_FROM_COLLISION_MAX = 0.72F;
   private static final float HAND_HIT_LIMITER_RELAX_DECAY_PER_TICK = 0.03F;
   private static final float HAND_HIT_OSCILLATION_DECAY_PER_TICK = 0.0055F;
   private static final float HAND_HIT_DAMPING_MIN_SCALE = 0.3F;
   private static final float HAND_HIT_RELATIVE_DAMPING_MIN_SCALE = 0.28F;
   private static final int PLAYER_COLLISION_RELEASE_TICKS = 8;
   private static final double MAX_ENTITY_TICK_DELTA = 8.0;
   private static final double PHYSICS_LOD_NEAR_DISTANCE_SQ = 144.0;
   private static final double PHYSICS_LOD_MID_DISTANCE_SQ = 400.0;
   private static final double PHYSICS_LOD_FAR_DISTANCE_SQ = 900.0;
   private static final double PHYSICS_LOD_CULL_DISTANCE_SQ = 2116.0;
   private static final int COLLISION_SAMPLE_INTERVAL_NEAR = 1;
   private static final int COLLISION_SAMPLE_INTERVAL_MID = 2;
   private static final int COLLISION_SAMPLE_INTERVAL_FAR = 3;
   private static final int COLLISION_SAMPLE_INTERVAL_CULL = 5;
   private static final int PHYSICS_WAKE_TICKS = 140;
   private static final float PHYSICS_WAKE_ANGLE_THRESHOLD = 0.16F;
   private static final float PHYSICS_WAKE_SPEED_THRESHOLD = 0.045F;
   private static final float PHYSICS_WAKE_ANGLE_THRESHOLD_SQ = 0.0256F;
   private static final float PHYSICS_WAKE_SPEED_THRESHOLD_SQ = 0.002025F;
   private static final float COLLISION_ACTIVE_ANGLE_THRESHOLD = 4.0F;
   private static final float COLLISION_ACTIVE_SPEED_THRESHOLD = 0.9F;
   private static final float COLLISION_ACTIVE_ANGLE_THRESHOLD_SQ = 16.0F;
   private static final float COLLISION_ACTIVE_SPEED_THRESHOLD_SQ = 0.80999994F;
   private static final int PROJECTILE_IMPACT_MAX_AGE_TICKS = 6;
   private static final LanternPhysicsTuning DEFAULT_PHYSICS_TUNING = new LanternPhysicsTuning(3.55F, 1.36F, 0.058F, 0.043F, 0.96F, 0.0055F, 0.3F, 0.28F, 140);
   private static final LanternPhysicsTuningCache PHYSICS_TUNING_CACHE = new LanternPhysicsTuningCache(DEFAULT_PHYSICS_TUNING);
   private static final double HANGER_NODE_MASS_PER_BODY_MASS = 0.5;
   private static final double STATIC_LOD_BASE_DISTANCE = 64.0;
   private static final Set<String> REPORTED_LEVELS = Collections.newSetFromMap(new WeakHashMap<>());
   private static final LanternNeighbourRegistry NEIGHBOURS = new LanternNeighbourRegistry();
   private static long lastNeighbourFrameStamp = Long.MIN_VALUE;
   private static final List<LanternNeighbourRegistry.Entry> NEIGHBOUR_SCRATCH = new ArrayList<>();
   private static final LanternCollisionMath.Contact NEIGHBOUR_CONTACT = new LanternCollisionMath.Contact();
   private static final double[] WORLD_POINT_SCRATCH = new double[3];
   private static final double[] NEIGHBOUR_ANCHOR_SCRATCH = new double[3];

   private LanternCollisionPhysics() {
   }

   static void updateFromEntityCollisions(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, double renderTimeTicks, long worldTime
   ) {
      float forceMultiplier = getPassiveImpactForceMultiplier();
      LanternPhysicsTuning tuning = getPhysicsTuning();
      state.solver.ensureTopology(chainCount);
      state.synchronizeFromSolver();
      publishNeighbourCapsules(state, pos, chainCount);
      LanternPhysicsDebug.offerSubject(pos.asLong(), chainCount, state.frameVirtualWorld() != null || state.frameTransform != null);
      LanternPhysicsDebug.beginUpdate();
      boolean hadImpulseThisFrame = false;
      boolean storedProjectileImpact = applyStoredProjectileImpact(world, pos, state, chainCount, forceMultiplier, worldTime, tuning.wakeTicks());
      if (storedProjectileImpact) {
         hadImpulseThisFrame = true;
      }

      if (applyContraptionExplosionBursts(world, pos, state, chainCount, forceMultiplier, worldTime, tuning.wakeTicks())) {
         hadImpulseThisFrame = true;
      }

      boolean serverSwingPending = state.body.serverAuthoredSwings() && LanternServerSwingQueue.hasPending(pos.asLong());
      double cameraDistanceSq = getCameraDistanceSq(state, pos);
      reportLevelOnce(world, state);
      boolean lodDistanceIsMeaningful = Double.isFinite(state.worldAnchorX) || Minecraft.getInstance() == null || world == Minecraft.getInstance().level;
      if (lodDistanceIsMeaningful
         && !hadImpulseThisFrame
         && !serverSwingPending
         && cameraDistanceSq > getStaticLodDistanceSq()
         && !state.playerCollisionLatched) {
         if (getCombinedAngleMagnitudeSq(state) > 6.3999994E-7F || getCombinedVelocityMagnitudeSq(state) > 2.25E-6F) {
            clearMicroMotion(state);
         }

         state.simulationClock.synchronize(renderTimeTicks);
      } else if (lodDistanceIsMeaningful
         && !hadImpulseThisFrame
         && !serverSwingPending
         && cameraDistanceSq > 2116.0
         && !state.playerCollisionLatched
         && isSimulationIdle(state)) {
         clearMicroMotion(state);
         state.simulationClock.synchronize(renderTimeTicks);
      } else {
         int substeps = state.simulationClock.advance(renderTimeTicks);
         boolean sleeping = !isPhysicsForcedAwake(state, worldTime) && !state.playerCollisionLatched && isSimulationIdle(state) && !serverSwingPending;
         if (sleeping) {
            if (!tryWakeFromSleepingPlayerContact(world, pos, state, chainCount, forceMultiplier, worldTime, tuning.wakeTicks())) {
               clearMicroMotion(state);
               state.simulationClock.synchronize(renderTimeTicks);
               return;
            }

            hadImpulseThisFrame = true;
         }

         if (!storedProjectileImpact) {
            Level projectileLevel = (Level)(Minecraft.getInstance() != null && Minecraft.getInstance().level != null ? Minecraft.getInstance().level : world);
            List<Entity> projectiles = projectilesThisTick(projectileLevel, worldTime);
            if ((!projectiles.isEmpty() || !vanishedProjectiles.isEmpty()) && state.lastProjectileSweepTick != worldTime) {
               state.lastProjectileSweepTick = worldTime;
               if (isProjectileDiagnosticsEnabled() && diagnosticHeaderTick != worldTime) {
                  diagnosticHeaderTick = worldTime;
                  SwingingLanterns.LOGGER
                     .info("[SL-PROJ] t={} proiettili={} passThrough={}", new Object[]{worldTime, projectiles.size(), isPassThroughActive()});
               }

               if (resetProbeForProjectiles(state, chainCount, pos, forceMultiplier)
                  && applyProjectileSweeps(world, pos, state, chainCount, forceMultiplier, worldTime, tuning.wakeTicks(), projectiles)) {
                  hadImpulseThisFrame = true;
               }
            }
         }

         int collisionSampleInterval = getCollisionSampleIntervalTicks(state, chainCount, cameraDistanceSq);
         long ticksSinceSample = state.lastCollisionSampleTick == Long.MIN_VALUE ? Long.MAX_VALUE : Math.max(0L, worldTime - state.lastCollisionSampleTick);
         if (ticksSinceSample >= collisionSampleInterval) {
            int elapsedTicks = state.lastCollisionSampleTick == Long.MIN_VALUE ? collisionSampleInterval : (int)Math.max(1L, ticksSinceSample);
            state.lastCollisionSampleTick = worldTime;
            if (state.playerCollisionLatched && worldTime - state.lastPlayerCollisionTick > 8L) {
               state.playerCollisionLatched = false;
            }

            if (state.collisionCooldownTicks > 0) {
               state.collisionCooldownTicks = Math.max(0, state.collisionCooldownTicks - elapsedTicks);
            }

            if (state.collisionCooldownTicks == 0) {
               LanternCollisionPhysics.EntityCollisionImpulse impulse = sampleEntityCollisionImpulse(world, pos, state, chainCount, forceMultiplier, null);
               if (impulse.fromPlayer()) {
                  state.lastPlayerCollisionTick = worldTime;
                  if (!state.playerCollisionLatched) {
                     playLanternHitSound(state, world, pos);
                     state.playerCollisionLatched = true;
                  }
               }

               if (isProjectileDiagnosticsEnabled()) {
                  double force = Math.sqrt(
                     impulse.impulseX() * impulse.impulseX() + impulse.impulseY() * impulse.impulseY() + impulse.impulseZ() * impulse.impulseZ()
                  );
                  if (impulse.hasImpulse()) {
                     SwingingLanterns.LOGGER
                        .info(
                           "[SL-CONTATTO] t={} collider={} contatto={} segmento={} giocatore={} forza={}",
                           new Object[]{
                              worldTime,
                              isPassThroughActive() ? "MODELLO-OSCILLANTE" : "BLOCCO-VANILLA",
                              impulse.hasImpulse(),
                              impulse.segmentIndex(),
                              impulse.fromPlayer(),
                              fmt(force)
                           }
                        );
                  }
               }

               if (impulse.hasImpulse()) {
               }

               if (impulse.hasImpulse()) {
                  hadImpulseThisFrame = true;
                  wakePhysics(state, worldTime, tuning.wakeTicks());
                  applyEntityCollisionImpulses(state, state.entityCollisionProbe);
                  reportSwing(
                     state,
                     SwingEvent.Cause.ENTITY,
                     impulse.impulseX(),
                     impulse.impulseY(),
                     impulse.impulseZ(),
                     false,
                     impulse.fromPlayer() && state.localPlayerPushing
                  );
                  state.windSuppression = Math.max(state.windSuppression, getEntityCollisionWindSuppression(impulse));
                  state.collisionCooldownTicks = 2;
                  noteLocalImpulse(state);
               }
            }
         }

         if (state.body.serverAuthoredSwings() && applyServerSwings(pos, state, chainCount, worldTime)) {
            hadImpulseThisFrame = true;
         }

         if (substeps > 0) {
            if (!hadImpulseThisFrame && isSimulationIdle(state)) {
               clearMicroMotion(state);
            } else {
               int colliderCheckStride = getEnvironmentConstraintStride(state, chainCount, substeps, cameraDistanceSq);
               float stepDt = 0.2F;
               collectNeighbours(state, pos, chainCount);

               for (int i = 0; i < substeps; i++) {
                  state.captureInterpolationSnapshot();
                  beginXpbdStep(state, chainCount, stepDt, tuning);
                  if (i == substeps - 1 || colliderCheckStride < substeps && i % colliderCheckStride == 0) {
                     if (shouldCheckEnvironmentCollider(state, chainCount)) {
                        applyEnvironmentColliderConstraints(world, pos, state, chainCount);
                     }

                     applyNeighbourConstraints(state, pos, chainCount);
                  }

                  endXpbdStep(state, stepDt, tuning);
                  LanternPhysicsDebug.recordNodes(state.solver, chainCount, pos.asLong());
               }

               boolean allowZeroSnap = state.handHitOscillation <= 0.0F;
               if (allowZeroSnap && Math.abs(state.chainAngleX) < 0.001F && Math.abs(state.chainVelocityX) < 0.001F) {
                  state.chainAngleX = 0.0F;
                  state.chainVelocityX = 0.0F;
               }

               if (allowZeroSnap && Math.abs(state.chainAngleZ) < 0.001F && Math.abs(state.chainVelocityZ) < 0.001F) {
                  state.chainAngleZ = 0.0F;
                  state.chainVelocityZ = 0.0F;
               }

               if (allowZeroSnap && Math.abs(state.lanternAngleX) < 0.001F && Math.abs(state.lanternVelocityX) < 0.001F) {
                  state.lanternAngleX = 0.0F;
                  state.lanternVelocityX = 0.0F;
               }

               if (allowZeroSnap && Math.abs(state.lanternAngleZ) < 0.001F && Math.abs(state.lanternVelocityZ) < 0.001F) {
                  state.lanternAngleZ = 0.0F;
                  state.lanternVelocityZ = 0.0F;
               }

               if (hadImpulseThisFrame || shouldKeepPhysicsAwake(state)) {
                  wakePhysics(state, worldTime, tuning.wakeTicks());
               }
            }
         }
      }
   }

   static boolean tryClaimLookRayHit(
      LanternCollisionPhysics.State state,
      BlockPos pos,
      int chainCount,
      double eyeX,
      double eyeY,
      double eyeZ,
      double lookX,
      double lookY,
      double lookZ,
      double reach,
      int knockbackLevel,
      long worldTime
   ) {
      if (state != null && pos != null && !(getHitForceMultiplier() <= 0.0F)) {
         if (state.lastBlockHitImpulseTick == worldTime) {
            return false;
         }

         LanternXpbdSolver solver = state.solver;
         solver.ensureTopology(chainCount);
         double pivotX = state.body.pivotX(pos.getX());
         double pivotY = state.body.pivotY(pos.getY(), chainCount);
         double pivotZ = state.body.pivotZ(pos.getZ());
         double[] scratch = WORLD_POINT_SCRATCH;
         int lanternSegment = solver.lanternSegmentIndex();
         double nearest = Double.MAX_VALUE;
         int hitSegment = -1;
         double alongSegment = 0.5;

         for (int segment = 0; segment <= lanternSegment; segment++) {
            if (!toWorldPoint(
               state, pivotX + solver.segmentStartX(segment), pivotY + solver.segmentStartY(segment), pivotZ + solver.segmentStartZ(segment), scratch
            )) {
               return false;
            }

            double startX = scratch[0];
            double startY = scratch[1];
            double startZ = scratch[2];
            if (!toWorldPoint(state, pivotX + solver.segmentEndX(segment), pivotY + solver.segmentEndY(segment), pivotZ + solver.segmentEndZ(segment), scratch)
               )
             {
               return false;
            }

            double radius = segment == lanternSegment ? lanternColliderRadius(state) : 0.055F;
            double[] crossing = LanternCollisionMath.rayCapsule(
               eyeX, eyeY, eyeZ, lookX, lookY, lookZ, reach, startX, startY, startZ, scratch[0], scratch[1], scratch[2], radius
            );
            if (crossing != null && crossing[0] < nearest) {
               nearest = crossing[0];
               hitSegment = segment;
               alongSegment = crossing[1];
            }
         }

         if (hitSegment < 0) {
            return false;
         }

         double[] localDirection = frameWorldDirectionToLocal(state, lookX, lookY, lookZ);
         if (localDirection == null) {
            return false;
         }

         boolean lanternHit = hitSegment == lanternSegment;
         int linkIndex = lanternHit ? -1 : chainCount - 1 - hitSegment;
         float linkOffset = lanternHit ? 0.5F : (float)(1.0 - alongSegment);
         applyDirectionalHitImpulse(
            state, chainCount, localDirection[0], localDirection[1], localDirection[2], linkIndex, linkOffset, knockbackLevel, worldTime
         );
         return true;
      } else {
         return false;
      }
   }

   static void applyBlockHitImpulse(LanternCollisionPhysics.State state, BlockPos pos, int chainCount, int previousCrumble, int crumbleStage, long worldTime) {
      if (state.lastBlockHitImpulseTick != worldTime) {
         if (LanternHandHitQueue.mayHavePending()) {
            long now = Util.getMillis();
            LanternHandHitQueue.PendingHandHit hit = LanternHandHitQueue.take(pos.getX(), pos.getY(), pos.getZ(), chainCount, now);
            if (hit != null) {
               if (!state.body.serverAuthoredSwings() || !LanternServerSwingQueue.isRecent(state.lastServerSwingMs, now, 250L)) {
                  int linkIndex = LanternAssemblyMapping.linkForTargetBlockY(pos.getY(), chainCount, hit.posY());
                  if (linkIndex != Integer.MIN_VALUE) {
                     float linkOffset = linkIndex < 0 ? 0.5F : (float)LanternAssemblyMapping.linkOffsetFromHitY(hit.posY(), hit.hitY());
                     double directionX = hit.hitX() - hit.sourceX();
                     double directionY = hit.hitY() - hit.sourceEyeY();
                     double directionZ = hit.hitZ() - hit.sourceZ();
                     double applied = applyDirectionalHitImpulse(
                        state, chainCount, directionX, directionY, directionZ, linkIndex, linkOffset, hit.knockbackLevel(), worldTime, hit.local()
                     );
                     double length = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
                     if (applied > 0.0 && linkIndex < 0 && length > 1.0E-6) {
                        twistFromBlow(state, hit.hitX(), hit.hitZ(), directionX / length * applied, directionZ / length * applied);
                     }
                  }
               }
            }
         }
      }
   }

   static void applyDirectionalHitImpulse(
      LanternCollisionPhysics.State state,
      int chainCount,
      double directionX,
      double directionY,
      double directionZ,
      int linkIndex,
      float linkOffset,
      long worldTime
   ) {
      applyDirectionalHitImpulse(state, chainCount, directionX, directionY, directionZ, linkIndex, linkOffset, 0, worldTime);
   }

   static void applyDirectionalHitImpulse(
      LanternCollisionPhysics.State state,
      int chainCount,
      double directionX,
      double directionY,
      double directionZ,
      int linkIndex,
      float linkOffset,
      int knockbackLevel,
      long worldTime
   ) {
      applyDirectionalHitImpulse(state, chainCount, directionX, directionY, directionZ, linkIndex, linkOffset, knockbackLevel, worldTime, true);
   }

   private static double applyDirectionalHitImpulse(
      LanternCollisionPhysics.State state,
      int chainCount,
      double directionX,
      double directionY,
      double directionZ,
      int linkIndex,
      float linkOffset,
      int knockbackLevel,
      long worldTime,
      boolean localPlayer
   ) {
      float forceMultiplier = localPlayer ? getHitForceMultiplier() : 1.0F;
      if (state != null && !(forceMultiplier <= 0.0F) && state.lastBlockHitImpulseTick != worldTime) {
         double length = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
         if (Double.isFinite(length) && !(length < 1.0E-6)) {
            directionX /= length;
            directionY /= length;
            directionZ /= length;
            LanternPhysicsTuning tuning = getPhysicsTuning();
            state.solver.ensureTopology(chainCount);
            double impulse = Math.toRadians(tuning.blockHitImpulse())
               * 0.62
               * forceMultiplier
               * LanternHitForce.knockbackScale(knockbackLevel, getKnockbackScalePerLevel());
            if (linkIndex >= 0 && chainCount > 0) {
               int segment = LanternAssemblyMapping.solverSegmentForLink(chainCount, linkIndex);
               if (segment >= 0) {
                  double segmentT = LanternAssemblyMapping.solverTForLinkOffset(linkOffset);
                  state.solver.applyImpulseToSegment(segment, segmentT, directionX * impulse, directionY * impulse, directionZ * impulse);
               }
            } else {
               state.solver.applyImpulseToLantern(directionX * impulse, directionY * impulse, directionZ * impulse);
            }

            state.handHitLimiterRelax = getHandHitRelaxIntensity(chainCount);
            state.handHitOscillation = 1.0F;
            state.windSuppression = Math.max(state.windSuppression, 0.98F);
            wakePhysics(state, worldTime, tuning.wakeTicks());
            state.lastBlockHitImpulseTick = worldTime;
            reportSwing(state, SwingEvent.Cause.HAND, directionX * impulse, directionY * impulse, directionZ * impulse, false, localPlayer);
            noteLocalImpulse(state);
            return impulse;
         } else {
            return 0.0;
         }
      } else {
         return 0.0;
      }
   }

   private static boolean applyServerSwings(BlockPos pos, LanternCollisionPhysics.State state, int chainCount, long worldTime) {
      long now = Util.getMillis();
      LanternServerSwingQueue.Swing swing = LanternServerSwingQueue.take(pos.asLong(), now);
      if (swing == null) {
         return false;
      }

      if (!LanternServerSwingQueue.isRecent(state.lastLocalImpulseMs, now, 500L) && state.lastBlockHitImpulseTick != worldTime) {
         LanternPhysicsTuning tuning = getPhysicsTuning();
         double impulse = Math.toRadians(tuning.blockHitImpulse()) * 0.62 * getPassiveImpactForceMultiplier() * swing.kind().impulseFraction();
         double towardX = swing.towardX();
         double towardZ = swing.towardZ();
         if (state.body.hinged()) {
            double[] across = new double[2];
            AddonSwingMath.hingedServerPush(swing.towardX(), swing.towardZ(), state.body.hingeX(), state.body.hingeZ(), across);
            towardX = across[0];
            towardZ = across[1];
         }

         impulse *= state.body.serverSwingScale();
         if (state.body.hangerLength() > 0.0 && state.chainPushScale > 0.0F) {
            impulse /= state.chainPushScale;
         }

         state.solver.ensureTopology(chainCount);
         state.solver.applyImpulseToLantern(towardX * impulse, 0.0, towardZ * impulse);
         reportSwing(state, SwingEvent.Cause.SERVER_EVENT, towardX * impulse, 0.0, towardZ * impulse, true, false);
         if (swing.kind() != LanternServerSwingQueue.Kind.LEAN) {
            state.handHitLimiterRelax = getHandHitRelaxIntensity(chainCount);
            state.handHitOscillation = 1.0F;
         }

         state.windSuppression = Math.max(state.windSuppression, 0.98F);
         wakePhysics(state, worldTime, tuning.wakeTicks());
         state.lastBlockHitImpulseTick = worldTime;
         state.lastServerSwingMs = now;
         return true;
      } else {
         return false;
      }
   }

   private static void noteLocalImpulse(LanternCollisionPhysics.State state) {
      state.lastLocalImpulseMs = Util.getMillis();
   }

   static void reset(LanternCollisionPhysics.State state) {
      if (state != null) {
         state.resetPhysics();
      }
   }

   static void setChainPushScale(LanternCollisionPhysics.State state, float chainScale) {
      if (state != null && state.body != null) {
         state.chainPushScale = chainScale;
         state.solver.setImpulseScale(state.body.impulseScale() * chainScale);
      }
   }

   static void setStruckTwist(LanternCollisionPhysics.State state, float twist, double axisX, double axisZ) {
      if (state != null) {
         state.struckTwist = twist;
         state.struckAxisX = axisX;
         state.struckAxisZ = axisZ;
         if (twist <= 0.0F) {
            state.struckTwistAngle = 0.0;
            state.struckTwistVelocity = 0.0;
         }
      }
   }

   private static void twistFromBlow(LanternCollisionPhysics.State state, double pointX, double pointZ, double impulseX, double impulseZ) {
      if (state != null && !(state.struckTwist <= 0.0F) && state.body != null) {
         double armX = pointX - state.struckAxisX;
         double armZ = pointZ - state.struckAxisZ;
         double torque = armZ * impulseX - armX * impulseZ;
         if (Double.isFinite(torque)) {
            double kick = torque * 4.0 * state.body.impulseScale() / Math.max(0.25, state.body.mass());
            kick = Math.max(-0.12, Math.min(0.12, kick));
            state.struckTwistVelocity = Math.max(-0.3, Math.min(0.3, state.struckTwistVelocity + kick));
         }
      }
   }

   static float struckTwist(LanternCollisionPhysics.State state, double renderTimeTicks) {
      if (state != null && !(state.struckTwist <= 0.0F)) {
         double last = state.struckTwistTime;
         state.struckTwistTime = renderTimeTicks;
         if (!Double.isNaN(last) && Double.isFinite(renderTimeTicks)) {
            double elapsed = Math.max(0.0, Math.min(4.0, renderTimeTicks - last));
            if (!(elapsed <= 0.0) && (state.struckTwistAngle != 0.0 || state.struckTwistVelocity != 0.0)) {
               int steps = (int)Math.ceil(elapsed / 0.25);
               double step = elapsed / steps;
               double angle = state.struckTwistAngle;
               double velocity = state.struckTwistVelocity;

               for (int i = 0; i < steps; i++) {
                  velocity += (-STRUCK_TWIST_STIFFNESS * angle - 0.053855874061539306 * velocity) * step;
                  angle += velocity * step;
                  if (Math.abs(angle) > MAX_STRUCK_TWIST) {
                     angle = Math.copySign(MAX_STRUCK_TWIST, angle);
                     velocity = -velocity * 0.3;
                  }
               }

               if (Math.abs(angle) < 1.0E-4 && Math.abs(velocity) < 1.0E-5) {
                  angle = 0.0;
                  velocity = 0.0;
               }

               state.struckTwistAngle = angle;
               state.struckTwistVelocity = velocity;
               return (float)angle;
            } else {
               return (float)state.struckTwistAngle;
            }
         } else {
            return (float)state.struckTwistAngle;
         }
      } else {
         return 0.0F;
      }
   }

   static void setSwingListener(LanternCollisionPhysics.State state, SwingListener listener, long blockPos) {
      if (state != null) {
         state.swingListener = listener == null ? SwingListener.NONE : listener;
         state.swingListenerPos = blockPos;
      }
   }

   private static void reportSwing(
      LanternCollisionPhysics.State state,
      SwingEvent.Cause cause,
      double impulseX,
      double impulseY,
      double impulseZ,
      boolean serverAuthored,
      boolean localPlayer
   ) {
      if (state.swingListener != SwingListener.NONE) {
         AddonSwingEvents.fire(state.swingListener, state.swingListenerPos, cause, impulseX, impulseY, impulseZ, serverAuthored, localPlayer);
      }
   }

   static void setBody(LanternCollisionPhysics.State state, LanternBodyProfile body) {
      if (state != null && body != null && !body.equals(state.body)) {
         state.body = body;
         state.struckTwist = 0.0F;
         state.solver.setLanternSuspensionLength(body.suspensionLength());
         state.solver.setHinge(body.hingeX(), body.hingeZ());
         state.solver.setMaxSwingAngle(body.maxAngleRadians());
         state.solver.setImpulseScale(body.impulseScale());
         state.solver.setHangerLength(body.hangerLength());
         state.solver.setLanternMass(body.mass());
         state.solver.setHangerNodeMass(body.hangerLength() > 0.0 ? body.mass() * 0.5 : 0.0);
         state.entityCollisionProbe
            .setLanternBody(state.solver.lanternSuspensionLength() + state.solver.hangerLength(), body.capsuleHalfLength(), body.capsuleRadius());
      }
   }

   private static float lanternColliderRadius(LanternCollisionPhysics.State state) {
      return (float)state.body.capsuleRadius();
   }

   private static float lanternCapsuleHalfLength(LanternCollisionPhysics.State state) {
      return (float)state.body.capsuleHalfLength();
   }

   static void setWindTarget(LanternCollisionPhysics.State state, float tiltX, float tiltZ) {
      if (state != null) {
         state.windTargetTiltX = Mth.clamp(tiltX, -24.0F, 24.0F);
         state.windTargetTiltZ = Mth.clamp(tiltZ, -24.0F, 24.0F);
      }
   }

   static void setMovingFrame(
      LanternCollisionPhysics.State state,
      double renderTimeTicks,
      double worldX,
      double worldY,
      double worldZ,
      double velocityX,
      double velocityY,
      double velocityZ,
      double gravityX,
      double gravityY,
      double gravityZ
   ) {
      if (state != null) {
         updateMovingFrame(state, renderTimeTicks, velocityX, velocityY, velocityZ);
         state.gravityDirectionX = gravityX;
         state.gravityDirectionY = gravityY;
         state.gravityDirectionZ = gravityZ;
         state.worldAnchorX = worldX;
         state.worldAnchorY = worldY;
         state.worldAnchorZ = worldZ;
      }
   }

   static void clearMovingFrame(LanternCollisionPhysics.State state) {
      if (state != null) {
         state.gravityDirectionX = 0.0;
         state.gravityDirectionY = -1.0;
         state.gravityDirectionZ = 0.0;
         state.frameVelocityX = state.frameVelocityY = state.frameVelocityZ = 0.0;
         state.frameAccelerationX = state.frameAccelerationY = state.frameAccelerationZ = 0.0;
         state.frameSpinX = state.frameSpinY = state.frameSpinZ = 0.0;
         state.lastFrameSampleTime = Double.NaN;
         state.worldAnchorX = state.worldAnchorY = state.worldAnchorZ = Double.NaN;
         state.setFrameLevels(null, null);
         state.frameTransform = null;
         state.frameEntityId = -1;
      }
   }

   static void setMovingFrameSpin(LanternCollisionPhysics.State state, double spinX, double spinY, double spinZ) {
      if (state != null) {
         boolean usable = Double.isFinite(spinX) && Double.isFinite(spinY) && Double.isFinite(spinZ);
         state.frameSpinX = usable ? spinX : 0.0;
         state.frameSpinY = usable ? spinY : 0.0;
         state.frameSpinZ = usable ? spinZ : 0.0;
      }
   }

   static void setMovingFrameTransform(LanternCollisionPhysics.State state, LanternFrameTransform transform) {
      if (state != null) {
         state.frameTransform = transform;
      }
   }

   private static double[] frameLocalPointToWorld(LanternCollisionPhysics.State state, double x, double y, double z) {
      Level virtualWorld = state.frameVirtualWorld();
      if (virtualWorld != null) {
         Vec3 world = CreateCompatClientHelper.localPointToWorld(virtualWorld, x, y, z, state.framePartialTick);
         return world == null ? null : new double[]{world.x, world.y, world.z};
      } else {
         return state.frameTransform == null ? null : state.frameTransform.localPointToWorld(x, y, z);
      }
   }

   private static double[] frameLocalDirectionToWorld(LanternCollisionPhysics.State state, double x, double y, double z) {
      Level virtualWorld = state.frameVirtualWorld();
      if (virtualWorld != null) {
         Vec3 world = CreateCompatClientHelper.localDirectionToWorld(virtualWorld, new Vec3(x, y, z), state.framePartialTick);
         return world == null ? null : new double[]{world.x, world.y, world.z};
      } else {
         return state.frameTransform != null ? state.frameTransform.localDirectionToWorld(x, y, z) : new double[]{x, y, z};
      }
   }

   private static double[] frameWorldDirectionToLocal(LanternCollisionPhysics.State state, double x, double y, double z) {
      Level virtualWorld = state.frameVirtualWorld();
      if (virtualWorld != null) {
         Vec3 local = CreateCompatClientHelper.worldDirectionToLocal(virtualWorld, new Vec3(x, y, z), state.framePartialTick);
         return local == null ? null : new double[]{local.x, local.y, local.z};
      } else {
         return state.frameTransform != null ? state.frameTransform.worldDirectionToLocal(x, y, z) : new double[]{x, y, z};
      }
   }

   static void setMovingFrameContext(LanternCollisionPhysics.State state, Level virtualWorld, Level realWorld, int entityId, float partialTick) {
      if (state != null) {
         state.setFrameLevels(virtualWorld, realWorld);
         state.frameEntityId = entityId;
         state.framePartialTick = partialTick;
      }
   }

   private static void updateMovingFrame(LanternCollisionPhysics.State state, double renderTimeTicks, double velocityX, double velocityY, double velocityZ) {
      double elapsed = renderTimeTicks - state.lastFrameSampleTime;
      if (!Double.isFinite(elapsed) || !(elapsed >= 0.0) || !(elapsed <= 1.0E-4)) {
         if (Double.isFinite(elapsed) && !(elapsed > 5.0)) {
            state.frameAccelerationX = state.frameAccelerationX + ((velocityX - state.frameVelocityX) / elapsed - state.frameAccelerationX) * 0.38F;
            state.frameAccelerationY = state.frameAccelerationY + ((velocityY - state.frameVelocityY) / elapsed - state.frameAccelerationY) * 0.38F;
            state.frameAccelerationZ = state.frameAccelerationZ + ((velocityZ - state.frameVelocityZ) / elapsed - state.frameAccelerationZ) * 0.38F;
         } else {
            state.frameAccelerationX = state.frameAccelerationY = state.frameAccelerationZ = 0.0;
         }

         state.frameVelocityX = velocityX;
         state.frameVelocityY = velocityY;
         state.frameVelocityZ = velocityZ;
         state.lastFrameSampleTime = renderTimeTicks;
      }
   }

   private static boolean applyContraptionExplosionBursts(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, float forceMultiplier, long worldTime, int wakeTicks
   ) {
      if (!Double.isFinite(state.worldAnchorX)) {
         return false;
      }

      List<LanternExplosionBurstQueue.Burst> bursts = LanternExplosionBurstQueue.since(state.lastExplosionBurstSequence, worldTime);
      if (bursts.isEmpty()) {
         return false;
      }

      state.lastExplosionBurstSequence = bursts.get(bursts.size() - 1).sequence();
      state.solver.ensureTopology(chainCount);
      double bodyX = state.worldAnchorX;
      double bodyY = state.worldAnchorY - chainCount - 0.5;
      double bodyZ = state.worldAnchorZ;
      int lanternNode = state.solver.lanternNodeIndex();
      double[] worldBody = frameLocalPointToWorld(
         state,
         state.body.pivotX(pos.getX()) + state.solver.nodeX(lanternNode),
         state.body.pivotY(pos.getY(), chainCount) + state.solver.nodeY(lanternNode),
         state.body.pivotZ(pos.getZ()) + state.solver.nodeZ(lanternNode)
      );
      if (worldBody != null) {
         bodyX = worldBody[0];
         bodyY = worldBody[1];
         bodyZ = worldBody[2];
      }

      boolean applied = false;

      for (LanternExplosionBurstQueue.Burst burst : bursts) {
         double offsetX = bodyX - burst.x();
         double offsetY = bodyY - burst.y();
         double offsetZ = bodyZ - burst.z();
         double distance = Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
         double speed = LanternExplosionBurstQueue.speedAt(distance, burst.radius(), burst.speed());
         if (!(speed <= 0.0)) {
            double directionX = 1.0;
            double directionY = 0.0;
            double directionZ = 0.0;
            if (distance > 1.0E-4) {
               double inverse = 1.0 / distance;
               directionX = offsetX * inverse;
               directionY = offsetY * inverse;
               directionZ = offsetZ * inverse;
            }

            double impulseScale = LanternExplosionBurstQueue.impactImpulseScale(speed, forceMultiplier);
            double impulseX = directionX * speed * impulseScale;
            double impulseY = directionY * speed * impulseScale;
            double impulseZ = directionZ * speed * impulseScale;
            double magnitude = Math.sqrt(impulseX * impulseX + impulseY * impulseY + impulseZ * impulseZ);
            if (magnitude > 0.32) {
               double scale = 0.32 / magnitude;
               impulseX *= scale;
               impulseY *= scale;
               impulseZ *= scale;
            }

            double[] localImpulse = frameWorldDirectionToLocal(state, impulseX, impulseY, impulseZ);
            if (localImpulse != null) {
               impulseX = localImpulse[0];
               impulseY = localImpulse[1];
               impulseZ = localImpulse[2];
               state.solver.applyImpulseToLantern(impulseX, impulseY, impulseZ);
               applied = true;
            }
         }
      }

      if (!applied) {
         return false;
      }

      state.synchronizeFromSolver();
      state.windSuppression = Math.max(state.windSuppression, 0.72F);
      state.collisionCooldownTicks = Math.max(state.collisionCooldownTicks, 2);
      playLanternHitSound(state, world, pos);
      wakePhysics(state, worldTime, wakeTicks);
      return true;
   }

   private static boolean applyStoredProjectileImpact(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, float forceMultiplier, long worldTime, int wakeTicks
   ) {
      List<ProjectileImpactTracker.Impact> impacts = ProjectileImpactTracker.consumeImpacts(world, pos, worldTime, 6);
      if (impacts.isEmpty()) {
         return false;
      }

      state.solver.ensureTopology(chainCount);
      boolean applied = false;

      for (ProjectileImpactTracker.Impact impact : impacts) {
         double speed = impact.speed();
         if (Double.isFinite(speed) && !(speed < 1.0E-4)) {
            double impulseScale = LanternExplosionBurstQueue.impactImpulseScale(speed, forceMultiplier);
            double impulseX = impact.velocityX() * impulseScale;
            double impulseY = impact.velocityY() * impulseScale;
            double impulseZ = impact.velocityZ() * impulseScale;
            double magnitude = Math.sqrt(impulseX * impulseX + impulseY * impulseY + impulseZ * impulseZ);
            if (magnitude > 0.32) {
               double scale = 0.32 / magnitude;
               impulseX *= scale;
               impulseY *= scale;
               impulseZ *= scale;
            }

            if (impact.hitChain() && chainCount > 0) {
               int segment = LanternAssemblyMapping.solverSegmentForLink(chainCount, impact.linkIndex());
               if (segment >= 0) {
                  double linkOffset = LanternAssemblyMapping.linkOffsetFromHitY(pos.getY() + impact.targetOffsetY(), impact.hitY());
                  state.solver.applyImpulseToSegment(segment, LanternAssemblyMapping.solverTForLinkOffset(linkOffset), impulseX, impulseY, impulseZ);
                  applied = true;
               }
            } else {
               state.solver.applyImpulseToLantern(impulseX, impulseY, impulseZ);
               applied = true;
               if (impact.sourceEntityId() >= 0) {
                  twistFromBlow(state, impact.hitX(), impact.hitZ(), impulseX, impulseZ);
               }
            }

            reportSwing(state, impact.sourceEntityId() < 0 ? SwingEvent.Cause.BLAST : SwingEvent.Cause.PROJECTILE, impulseX, impulseY, impulseZ, false, false);
         }
      }

      if (!applied) {
         return false;
      }

      state.synchronizeFromSolver();
      state.windSuppression = Math.max(state.windSuppression, 0.72F);
      state.collisionCooldownTicks = Math.max(state.collisionCooldownTicks, 2);
      state.lastCollisionSampleTick = worldTime;
      playLanternHitSound(state, world, pos);
      wakePhysics(state, worldTime, wakeTicks);
      noteLocalImpulse(state);
      return true;
   }

   private static boolean tryWakeFromSleepingPlayerContact(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, float forceMultiplier, long worldTime, int wakeTicks
   ) {
      LanternCollisionPhysics.EntityCollisionImpulse impulse = sampleEntityCollisionImpulse(world, pos, state, chainCount, forceMultiplier);
      if (!impulse.hasImpulse()) {
         return false;
      }

      applyEntityCollisionImpulses(state, state.entityCollisionProbe);
      reportSwing(
         state, SwingEvent.Cause.ENTITY, impulse.impulseX(), impulse.impulseY(), impulse.impulseZ(), false, impulse.fromPlayer() && state.localPlayerPushing
      );
      state.windSuppression = Math.max(state.windSuppression, getEntityCollisionWindSuppression(impulse));
      state.collisionCooldownTicks = 2;
      state.lastCollisionSampleTick = worldTime;
      if (impulse.fromPlayer()) {
         state.lastPlayerCollisionTick = worldTime;
         if (!state.playerCollisionLatched) {
            playLanternHitSound(state, world, pos);
            state.playerCollisionLatched = true;
         }
      }

      wakePhysics(state, worldTime, wakeTicks);
      noteLocalImpulse(state);
      return true;
   }

   private static List<Entity> projectilesThisTick(Level world, long worldTime) {
      if (projectileCacheTick == worldTime && projectileCacheLevel == world) {
         return projectileCache;
      }

      if (projectileCacheLevel != world) {
         LAST_SEEN_PROJECTILES.clear();
         CREDITED_PROJECTILES.clear();
         vanishedProjectiles = List.of();
         LanternHandHitQueue.clear();
         LanternRemoteSwingCooldown.clear();
      }

      projectileCacheTick = worldTime;
      projectileCacheLevel = world;
      Minecraft client = Minecraft.getInstance();
      Entity anchor = (Entity)(client == null ? null : (client.getCameraEntity() != null ? client.getCameraEntity() : client.player));
      if (anchor == null) {
         projectileCache = List.of();
         return projectileCache;
      } else {
         double reach = Math.sqrt(getStaticLodDistanceSq()) + 4.0;
         AABB box = anchor.getBoundingBox().inflate(reach);
         projectileCache = world.getEntities(null, box, candidate -> candidate instanceof Projectile && candidate.isAlive() && !candidate.isRemoved());
         trackVanishedProjectiles();
         return projectileCache;
      }
   }

   private static boolean applyProjectileSweeps(
      Level world,
      BlockPos pos,
      LanternCollisionPhysics.State state,
      int chainCount,
      float forceMultiplier,
      long worldTime,
      int wakeTicks,
      List<Entity> candidates
   ) {
      LanternEntityCollisionProbe probe = state.entityCollisionProbe;
      boolean applied = false;

      for (double[] gone : vanishedProjectiles) {
         if (!CREDITED_PROJECTILES.contains((int)gone[7])) {
            double speed = Math.sqrt(gone[3] * gone[3] + gone[4] * gone[4] + gone[5] * gone[5]);
            if (Double.isFinite(speed) && !(speed < 1.0E-4)) {
               if (isProjectileDiagnosticsEnabled()) {
                  SwingingLanterns.LOGGER
                     .info(
                        "[SL-SPARITO] t={} un proiettile e sparito a ({}, {}, {}) con slancio {}",
                        new Object[]{worldTime, fmt(gone[0]), fmt(gone[1]), fmt(gone[2]), fmt(speed)}
                     );
               }

               double lookahead = Math.min(3.0, 1.5 / speed);
               if (probe.sweepProjectile(
                  gone[0], gone[1], gone[2], gone[0] + gone[3] * lookahead, gone[1] + gone[4] * lookahead, gone[2] + gone[5] * lookahead, gone[6]
               )) {
                  if (isProjectileDiagnosticsEnabled()) {
                     SwingingLanterns.LOGGER
                        .info("[SL-SPARITO] t={} un proiettile e sparito addosso alla lanterna, segmento={}", worldTime, probe.sweptSegmentIndex());
                  }

                  applyProjectileImpulse(state, probe, gone[3], gone[4], gone[5], speed, forceMultiplier, gone[0], gone[2]);
                  applied = true;
               }
            }
         }
      }

      for (Entity entity : candidates) {
         if (entity instanceof Projectile) {
            double hopX = entity.getX() - entity.xOld;
            double hopY = entity.getY() - entity.yOld;
            double hopZ = entity.getZ() - entity.zOld;
            double hop = Math.sqrt(hopX * hopX + hopY * hopY + hopZ * hopZ);
            if (Double.isFinite(hop) && !(hop < 1.0E-4)) {
               Vec3 velocity = entity.getDeltaMovement();
               double speed = velocity.length();
               if (Double.isFinite(speed) && !(speed < 1.0E-4)) {
                  double radius = Math.max(0.02, entity.getBbWidth() * 0.5);
                  boolean swept = probe.sweepProjectile(
                     entity.getX() - hopX, entity.getY() - hopY, entity.getZ() - hopZ, entity.getX(), entity.getY(), entity.getZ(), radius
                  );
                  if (isProjectileDiagnosticsEnabled()) {
                     double bodyX = state.body.pivotX(pos.getX()) + state.solver.nodeX(state.solver.lanternNodeIndex());
                     double bodyY = state.body.pivotY(pos.getY(), chainCount) + state.solver.nodeY(state.solver.lanternNodeIndex());
                     double bodyZ = state.body.pivotZ(pos.getZ()) + state.solver.nodeZ(state.solver.lanternNodeIndex());
                     double dx = entity.getX() - bodyX;
                     double dy = entity.getY() - bodyY;
                     double dz = entity.getZ() - bodyZ;
                     double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                     if (swept || distance < 3.0) {
                        SwingingLanterns.LOGGER
                           .info(
                              "[SL-PROJ]   {} r={} COLPITO={} segmento={} distanza={} lanterna({}, {}, {})",
                              new Object[]{entity.getType(), radius, swept, probe.sweptSegmentIndex(), fmt(distance), fmt(bodyX), fmt(bodyY), fmt(bodyZ)}
                           );
                     }
                  }

                  if (swept) {
                     applyProjectileImpulse(
                        state, probe, velocity.x, velocity.y, velocity.z, speed, forceMultiplier, entity.getX() - hopX, entity.getZ() - hopZ
                     );
                     CREDITED_PROJECTILES.add(entity.getId());
                     applied = true;
                  }
               }
            }
         }
      }

      if (!applied) {
         return false;
      }

      state.synchronizeFromSolver();
      state.windSuppression = Math.max(state.windSuppression, 0.72F);
      state.collisionCooldownTicks = Math.max(state.collisionCooldownTicks, 2);
      playLanternHitSound(state, world, pos);
      wakePhysics(state, worldTime, wakeTicks);
      noteLocalImpulse(state);
      return true;
   }

   private static LanternCollisionPhysics.EntityCollisionImpulse sampleEntityCollisionImpulse(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, float forceMultiplier
   ) {
      return sampleEntityCollisionImpulse(world, pos, state, chainCount, forceMultiplier, null);
   }

   private static LanternCollisionPhysics.EntityCollisionImpulse sampleEntityCollisionImpulse(
      Level world, BlockPos pos, LanternCollisionPhysics.State state, int chainCount, float forceMultiplier, List<Entity> candidates
   ) {
      if (Double.isFinite(state.worldAnchorX)) {
         return sampleTransformedEntityCollisionImpulse(state, pos, chainCount, forceMultiplier);
      }

      LanternEntityCollisionProbe probe = state.entityCollisionProbe;
      boolean anyPushing = false;
      resetProbeForContacts(state, chainCount, pos, forceMultiplier);
      AABB broadPhase = new AABB(probe.broadMinX(), probe.broadMinY(), probe.broadMinZ(), probe.broadMaxX(), probe.broadMaxY(), probe.broadMaxZ());

      for (Entity entity : candidates != null
         ? candidates
         : world.getEntities(
            null,
            broadPhase,
            candidate -> candidate != null
               && candidate.isAlive()
               && !candidate.isRemoved()
               && !(candidate instanceof Projectile)
               && !CreateCompatClientHelper.isContraptionEntity(candidate)
         )) {
         if (!(entity instanceof Projectile)) {
            AABB box = entity.getBoundingBox();
            if (!(box.maxX < broadPhase.minX)
               && !(box.minX > broadPhase.maxX)
               && !(box.maxY < broadPhase.minY)
               && !(box.minY > broadPhase.maxY)
               && !(box.maxZ < broadPhase.minZ)
               && !(box.minZ > broadPhase.maxZ)) {
               double velocityX = entityDeltaX(entity);
               double velocityY = entityDeltaY(entity);
               double velocityZ = entityDeltaZ(entity);
               double volume = (box.maxX - box.minX) * (box.maxY - box.minY) * (box.maxZ - box.minZ);
               boolean isPlayer = entity instanceof Player;
               boolean pushing = isPlayer && entity == Minecraft.getInstance().player && entity.horizontalCollision;
               anyPushing |= pushing;
               boolean pressing = pushing && !state.leanLatched;
               if (isPassThroughActive(state)) {
                  probe.consider(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, velocityX, velocityY, velocityZ, volume, isPlayer, pressing);
               } else {
                  probe.considerTransformedEntity(
                     box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, velocityX, velocityY, velocityZ, volume, isPlayer, pressing
                  );
               }
            }
         }
      }

      state.localPlayerPushing = anyPushing;
      if (!anyPushing) {
         state.leanLatched = false;
      } else if (probe.leanApplied()) {
         state.leanLatched = true;
      }

      return probe.hasImpulse()
         ? new LanternCollisionPhysics.EntityCollisionImpulse(
            probe.segmentIndex(), probe.segmentT(), probe.impulseX(), probe.impulseY(), probe.impulseZ(), probe.fromPlayer()
         )
         : LanternCollisionPhysics.EntityCollisionImpulse.ZERO;
   }

   private static LanternCollisionPhysics.EntityCollisionImpulse sampleTransformedEntityCollisionImpulse(
      LanternCollisionPhysics.State state, BlockPos pos, int chainCount, float forceMultiplier
   ) {
      Level realWorld = state.frameRealWorld();
      if (realWorld != null && (state.frameVirtualWorld() != null || state.frameTransform != null)) {
         LanternXpbdSolver solver = state.solver;
         solver.ensureTopology(chainCount);
         LanternEntityCollisionProbe probe = state.entityCollisionProbe;
         probe.resetTransformed(chainCount, forceMultiplier);
         boolean anyPushing = false;
         double pivotX = state.body.pivotX(pos.getX());
         double pivotY = state.body.pivotY(pos.getY(), chainCount);
         double pivotZ = state.body.pivotZ(pos.getZ());
         boolean hasGeometry = false;

         for (int segment = 0; segment < chainCount; segment++) {
            hasGeometry |= addTransformedCapsule(
               state,
               probe,
               segment,
               pivotX + solver.segmentStartX(segment),
               pivotY + solver.segmentStartY(segment),
               pivotZ + solver.segmentStartZ(segment),
               pivotX + solver.segmentEndX(segment),
               pivotY + solver.segmentEndY(segment),
               pivotZ + solver.segmentEndZ(segment),
               solver.pointVelocityX(segment, 0.0),
               solver.pointVelocityY(segment, 0.0),
               solver.pointVelocityZ(segment, 0.0),
               solver.pointVelocityX(segment, 1.0),
               solver.pointVelocityY(segment, 1.0),
               solver.pointVelocityZ(segment, 1.0),
               0.055F
            );
         }

         int lanternSegment = solver.lanternSegmentIndex();
         int lanternNode = solver.lanternNodeIndex();
         double axisX = solver.segmentEndX(lanternSegment) - solver.segmentStartX(lanternSegment);
         double axisY = solver.segmentEndY(lanternSegment) - solver.segmentStartY(lanternSegment);
         double axisZ = solver.segmentEndZ(lanternSegment) - solver.segmentStartZ(lanternSegment);
         double axisLength = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
         if (axisLength < 1.0E-8) {
            axisX = 0.0;
            axisY = -1.0;
            axisZ = 0.0;
         } else {
            axisX /= axisLength;
            axisY /= axisLength;
            axisZ /= axisLength;
         }

         double centerX = pivotX + solver.nodeX(lanternNode);
         double centerY = pivotY + solver.nodeY(lanternNode);
         double centerZ = pivotZ + solver.nodeZ(lanternNode);
         double lanternVelocityX = solver.pointVelocityX(lanternSegment, 1.0);
         double lanternVelocityY = solver.pointVelocityY(lanternSegment, 1.0);
         double lanternVelocityZ = solver.pointVelocityZ(lanternSegment, 1.0);
         hasGeometry |= addTransformedCapsule(
            state,
            probe,
            -1,
            centerX - axisX * lanternCapsuleHalfLength(state),
            centerY - axisY * lanternCapsuleHalfLength(state),
            centerZ - axisZ * lanternCapsuleHalfLength(state),
            centerX + axisX * lanternCapsuleHalfLength(state),
            centerY + axisY * lanternCapsuleHalfLength(state),
            centerZ + axisZ * lanternCapsuleHalfLength(state),
            lanternVelocityX,
            lanternVelocityY,
            lanternVelocityZ,
            lanternVelocityX,
            lanternVelocityY,
            lanternVelocityZ,
            lanternColliderRadius(state)
         );
         if (!hasGeometry) {
            return LanternCollisionPhysics.EntityCollisionImpulse.ZERO;
         }

         AABB broadPhase = new AABB(probe.broadMinX(), probe.broadMinY(), probe.broadMinZ(), probe.broadMaxX(), probe.broadMaxY(), probe.broadMaxZ());

         for (Entity entity : realWorld.getEntities(
            null,
            broadPhase,
            candidate -> candidate != null
               && candidate.isAlive()
               && !candidate.isRemoved()
               && !(candidate instanceof Projectile)
               && !CreateCompatClientHelper.isContraptionEntity(candidate)
               && candidate.getId() != state.frameEntityId
         )) {
            AABB box = entity.getBoundingBox();
            double volume = (box.maxX - box.minX) * (box.maxY - box.minY) * (box.maxZ - box.minZ);
            boolean isPlayer = entity instanceof Player;
            boolean pushing = isPlayer && entity == Minecraft.getInstance().player && entity.horizontalCollision;
            anyPushing |= pushing;
            boolean pressing = pushing && !state.leanLatched;
            probe.considerTransformedEntity(
               box.minX,
               box.minY,
               box.minZ,
               box.maxX,
               box.maxY,
               box.maxZ,
               entityDeltaX(entity),
               entityDeltaY(entity),
               entityDeltaZ(entity),
               volume,
               isPlayer,
               pressing
            );
         }

         state.localPlayerPushing = anyPushing;
         if (!anyPushing) {
            state.leanLatched = false;
         } else if (probe.leanApplied()) {
            state.leanLatched = true;
         }

         return probe.hasImpulse()
            ? new LanternCollisionPhysics.EntityCollisionImpulse(
               probe.segmentIndex(), probe.segmentT(), probe.impulseX(), probe.impulseY(), probe.impulseZ(), probe.fromPlayer()
            )
            : LanternCollisionPhysics.EntityCollisionImpulse.ZERO;
      } else {
         return LanternCollisionPhysics.EntityCollisionImpulse.ZERO;
      }
   }

   private static boolean addTransformedCapsule(
      LanternCollisionPhysics.State state,
      LanternEntityCollisionProbe probe,
      int segment,
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      double startVelocityX,
      double startVelocityY,
      double startVelocityZ,
      double endVelocityX,
      double endVelocityY,
      double endVelocityZ,
      double radius
   ) {
      double[] startPoint = frameLocalPointToWorld(state, startX, startY, startZ);
      double[] endPoint = frameLocalPointToWorld(state, endX, endY, endZ);
      if (startPoint != null && endPoint != null) {
         Vec3 worldStart = new Vec3(startPoint[0], startPoint[1], startPoint[2]);
         Vec3 worldEnd = new Vec3(endPoint[0], endPoint[1], endPoint[2]);
         Vec3 worldStartVelocity = transformedPointVelocity(state, worldStart, startVelocityX, startVelocityY, startVelocityZ);
         Vec3 worldEndVelocity = transformedPointVelocity(state, worldEnd, endVelocityX, endVelocityY, endVelocityZ);
         return worldStartVelocity != null && worldEndVelocity != null
            ? probe.addTransformedCapsule(
               segment,
               worldStart.x,
               worldStart.y,
               worldStart.z,
               worldEnd.x,
               worldEnd.y,
               worldEnd.z,
               worldStartVelocity.x,
               worldStartVelocity.y,
               worldStartVelocity.z,
               worldEndVelocity.x,
               worldEndVelocity.y,
               worldEndVelocity.z,
               radius
            )
            : false;
      } else {
         return false;
      }
   }

   private static Vec3 transformedPointVelocity(LanternCollisionPhysics.State state, Vec3 worldPoint, double localX, double localY, double localZ) {
      Level virtualWorld = state.frameVirtualWorld();
      if (virtualWorld == null) {
         double[] rotated = frameLocalDirectionToWorld(state, localX, localY, localZ);
         double[] carried = frameLocalDirectionToWorld(state, state.frameVelocityX, state.frameVelocityY, state.frameVelocityZ);
         return rotated != null && carried != null ? new Vec3(rotated[0] + carried[0], rotated[1] + carried[1], rotated[2] + carried[2]) : null;
      } else {
         Vec3 localVelocity = new Vec3(localX, localY, localZ);
         Vec3 rotated = CreateCompatClientHelper.localDirectionToWorld(virtualWorld, localVelocity, state.framePartialTick);
         Vec3 frame = CreateCompatClientHelper.contactPointVelocity(virtualWorld, worldPoint);
         return rotated != null && frame != null ? rotated.add(frame) : null;
      }
   }

   private static void applyEntityCollisionImpulse(LanternCollisionPhysics.State state, LanternCollisionPhysics.EntityCollisionImpulse impulse) {
      if (impulse.segmentIndex() < 0) {
         state.solver.applyImpulseToLantern(impulse.impulseX(), impulse.impulseY(), impulse.impulseZ());
      } else {
         state.solver.applyImpulseToSegment(impulse.segmentIndex(), impulse.segmentT(), impulse.impulseX(), impulse.impulseY(), impulse.impulseZ());
      }
   }

   private static void applyEntityCollisionImpulses(LanternCollisionPhysics.State state, LanternEntityCollisionProbe probe) {
      for (int index = 0; index < probe.impulseCount(); index++) {
         int segment = probe.segmentIndex(index);
         double impulseX = probe.impulseX(index);
         double impulseY = probe.impulseY(index);
         double impulseZ = probe.impulseZ(index);
         if (state.frameVirtualWorld() != null || state.frameTransform != null) {
            double[] rotatedImpulse = frameWorldDirectionToLocal(state, impulseX, impulseY, impulseZ);
            Vec3 localImpulse = rotatedImpulse == null ? null : new Vec3(rotatedImpulse[0], rotatedImpulse[1], rotatedImpulse[2]);
            if (localImpulse == null) {
               continue;
            }

            impulseX = localImpulse.x;
            impulseY = localImpulse.y;
            impulseZ = localImpulse.z;
         }

         if (segment < 0) {
            state.solver.applyContactImpulseToLantern(impulseX, impulseY, impulseZ);
         } else {
            state.solver.applyContactImpulseToSegment(segment, probe.segmentT(index), impulseX, impulseY, impulseZ);
         }
      }
   }

   static void releaseLevelLeftBehind(Level current) {
      if (projectileCacheLevel != null && projectileCacheLevel != current) {
         projectileCacheTick = Long.MIN_VALUE;
         projectileCacheLevel = null;
         projectileCache = List.of();
      }
   }

   static void clearClientState() {
      projectileCacheTick = Long.MIN_VALUE;
      projectileCacheLevel = null;
      projectileCache = List.of();
      vanishedProjectiles = List.of();
      LAST_SEEN_PROJECTILES.clear();
      CREDITED_PROJECTILES.clear();
      NEIGHBOURS.clear();
      lastNeighbourFrameStamp = Long.MIN_VALUE;
      LanternHandHitQueue.clear();
      LanternRemoteSwingCooldown.clear();
      LanternExplosionBurstQueue.clear();
      LanternServerSwingQueue.clear();
      ProjectileImpactTracker.clear();
   }

   private static void beginXpbdStep(LanternCollisionPhysics.State state, int chainCount, float stepDt, LanternPhysicsTuning tuning) {
      double gravity = Math.toRadians(tuning.pendulumGravity());
      double windX = LanternWindForce.accelX(gravity, state.windTargetTiltZ);
      double windZ = LanternWindForce.accelZ(gravity, state.windTargetTiltX);
      double[] localWind = frameWorldDirectionToLocal(state, windX, 0.0, windZ);
      if (localWind != null) {
         windX = localWind[0];
         windZ = localWind[2];
      }

      double frameForceX = -state.frameAccelerationX - state.frameVelocityX * 0.038F;
      double frameForceY = -state.frameAccelerationY;
      double frameForceZ = -state.frameAccelerationZ - state.frameVelocityZ * 0.038F;
      double maxFrameForce = gravity * Math.tan(Math.toRadians(38.0));
      double frameForceHorizontal = Math.sqrt(frameForceX * frameForceX + frameForceZ * frameForceZ);
      if (frameForceHorizontal > maxFrameForce) {
         double scale = maxFrameForce / frameForceHorizontal;
         frameForceX *= scale;
         frameForceZ *= scale;
      }

      frameForceY = Mth.clamp(frameForceY, -maxFrameForce, maxFrameForce);
      frameForceX -= state.frameSpinY * state.frameVelocityZ - state.frameSpinZ * state.frameVelocityY;
      frameForceY -= state.frameSpinZ * state.frameVelocityX - state.frameSpinX * state.frameVelocityZ;
      frameForceZ -= state.frameSpinX * state.frameVelocityY - state.frameSpinY * state.frameVelocityX;
      double timeScale = state.body.timeScale();
      float simulatedDt = timeScale == 1.0 ? stepDt : (float)(stepDt * timeScale);
      state.solver
         .beginStep(
            chainCount,
            simulatedDt,
            tuning,
            state.gravityDirectionX,
            state.gravityDirectionY,
            state.gravityDirectionZ,
            windX + frameForceX,
            frameForceY,
            windZ + frameForceZ,
            state.frameSpinX,
            state.frameSpinY,
            state.frameSpinZ
         );
   }

   private static void endXpbdStep(LanternCollisionPhysics.State state, float stepDt, LanternPhysicsTuning tuning) {
      state.solver.endStep();
      state.synchronizeFromSolver();
      state.handHitLimiterRelax = Math.max(0.0F, state.handHitLimiterRelax - 0.03F * stepDt);
      state.handHitOscillation = Math.max(0.0F, state.handHitOscillation - tuning.handHitOscillationDecayPerTick() * stepDt);
      state.windSuppression = Math.max(0.0F, state.windSuppression - 0.02F * stepDt);
   }

   private static int getEnvironmentConstraintStride(LanternCollisionPhysics.State state, int chainCount, int substeps, double cameraDistanceSq) {
      if (substeps <= 1) {
         return 1;
      }

      float angleMagSq = getCombinedAngleMagnitudeSq(state);
      float speedMagSq = getCombinedVelocityMagnitudeSq(state);
      int stride;
      if (angleMagSq < 0.122499995F && speedMagSq < 0.0049F && !isCarriedByMovingFrame(state)) {
         stride = substeps;
      } else if (angleMagSq < 144.0F && speedMagSq < 5.76F && chainCount <= 5) {
         stride = 2;
      } else {
         stride = 1;
      }

      if (cameraDistanceSq > 900.0) {
         return angleMagSq < 282.24F && speedMagSq < 16.6464F ? substeps : Math.min(substeps, Math.max(stride, 3));
      } else if (cameraDistanceSq > 400.0) {
         return Math.min(substeps, Math.max(stride, 2));
      } else {
         return cameraDistanceSq > 144.0 && stride == 1 && angleMagSq < 207.36002F && speedMagSq < 11.2896F ? 2 : stride;
      }
   }

   private static boolean shouldCheckEnvironmentCollider(LanternCollisionPhysics.State state, int chainCount) {
      float angleThreshold = chainCount > 0 ? 0.35F : 0.28F;
      float speedThreshold = chainCount > 0 ? 0.07F : 0.056F;
      float angleMagSq = getCombinedAngleMagnitudeSq(state);
      float speedMagSq = getCombinedVelocityMagnitudeSq(state);
      return isCarriedByMovingFrame(state) || angleMagSq > angleThreshold * angleThreshold || speedMagSq > speedThreshold * speedThreshold;
   }

   private static float getHandHitRelaxIntensity(int chainCount) {
      float longChain = Mth.clamp((Math.max(0, chainCount) - 3.0F) / 8.0F, 0.0F, 1.0F);
      return Mth.lerp(longChain, 1.0F, 0.62F);
   }

   private static double getStaticLodBaseDistance() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg == null ? 64.0 : Mth.clamp(cfg.physicsSimulationDistance, 16, 256);
   }

   private static double getStaticLodDistanceSq() {
      double scale = 1.0;
      Minecraft client = Minecraft.getInstance();
      if (client != null && client.options != null) {
         Double configured = (Double)client.options.entityDistanceScaling().get();
         if (configured != null && Double.isFinite(configured) && configured > 0.0) {
            scale = configured;
         }
      }

      double distance = getStaticLodBaseDistance() * scale;
      return distance * distance;
   }

   private static boolean resetProbeForProjectiles(LanternCollisionPhysics.State state, int chainCount, BlockPos pos, float forceMultiplier) {
      double pivotX = state.body.pivotX(pos.getX());
      double pivotY = state.body.pivotY(pos.getY(), chainCount);
      double pivotZ = state.body.pivotZ(pos.getZ());
      if (!Double.isFinite(state.worldAnchorX)) {
         state.entityCollisionProbe.resetStaticColliders(chainCount, pivotX, pivotY, pivotZ, forceMultiplier);
         return true;
      } else {
         return state.frameVirtualWorld() == null && state.frameTransform == null
            ? false
            : state.entityCollisionProbe
               .resetSolvedCollidersTransformed(
                  state.solver, chainCount, pivotX, pivotY, pivotZ, forceMultiplier, (x, y, z) -> frameLocalPointToWorld(state, x, y, z)
               );
      }
   }

   private static void trackVanishedProjectiles() {
      Set<Integer> present = new HashSet<>();

      for (Entity entity : projectileCache) {
         present.add(entity.getId());
      }

      List<double[]> vanished = new ArrayList<>();

      for (Entry<Integer, double[]> entry : LAST_SEEN_PROJECTILES.entrySet()) {
         if (!present.contains(entry.getKey())) {
            vanished.add(entry.getValue());
         }
      }

      vanishedProjectiles = vanished;
      Set<Integer> stillRelevant = new HashSet<>(present);

      for (double[] gone : vanished) {
         stillRelevant.add((int)gone[7]);
      }

      CREDITED_PROJECTILES.retainAll(stillRelevant);
      LAST_SEEN_PROJECTILES.clear();

      for (Entity entity : projectileCache) {
         Vec3 velocity = entity.getDeltaMovement();
         LAST_SEEN_PROJECTILES.put(
            entity.getId(),
            new double[]{
               entity.getX(), entity.getY(), entity.getZ(), velocity.x, velocity.y, velocity.z, Math.max(0.02, entity.getBbWidth() * 0.5), entity.getId()
            }
         );
      }
   }

   private static void applyProjectileImpulse(
      LanternCollisionPhysics.State state,
      LanternEntityCollisionProbe probe,
      double velocityX,
      double velocityY,
      double velocityZ,
      double speed,
      float forceMultiplier,
      double fromX,
      double fromZ
   ) {
      double projectileMass = Mth.clamp(0.045 + speed * 0.022, 0.045, 0.16);
      double impulseScale = projectileMass * Math.max(0.15F, forceMultiplier);
      double impulseX = velocityX * impulseScale;
      double impulseY = velocityY * impulseScale;
      double impulseZ = velocityZ * impulseScale;
      double magnitude = Math.sqrt(impulseX * impulseX + impulseY * impulseY + impulseZ * impulseZ);
      if (magnitude > 0.32) {
         double scale = 0.32 / magnitude;
         impulseX *= scale;
         impulseY *= scale;
         impulseZ *= scale;
      }

      double[] localImpulse = frameWorldDirectionToLocal(state, impulseX, impulseY, impulseZ);
      if (localImpulse != null) {
         impulseX = localImpulse[0];
         impulseY = localImpulse[1];
         impulseZ = localImpulse[2];
         int segment = probe.sweptSegmentIndex();
         if (segment < 0) {
            state.solver.applyImpulseToLantern(impulseX, impulseY, impulseZ);
         } else {
            state.solver.applyImpulseToSegment(segment, probe.sweptSegmentT(), impulseX, impulseY, impulseZ);
         }

         reportSwing(state, SwingEvent.Cause.PROJECTILE, impulseX, impulseY, impulseZ, false, false);
         if (segment < 0) {
            twistFromBlow(state, fromX, fromZ, impulseX, impulseZ);
         }
      }
   }

   private static String fmt(double value) {
      return String.format(Locale.ROOT, "%.3f", value);
   }

   private static boolean isProjectileDiagnosticsEnabled() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      return cfg != null && cfg.debugOverlayKeybindEnabled;
   }

   private static void resetProbeForContacts(LanternCollisionPhysics.State state, int chainCount, BlockPos pos, float forceMultiplier) {
      double pivotX = state.body.pivotX(pos.getX());
      double pivotY = state.body.pivotY(pos.getY(), chainCount);
      double pivotZ = state.body.pivotZ(pos.getZ());
      if (isPassThroughActive(state)) {
         state.entityCollisionProbe.reset(state.solver, chainCount, pivotX, pivotY, pivotZ, forceMultiplier);
      } else {
         state.entityCollisionProbe.resetStaticColliders(chainCount, pivotX, pivotY, pivotZ, forceMultiplier);
      }
   }

   private static boolean isPassThroughActive() {
      return LanternPlayerCollisionControl.isPassThroughActiveForPlayers();
   }

   private static boolean isPassThroughActive(LanternCollisionPhysics.State state) {
      return state != null && state.body.alwaysPassable() ? true : isPassThroughActive() && (state == null || !state.body.alwaysSolid());
   }

   private static boolean isCarriedByMovingFrame(LanternCollisionPhysics.State state) {
      double speedSq = state.frameVelocityX * state.frameVelocityX + state.frameVelocityY * state.frameVelocityY + state.frameVelocityZ * state.frameVelocityZ;
      double spinSq = state.frameSpinX * state.frameSpinX + state.frameSpinY * state.frameSpinY + state.frameSpinZ * state.frameSpinZ;
      return speedSq > 4.0E-4 || spinSq > 0.0;
   }

   private static boolean isSimulationIdle(LanternCollisionPhysics.State state) {
      return !(Math.abs(state.windTargetTiltX) > 0.02F)
            && !(Math.abs(state.windTargetTiltZ) > 0.02F)
            && !isCarriedByMovingFrame(state)
            && !(Math.abs(state.frameAccelerationX) + Math.abs(state.frameAccelerationY) + Math.abs(state.frameAccelerationZ) > 0.002)
            && !(state.handHitLimiterRelax > 0.0F)
            && !(state.handHitOscillation > 0.0F)
            && !(state.windSuppression > 0.0F)
         ? getCombinedAngleMagnitudeSq(state) <= 6.3999994E-7F && getCombinedVelocityMagnitudeSq(state) <= 2.25E-6F
         : false;
   }

   private static void clearMicroMotion(LanternCollisionPhysics.State state) {
      if (!Double.isFinite(state.worldAnchorX)) {
         state.solver.reset(state.solver.chainCount());
         state.synchronizeFromSolver();
         state.synchronizeInterpolationState();
      }
   }

   private static float getCombinedAngleMagnitudeSq(LanternCollisionPhysics.State state) {
      return LanternPhysicsMath.modalEnergySq(state.chainAngleX, state.chainAngleZ, state.lanternAngleX, state.lanternAngleZ);
   }

   private static float getCombinedVelocityMagnitudeSq(LanternCollisionPhysics.State state) {
      return LanternPhysicsMath.modalEnergySq(state.chainVelocityX, state.chainVelocityZ, state.lanternVelocityX, state.lanternVelocityZ);
   }

   private static float getCombinedAngleMagnitude(LanternCollisionPhysics.State state) {
      return Mth.sqrt(getCombinedAngleMagnitudeSq(state));
   }

   private static float getCombinedVelocityMagnitude(LanternCollisionPhysics.State state) {
      return Mth.sqrt(getCombinedVelocityMagnitudeSq(state));
   }

   private static int getCollisionSampleIntervalTicks(LanternCollisionPhysics.State state, int chainCount, double cameraDistanceSq) {
      float angleMagSq = getCombinedAngleMagnitudeSq(state);
      float speedMagSq = getCombinedVelocityMagnitudeSq(state);
      boolean active = state.playerCollisionLatched
         || state.handHitOscillation > 0.0F
         || state.handHitLimiterRelax > 0.0F
         || angleMagSq > 16.0F
         || speedMagSq > 0.80999994F;
      if (active) {
         return 1;
      } else if (cameraDistanceSq > 2116.0) {
         return 5;
      } else if (cameraDistanceSq > 900.0) {
         return 3;
      } else if (cameraDistanceSq > 400.0) {
         return chainCount > 3 ? 3 : 2;
      } else {
         return cameraDistanceSq > 144.0 ? 2 : 1;
      }
   }

   private static void wakePhysics(LanternCollisionPhysics.State state, long worldTime, int ticks) {
      long wakeUntil = worldTime + Math.max(1, ticks);
      state.physicsWakeUntilTick = Math.max(state.physicsWakeUntilTick, wakeUntil);
   }

   private static boolean isPhysicsForcedAwake(LanternCollisionPhysics.State state, long worldTime) {
      return state.physicsWakeUntilTick != Long.MIN_VALUE && worldTime <= state.physicsWakeUntilTick;
   }

   private static boolean shouldKeepPhysicsAwake(LanternCollisionPhysics.State state) {
      float angleMagSq = getCombinedAngleMagnitudeSq(state);
      float speedMagSq = getCombinedVelocityMagnitudeSq(state);
      return state.playerCollisionLatched
         || state.handHitOscillation > 0.0F
         || state.handHitLimiterRelax > 0.0F
         || angleMagSq > 0.0256F
         || speedMagSq > 0.002025F;
   }

   private static void reportLevelOnce(Level world, LanternCollisionPhysics.State state) {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      if (cfg != null && cfg.debugOverlayKeybindEnabled && world != null) {
         String key = world.getClass().getName() + (Double.isFinite(state.worldAnchorX) ? "|ancorata" : "|libera");
         synchronized (REPORTED_LEVELS) {
            if (!REPORTED_LEVELS.add(key)) {
               return;
            }
         }

         Minecraft client = Minecraft.getInstance();
         boolean isClientLevel = client != null && world == client.level;
         SwingingLanterns.LOGGER
            .info(
               "[SL-FRAME] lanterna in {} | mondo del client={} | ancora contraption={}",
               new Object[]{key, isClientLevel, Double.isFinite(state.worldAnchorX) ? "si" : "NO"}
            );
      }
   }

   private static double getCameraDistanceSq(LanternCollisionPhysics.State state, BlockPos pos) {
      Minecraft client = Minecraft.getInstance();
      if (client == null) {
         return 0.0;
      }

      Entity cameraEntity = (Entity)(client.getCameraEntity() != null ? client.getCameraEntity() : client.player);
      if (cameraEntity == null) {
         return 0.0;
      }

      double anchorX = Double.isFinite(state.worldAnchorX) ? state.worldAnchorX : pos.getX() + 0.5;
      double anchorY = Double.isFinite(state.worldAnchorY) ? state.worldAnchorY : pos.getY() + 0.5;
      double anchorZ = Double.isFinite(state.worldAnchorZ) ? state.worldAnchorZ : pos.getZ() + 0.5;
      double dx = anchorX - cameraEntity.getX();
      double dy = anchorY - cameraEntity.getY();
      double dz = anchorZ - cameraEntity.getZ();
      return dx * dx + dy * dy + dz * dz;
   }

   private static float getEntityCollisionWindSuppression(LanternCollisionPhysics.EntityCollisionImpulse impulse) {
      double magnitude = Math.sqrt(impulse.impulseX() * impulse.impulseX() + impulse.impulseY() * impulse.impulseY() + impulse.impulseZ() * impulse.impulseZ());
      float normalized = Mth.clamp((float)(magnitude / 0.14), 0.0F, 1.0F);
      return Mth.lerp(normalized, 0.3F, 0.72F);
   }

   private static void applyEnvironmentColliderConstraints(Level world, BlockPos lanternPos, LanternCollisionPhysics.State state, int chainCount) {
      double pivotX = state.body.pivotX(lanternPos.getX());
      double pivotY = state.body.pivotY(lanternPos.getY(), chainCount);
      double pivotZ = state.body.pivotZ(lanternPos.getZ());
      LanternXpbdSolver solver = state.solver;
      LanternCollisionMath.Contact contact = state.environmentContact;

      for (int segment = 0; segment < chainCount; segment++) {
         addCapsuleEnvironmentContacts(
            world,
            lanternPos,
            chainCount,
            solver,
            contact,
            segment,
            false,
            pivotX + solver.segmentStartX(segment),
            pivotY + solver.segmentStartY(segment),
            pivotZ + solver.segmentStartZ(segment),
            pivotX + solver.segmentEndX(segment),
            pivotY + solver.segmentEndY(segment),
            pivotZ + solver.segmentEndZ(segment),
            0.055F
         );
      }

      int lanternNode = solver.lanternNodeIndex();
      int lanternSegment = solver.lanternSegmentIndex();
      double centerX = pivotX + solver.nodeX(lanternNode);
      double centerY = pivotY + solver.nodeY(lanternNode);
      double centerZ = pivotZ + solver.nodeZ(lanternNode);
      double directionX = solver.segmentEndX(lanternSegment) - solver.segmentStartX(lanternSegment);
      double directionY = solver.segmentEndY(lanternSegment) - solver.segmentStartY(lanternSegment);
      double directionZ = solver.segmentEndZ(lanternSegment) - solver.segmentStartZ(lanternSegment);
      double directionLength = Math.sqrt(directionX * directionX + directionY * directionY + directionZ * directionZ);
      if (directionLength < 1.0E-6) {
         directionX = 0.0;
         directionY = -1.0;
         directionZ = 0.0;
      } else {
         directionX /= directionLength;
         directionY /= directionLength;
         directionZ /= directionLength;
      }

      addCapsuleEnvironmentContacts(
         world,
         lanternPos,
         chainCount,
         solver,
         contact,
         lanternSegment,
         true,
         centerX - directionX * lanternCapsuleHalfLength(state),
         centerY - directionY * lanternCapsuleHalfLength(state),
         centerZ - directionZ * lanternCapsuleHalfLength(state),
         centerX + directionX * lanternCapsuleHalfLength(state),
         centerY + directionY * lanternCapsuleHalfLength(state),
         centerZ + directionZ * lanternCapsuleHalfLength(state),
         lanternColliderRadius(state)
      );
      if (state.frameRealWorld() != null && (state.frameVirtualWorld() == world || state.frameTransform != null)) {
         applyTransformedEnvironmentColliderConstraints(lanternPos, state, chainCount);
      }
   }

   private static void addCapsuleEnvironmentContacts(
      Level world,
      BlockPos lanternPos,
      int chainCount,
      LanternXpbdSolver solver,
      LanternCollisionMath.Contact contact,
      int segmentIndex,
      boolean nodeContact,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double radius
   ) {
      int minX = Mth.floor(Math.min(ax, bx) - radius);
      int minY = Mth.floor(Math.min(ay, by) - radius);
      int minZ = Mth.floor(Math.min(az, bz) - radius);
      int maxX = Mth.floor(Math.max(ax, bx) + radius - 1.0E-7F);
      int maxY = Mth.floor(Math.max(ay, by) + radius - 1.0E-7F);
      int maxZ = Mth.floor(Math.max(az, bz) + radius - 1.0E-7F);
      MutableBlockPos mutablePos = new MutableBlockPos();
      double deepest = 0.0;
      double deepestNormalX = 0.0;
      double deepestNormalY = 0.0;
      double deepestNormalZ = 0.0;
      double deepestT = 0.0;

      for (int x = minX; x <= maxX; x++) {
         for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
               if (!isLanternAssemblyBlock(lanternPos.getX(), lanternPos.getY(), lanternPos.getZ(), chainCount, x, y, z)) {
                  mutablePos.set(x, y, z);
                  BlockState blockState = world.getBlockState(mutablePos);
                  if (!blockState.isAir() && !isSimulatedLanternBlock(world, blockState, mutablePos)) {
                     VoxelShape shape = blockState.getCollisionShape(world, mutablePos);
                     if (!shape.isEmpty()) {
                        for (AABB localBox : shape.toAabbs()) {
                           if (LanternCollisionMath.capsuleAabb(
                                 ax,
                                 ay,
                                 az,
                                 bx,
                                 by,
                                 bz,
                                 radius,
                                 localBox.minX + x,
                                 localBox.minY + y,
                                 localBox.minZ + z,
                                 localBox.maxX + x,
                                 localBox.maxY + y,
                                 localBox.maxZ + z,
                                 contact
                              )
                              && !(contact.penetration <= deepest)) {
                              deepest = contact.penetration;
                              deepestNormalX = contact.normalX;
                              deepestNormalY = contact.normalY;
                              deepestNormalZ = contact.normalZ;
                              deepestT = contact.firstT;
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      if (!(deepest <= 0.0)) {
         LanternPhysicsDebug.countEnvironmentContact();
         if (nodeContact) {
            solver.addNodeContact(solver.lanternNodeIndex(), deepestNormalX, deepestNormalY, deepestNormalZ, deepest, 0.08F, 0.22F);
         } else {
            solver.addSegmentContact(segmentIndex, deepestT, deepestNormalX, deepestNormalY, deepestNormalZ, deepest, 0.08F, 0.22F);
         }
      }
   }

   private static boolean toWorldPoint(LanternCollisionPhysics.State state, double x, double y, double z, double[] out) {
      if (state.frameVirtualWorld() == null && state.frameTransform == null) {
         out[0] = x;
         out[1] = y;
         out[2] = z;
         return true;
      }

      double[] world = frameLocalPointToWorld(state, x, y, z);
      if (world == null) {
         return false;
      }

      out[0] = world[0];
      out[1] = world[1];
      out[2] = world[2];
      return true;
   }

   private static long neighbourId(LanternCollisionPhysics.State state, BlockPos pos) {
      return pos.asLong() * 31L + state.frameEntityId;
   }

   private static void publishNeighbourCapsules(LanternCollisionPhysics.State state, BlockPos pos, int chainCount) {
      long frameStamp = LanternRenderClock.frameStamp();
      if (frameStamp != lastNeighbourFrameStamp) {
         lastNeighbourFrameStamp = frameStamp;
         NEIGHBOURS.beginFrame();
      }

      LanternXpbdSolver solver = state.solver;
      double pivotX = state.body.pivotX(pos.getX());
      double pivotY = state.body.pivotY(pos.getY(), chainCount);
      double pivotZ = state.body.pivotZ(pos.getZ());
      LanternNeighbourRegistry.Entry entry = NEIGHBOURS.open(neighbourId(state, pos));
      double[] scratch = WORLD_POINT_SCRATCH;

      for (int segment = 0; segment < chainCount; segment++) {
         if (!toWorldPoint(
            state, pivotX + solver.segmentStartX(segment), pivotY + solver.segmentStartY(segment), pivotZ + solver.segmentStartZ(segment), scratch
         )) {
            return;
         }

         double startX = scratch[0];
         double startY = scratch[1];
         double startZ = scratch[2];
         if (!toWorldPoint(state, pivotX + solver.segmentEndX(segment), pivotY + solver.segmentEndY(segment), pivotZ + solver.segmentEndZ(segment), scratch)) {
            return;
         }

         NEIGHBOURS.addCapsule(entry, startX, startY, startZ, scratch[0], scratch[1], scratch[2], 0.055F);
      }

      int lanternSegment = solver.lanternSegmentIndex();
      double axisX = solver.segmentEndX(lanternSegment) - solver.segmentStartX(lanternSegment);
      double axisY = solver.segmentEndY(lanternSegment) - solver.segmentStartY(lanternSegment);
      double axisZ = solver.segmentEndZ(lanternSegment) - solver.segmentStartZ(lanternSegment);
      double axisLength = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
      if (axisLength < 1.0E-8) {
         axisX = 0.0;
         axisY = -1.0;
         axisZ = 0.0;
      } else {
         axisX /= axisLength;
         axisY /= axisLength;
         axisZ /= axisLength;
      }

      int lanternNode = solver.lanternNodeIndex();
      double centreX = pivotX + solver.nodeX(lanternNode);
      double centreY = pivotY + solver.nodeY(lanternNode);
      double centreZ = pivotZ + solver.nodeZ(lanternNode);
      if (toWorldPoint(
         state,
         centreX - axisX * lanternCapsuleHalfLength(state),
         centreY - axisY * lanternCapsuleHalfLength(state),
         centreZ - axisZ * lanternCapsuleHalfLength(state),
         scratch
      )) {
         double lanternStartX = scratch[0];
         double lanternStartY = scratch[1];
         double lanternStartZ = scratch[2];
         if (toWorldPoint(
            state,
            centreX + axisX * lanternCapsuleHalfLength(state),
            centreY + axisY * lanternCapsuleHalfLength(state),
            centreZ + axisZ * lanternCapsuleHalfLength(state),
            scratch
         )) {
            NEIGHBOURS.addCapsule(entry, lanternStartX, lanternStartY, lanternStartZ, scratch[0], scratch[1], scratch[2], lanternColliderRadius(state));
            NEIGHBOURS.close(entry);
         }
      }
   }

   private static void collectNeighbours(LanternCollisionPhysics.State state, BlockPos pos, int chainCount) {
      NEIGHBOUR_SCRATCH.clear();
      if (!NEIGHBOURS.isEmpty() && state.body.neighbourContacts()) {
         LanternXpbdSolver solver = state.solver;
         double pivotX = state.body.pivotX(pos.getX());
         double pivotY = state.body.pivotY(pos.getY(), chainCount);
         double pivotZ = state.body.pivotZ(pos.getZ());
         double[] scratch = WORLD_POINT_SCRATCH;
         double reach = solver.maxReachFromPivot() + lanternCapsuleHalfLength(state) + Math.max(lanternColliderRadius(state), 0.055F) + 0.5;
         double[] anchor = NEIGHBOUR_ANCHOR_SCRATCH;
         if (toWorldPoint(
            state,
            pivotX + solver.nodeX(solver.lanternNodeIndex()),
            pivotY + solver.nodeY(solver.lanternNodeIndex()),
            pivotZ + solver.nodeZ(solver.lanternNodeIndex()),
            anchor
         )) {
            if (!(reach < 4.0)) {
               NEIGHBOURS.collectNear(anchor[0], anchor[1], anchor[2], neighbourId(state, pos), NEIGHBOUR_SCRATCH);
            } else if (toWorldPoint(state, pivotX, pivotY, pivotZ, scratch)) {
               NEIGHBOURS.collectNear(scratch[0], scratch[1], scratch[2], reach, anchor[0], anchor[1], anchor[2], neighbourId(state, pos), NEIGHBOUR_SCRATCH);
            }
         }
      }
   }

   private static void applyNeighbourConstraints(LanternCollisionPhysics.State state, BlockPos pos, int chainCount) {
      if (!NEIGHBOUR_SCRATCH.isEmpty()) {
         LanternXpbdSolver solver = state.solver;
         double pivotX = state.body.pivotX(pos.getX());
         double pivotY = state.body.pivotY(pos.getY(), chainCount);
         double pivotZ = state.body.pivotZ(pos.getZ());
         double[] scratch = WORLD_POINT_SCRATCH;

         for (int segment = 0; segment <= chainCount; segment++) {
            boolean isLantern = segment == solver.lanternSegmentIndex();
            double radius = isLantern ? lanternColliderRadius(state) : 0.055F;
            if (!toWorldPoint(
               state, pivotX + solver.segmentStartX(segment), pivotY + solver.segmentStartY(segment), pivotZ + solver.segmentStartZ(segment), scratch
            )) {
               return;
            }

            double startX = scratch[0];
            double startY = scratch[1];
            double startZ = scratch[2];
            if (!toWorldPoint(state, pivotX + solver.segmentEndX(segment), pivotY + solver.segmentEndY(segment), pivotZ + solver.segmentEndZ(segment), scratch)
               )
             {
               return;
            }

            addNeighbourContacts(state, segment, isLantern, startX, startY, startZ, scratch[0], scratch[1], scratch[2], radius);
         }
      }
   }

   private static void addNeighbourContacts(
      LanternCollisionPhysics.State state,
      int segmentIndex,
      boolean nodeContact,
      double ax,
      double ay,
      double az,
      double bx,
      double by,
      double bz,
      double radius
   ) {
      LanternCollisionMath.Contact found = NEIGHBOUR_CONTACT;
      if (LanternNeighbourRegistry.deepestContact(NEIGHBOUR_SCRATCH, ax, ay, az, bx, by, bz, radius, state.environmentContact, found)) {
         double deepest = found.penetration * 0.5;
         double deepestT = found.firstT;
         double[] normal = frameWorldDirectionToLocal(state, found.normalX, found.normalY, found.normalZ);
         if (normal != null) {
            double lengthSq = normal[0] * normal[0] + normal[1] * normal[1] + normal[2] * normal[2];
            if (!(lengthSq < 1.0E-10)) {
               double scale = 1.0 / Math.sqrt(lengthSq);
               double nx = normal[0] * scale;
               double ny = normal[1] * scale;
               double nz = normal[2] * scale;
               LanternPhysicsDebug.countNeighbourContact();
               if (nodeContact) {
                  state.solver.addNodeContact(state.solver.lanternNodeIndex(), nx, ny, nz, deepest, 0.05F, 0.3F);
               } else {
                  state.solver.addSegmentContact(segmentIndex, deepestT, nx, ny, nz, deepest, 0.05F, 0.3F);
               }
            }
         }
      }
   }

   private static boolean isSimulatedLanternBlock(Level world, BlockState blockState, BlockPos pos) {
      return !LanternChainHelper.isSupportedHangingLantern(blockState)
            && !AuroraWallLanterns.isDrivenIn(world, blockState)
            && !ClientWallLanterns.isDrivenIn(world, blockState)
            && !AddonBodies.isDrivenIn(world, blockState)
         ? LanternChainHelper.isVerticalChain(blockState)
            && (LanternChainHelper.isChainBelowConnectedToLantern(world, pos) || FreeChainColumns.role(pos.getX(), pos.getY(), pos.getZ()) != 0)
         : true;
   }

   private static boolean isLanternAssemblyBlock(int lanternX, int lanternY, int lanternZ, int chainCount, int blockX, int blockY, int blockZ) {
      if (blockX != lanternX || blockZ != lanternZ) {
         return false;
      }

      if (blockY == lanternY) {
         return true;
      }

      int dy = blockY - lanternY;
      return dy > 0 && dy <= chainCount;
   }

   private static void applyTransformedEnvironmentColliderConstraints(BlockPos lanternPos, LanternCollisionPhysics.State state, int chainCount) {
      LanternXpbdSolver solver = state.solver;
      double pivotX = state.body.pivotX(lanternPos.getX());
      double pivotY = state.body.pivotY(lanternPos.getY(), chainCount);
      double pivotZ = state.body.pivotZ(lanternPos.getZ());

      for (int segment = 0; segment < chainCount; segment++) {
         addTransformedEnvironmentCapsule(
            state,
            segment,
            false,
            pivotX + solver.segmentStartX(segment),
            pivotY + solver.segmentStartY(segment),
            pivotZ + solver.segmentStartZ(segment),
            pivotX + solver.segmentEndX(segment),
            pivotY + solver.segmentEndY(segment),
            pivotZ + solver.segmentEndZ(segment),
            0.055F
         );
      }

      int lanternSegment = solver.lanternSegmentIndex();
      int lanternNode = solver.lanternNodeIndex();
      double axisX = solver.segmentEndX(lanternSegment) - solver.segmentStartX(lanternSegment);
      double axisY = solver.segmentEndY(lanternSegment) - solver.segmentStartY(lanternSegment);
      double axisZ = solver.segmentEndZ(lanternSegment) - solver.segmentStartZ(lanternSegment);
      double length = Math.sqrt(axisX * axisX + axisY * axisY + axisZ * axisZ);
      if (length < 1.0E-8) {
         axisX = 0.0;
         axisY = -1.0;
         axisZ = 0.0;
      } else {
         axisX /= length;
         axisY /= length;
         axisZ /= length;
      }

      double centerX = pivotX + solver.nodeX(lanternNode);
      double centerY = pivotY + solver.nodeY(lanternNode);
      double centerZ = pivotZ + solver.nodeZ(lanternNode);
      addTransformedEnvironmentCapsule(
         state,
         lanternSegment,
         true,
         centerX - axisX * lanternCapsuleHalfLength(state),
         centerY - axisY * lanternCapsuleHalfLength(state),
         centerZ - axisZ * lanternCapsuleHalfLength(state),
         centerX + axisX * lanternCapsuleHalfLength(state),
         centerY + axisY * lanternCapsuleHalfLength(state),
         centerZ + axisZ * lanternCapsuleHalfLength(state),
         lanternColliderRadius(state)
      );
   }

   private static void addTransformedEnvironmentCapsule(
      LanternCollisionPhysics.State state,
      int segmentIndex,
      boolean nodeContact,
      double localAx,
      double localAy,
      double localAz,
      double localBx,
      double localBy,
      double localBz,
      double radius
   ) {
      double[] a = frameLocalPointToWorld(state, localAx, localAy, localAz);
      double[] b = frameLocalPointToWorld(state, localBx, localBy, localBz);
      if (a != null && b != null) {
         double ax = a[0];
         double ay = a[1];
         double az = a[2];
         double bx = b[0];
         double by = b[1];
         double bz = b[2];
         int minX = Mth.floor(Math.min(ax, bx) - radius);
         int minY = Mth.floor(Math.min(ay, by) - radius);
         int minZ = Mth.floor(Math.min(az, bz) - radius);
         int maxX = Mth.floor(Math.max(ax, bx) + radius - 1.0E-7F);
         int maxY = Mth.floor(Math.max(ay, by) + radius - 1.0E-7F);
         int maxZ = Mth.floor(Math.max(az, bz) + radius - 1.0E-7F);
         Level frameLevel = state.frameRealWorld();
         if (frameLevel != null) {
            MutableBlockPos mutablePos = new MutableBlockPos();
            LanternCollisionMath.Contact contact = state.environmentContact;
            double deepest = 0.0;
            double worldNormalX = 0.0;
            double worldNormalY = 0.0;
            double worldNormalZ = 0.0;
            double deepestT = 0.0;

            for (int x = minX; x <= maxX; x++) {
               for (int y = minY; y <= maxY; y++) {
                  for (int z = minZ; z <= maxZ; z++) {
                     mutablePos.set(x, y, z);
                     BlockState blockState = frameLevel.getBlockState(mutablePos);
                     if (!blockState.isAir() && !isSimulatedLanternBlock(frameLevel, blockState, mutablePos)) {
                        VoxelShape shape = blockState.getCollisionShape(frameLevel, mutablePos);
                        if (!shape.isEmpty()) {
                           for (AABB localBox : shape.toAabbs()) {
                              if (LanternCollisionMath.capsuleAabb(
                                    ax,
                                    ay,
                                    az,
                                    bx,
                                    by,
                                    bz,
                                    radius,
                                    localBox.minX + x,
                                    localBox.minY + y,
                                    localBox.minZ + z,
                                    localBox.maxX + x,
                                    localBox.maxY + y,
                                    localBox.maxZ + z,
                                    contact
                                 )
                                 && !(contact.penetration <= deepest)) {
                                 deepest = contact.penetration;
                                 worldNormalX = contact.normalX;
                                 worldNormalY = contact.normalY;
                                 worldNormalZ = contact.normalZ;
                                 deepestT = contact.firstT;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!(deepest <= 0.0)) {
               double[] normal = frameWorldDirectionToLocal(state, worldNormalX, worldNormalY, worldNormalZ);
               if (normal != null) {
                  double lengthSq = normal[0] * normal[0] + normal[1] * normal[1] + normal[2] * normal[2];
                  if (!(lengthSq < 1.0E-10)) {
                     double scale = 1.0 / Math.sqrt(lengthSq);
                     double nx = normal[0] * scale;
                     double ny = normal[1] * scale;
                     double nz = normal[2] * scale;
                     if (nodeContact) {
                        state.solver.addNodeContact(state.solver.lanternNodeIndex(), nx, ny, nz, deepest, 0.08F, 0.22F);
                     } else {
                        state.solver.addSegmentContact(segmentIndex, deepestT, nx, ny, nz, deepest, 0.08F, 0.22F);
                     }
                  }
               }
            }
         }
      }
   }

   private static LanternPhysicsTuning getPhysicsTuning() {
      return PHYSICS_TUNING_CACHE.get(SwingingLanterns.CONFIG);
   }

   private static float getHitForceMultiplier() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      float value = cfg != null ? cfg.hitSwingForceMultiplier : 0.0F;
      return Mth.clamp(value, 0.0F, 2.0F);
   }

   private static float getKnockbackScalePerLevel() {
      LanternConfig cfg = SwingingLanterns.CONFIG;
      float value = cfg != null ? cfg.physicsHitKnockbackPerLevel : 2.75F;
      return Mth.clamp(value, 0.0F, 5.0F);
   }

   private static double entityDeltaX(Entity entity) {
      return clampEntityDelta(entity.getX() - entity.xo);
   }

   private static double entityDeltaY(Entity entity) {
      return clampEntityDelta(entity.getY() - entity.yo);
   }

   private static double entityDeltaZ(Entity entity) {
      return clampEntityDelta(entity.getZ() - entity.zo);
   }

   private static double clampEntityDelta(double delta) {
      return Double.isFinite(delta) && Math.abs(delta) <= 8.0 ? delta : 0.0;
   }

   private static float getPassiveImpactForceMultiplier() {
      return 1.0F;
   }

   private static void playLanternHitSound(LanternCollisionPhysics.State state, Level world, BlockPos pos) {
      if (state == null || !state.body.serverAuthoredSwings()) {
         BlockState blockState = world.getBlockState(pos);
         SoundEvent sound = blockState.getSoundType().getHitSound();
         Level frameLevel = state == null ? null : state.frameRealWorld();
         Level soundWorld = frameLevel != null ? frameLevel : world;
         boolean onContraption = state != null && Double.isFinite(state.worldAnchorX);
         double soundX = onContraption ? state.worldAnchorX : pos.getX() + 0.5;
         double soundY = onContraption ? state.worldAnchorY : pos.getY() + 0.5;
         double soundZ = onContraption ? state.worldAnchorZ : pos.getZ() + 0.5;
         Minecraft client = Minecraft.getInstance();
         soundWorld.playSound(client == null ? null : client.player, soundX, soundY, soundZ, sound, SoundSource.BLOCKS, 0.8F, 1.0F);
      }
   }

   private record EntityCollisionImpulse(int segmentIndex, double segmentT, double impulseX, double impulseY, double impulseZ, boolean fromPlayer) {
      private static final LanternCollisionPhysics.EntityCollisionImpulse ZERO = new LanternCollisionPhysics.EntityCollisionImpulse(
         -2, 1.0, 0.0, 0.0, 0.0, false
      );

      private boolean hasImpulse() {
         return this.impulseX * this.impulseX + this.impulseY * this.impulseY + this.impulseZ * this.impulseZ > 1.0E-10;
      }
   }

   static final class State {
      private float chainAngleX = 0.0F;
      private float chainAngleZ = 0.0F;
      private float previousChainAngleX = 0.0F;
      private float previousChainAngleZ = 0.0F;
      private float chainVelocityX = 0.0F;
      private float chainVelocityZ = 0.0F;
      private float lanternAngleX = 0.0F;
      private float lanternAngleZ = 0.0F;
      private float previousLanternAngleX = 0.0F;
      private float previousLanternAngleZ = 0.0F;
      private float lanternVelocityX = 0.0F;
      private float lanternVelocityZ = 0.0F;
      private final LanternSimulationClock simulationClock = new LanternSimulationClock();
      private final LanternXpbdSolver solver = new LanternXpbdSolver();
      private final LanternEntityCollisionProbe entityCollisionProbe = new LanternEntityCollisionProbe();
      private LanternBodyProfile body = LanternBodyProfile.HANGING;
      private final LanternCollisionMath.Contact environmentContact = new LanternCollisionMath.Contact();
      private float windTargetTiltX = 0.0F;
      private float chainPushScale = 1.0F;
      private float struckTwist;
      private double struckAxisX;
      private double struckAxisZ;
      private double struckTwistAngle;
      private double struckTwistVelocity;
      private double struckTwistTime = Double.NaN;
      private float windTargetTiltZ = 0.0F;
      private double gravityDirectionX = 0.0;
      private double gravityDirectionY = -1.0;
      private double gravityDirectionZ = 0.0;
      private double frameVelocityX = 0.0;
      private double frameVelocityY = 0.0;
      private double frameVelocityZ = 0.0;
      private double frameAccelerationX = 0.0;
      private double frameAccelerationY = 0.0;
      private double frameAccelerationZ = 0.0;
      private double frameSpinX = 0.0;
      private double frameSpinY = 0.0;
      private double frameSpinZ = 0.0;
      private double lastFrameSampleTime = Double.NaN;
      private double worldAnchorX = Double.NaN;
      private double worldAnchorY = Double.NaN;
      private double worldAnchorZ = Double.NaN;
      private WeakReference<Level> frameVirtualWorldRef = null;
      private WeakReference<Level> frameRealWorldRef = null;
      private int frameEntityId = -1;
      private float framePartialTick = 0.0F;
      private long lastCollisionSampleTick = Long.MIN_VALUE;
      private int collisionCooldownTicks = 0;
      private long lastBlockHitImpulseTick = Long.MIN_VALUE;
      private long lastLocalImpulseMs = Long.MIN_VALUE;
      private long lastServerSwingMs = Long.MIN_VALUE;
      private SwingListener swingListener = SwingListener.NONE;
      private long swingListenerPos;
      private boolean localPlayerPushing;
      private long lastProjectileSweepTick = Long.MIN_VALUE;
      private LanternFrameTransform frameTransform = null;
      private long lastExplosionBurstSequence = Long.MIN_VALUE;
      private float handHitLimiterRelax = 0.0F;
      private float handHitOscillation = 0.0F;
      private float windSuppression = 0.0F;
      private long lastPlayerCollisionTick = Long.MIN_VALUE;
      private boolean playerCollisionLatched = false;
      private boolean leanLatched = false;
      private long physicsWakeUntilTick = Long.MIN_VALUE;

      Level frameVirtualWorld() {
         return this.frameVirtualWorldRef == null ? null : this.frameVirtualWorldRef.get();
      }

      Level frameRealWorld() {
         return this.frameRealWorldRef == null ? null : this.frameRealWorldRef.get();
      }

      void setFrameLevels(Level virtual, Level real) {
         if ((this.frameVirtualWorldRef == null ? null : this.frameVirtualWorldRef.get()) != virtual) {
            this.frameVirtualWorldRef = virtual == null ? null : new WeakReference<>(virtual);
         }

         if ((this.frameRealWorldRef == null ? null : this.frameRealWorldRef.get()) != real) {
            this.frameRealWorldRef = real == null ? null : new WeakReference<>(real);
         }
      }

      float angleX() {
         return this.chainAngleX + this.lanternAngleX;
      }

      float renderAngleX() {
         return this.simulationClock.interpolateAngle(this.previousChainAngleX + this.previousLanternAngleX, this.chainAngleX + this.lanternAngleX);
      }

      float angleZ() {
         return this.chainAngleZ + this.lanternAngleZ;
      }

      float renderAngleZ() {
         return this.simulationClock.interpolateAngle(this.previousChainAngleZ + this.previousLanternAngleZ, this.chainAngleZ + this.lanternAngleZ);
      }

      float chainAngleX() {
         return this.simulationClock.interpolateAngle(this.previousChainAngleX, this.chainAngleX);
      }

      float chainAngleZ() {
         return this.simulationClock.interpolateAngle(this.previousChainAngleZ, this.chainAngleZ);
      }

      float windSuppression() {
         return this.windSuppression;
      }

      int renderSegmentCount() {
         return this.solver.segmentCount();
      }

      float renderSegmentStartX(int segment) {
         return segment == 0 ? 0.0F : this.renderNodeX(segment - 1);
      }

      float renderSegmentStartY(int segment) {
         return segment == 0 ? 0.0F : this.renderNodeY(segment - 1);
      }

      float renderSegmentStartZ(int segment) {
         return segment == 0 ? 0.0F : this.renderNodeZ(segment - 1);
      }

      float renderSegmentEndX(int segment) {
         return this.renderNodeX(segment);
      }

      float renderSegmentEndY(int segment) {
         return this.renderNodeY(segment);
      }

      float renderSegmentEndZ(int segment) {
         return this.renderNodeZ(segment);
      }

      double renderReach(int segments) {
         float alpha = this.simulationClock.interpolationAlpha();
         int count = Math.min(segments, this.solver.segmentCount());
         double farthestSquared = 0.0;

         for (int node = 0; node < count; node++) {
            double x = (float)(this.solver.previousNodeX(node) + (this.solver.nodeX(node) - this.solver.previousNodeX(node)) * alpha);
            double y = (float)(this.solver.previousNodeY(node) + (this.solver.nodeY(node) - this.solver.previousNodeY(node)) * alpha);
            double z = (float)(this.solver.previousNodeZ(node) + (this.solver.nodeZ(node) - this.solver.previousNodeZ(node)) * alpha);
            farthestSquared = Math.max(farthestSquared, x * x + y * y + z * z);
         }

         return Math.sqrt(farthestSquared);
      }

      private float renderNodeX(int node) {
         float alpha = this.simulationClock.interpolationAlpha();
         return (float)(this.solver.previousNodeX(node) + (this.solver.nodeX(node) - this.solver.previousNodeX(node)) * alpha);
      }

      private float renderNodeY(int node) {
         float alpha = this.simulationClock.interpolationAlpha();
         return (float)(this.solver.previousNodeY(node) + (this.solver.nodeY(node) - this.solver.previousNodeY(node)) * alpha);
      }

      private float renderNodeZ(int node) {
         float alpha = this.simulationClock.interpolationAlpha();
         return (float)(this.solver.previousNodeZ(node) + (this.solver.nodeZ(node) - this.solver.previousNodeZ(node)) * alpha);
      }

      private void captureInterpolationSnapshot() {
         this.previousChainAngleX = this.chainAngleX;
         this.previousChainAngleZ = this.chainAngleZ;
         this.previousLanternAngleX = this.lanternAngleX;
         this.previousLanternAngleZ = this.lanternAngleZ;
      }

      private void synchronizeInterpolationState() {
         this.captureInterpolationSnapshot();
      }

      private void synchronizeFromSolver() {
         this.chainAngleX = this.solver.chainAngleX();
         this.chainAngleZ = this.solver.chainAngleZ();
         this.lanternAngleX = this.solver.lanternAngleX();
         this.lanternAngleZ = this.solver.lanternAngleZ();
         this.chainVelocityX = this.solver.chainAngularVelocityX();
         this.chainVelocityZ = this.solver.chainAngularVelocityZ();
         this.lanternVelocityX = this.solver.lanternAngularVelocityX();
         this.lanternVelocityZ = this.solver.lanternAngularVelocityZ();
      }

      private void resetPhysics() {
         this.chainAngleX = 0.0F;
         this.chainAngleZ = 0.0F;
         this.chainVelocityX = 0.0F;
         this.chainVelocityZ = 0.0F;
         this.lanternAngleX = 0.0F;
         this.lanternAngleZ = 0.0F;
         this.lanternVelocityX = 0.0F;
         this.lanternVelocityZ = 0.0F;
         this.solver.reset(0);
         this.struckTwistAngle = 0.0;
         this.struckTwistVelocity = 0.0;
         this.struckTwistTime = Double.NaN;
         this.windTargetTiltX = this.windTargetTiltZ = 0.0F;
         this.gravityDirectionX = 0.0;
         this.gravityDirectionY = -1.0;
         this.gravityDirectionZ = 0.0;
         this.frameVelocityX = this.frameVelocityY = this.frameVelocityZ = 0.0;
         this.frameSpinX = this.frameSpinY = this.frameSpinZ = 0.0;
         this.frameAccelerationX = this.frameAccelerationY = this.frameAccelerationZ = 0.0;
         this.lastFrameSampleTime = Double.NaN;
         this.worldAnchorX = this.worldAnchorY = this.worldAnchorZ = Double.NaN;
         this.frameVirtualWorldRef = null;
         this.frameRealWorldRef = null;
         this.frameTransform = null;
         this.frameEntityId = -1;
         this.framePartialTick = 0.0F;
         this.synchronizeInterpolationState();
         this.simulationClock.reset();
         this.lastCollisionSampleTick = Long.MIN_VALUE;
         this.collisionCooldownTicks = 0;
         this.lastBlockHitImpulseTick = Long.MIN_VALUE;
         this.handHitLimiterRelax = 0.0F;
         this.handHitOscillation = 0.0F;
         this.windSuppression = 0.0F;
         this.lastPlayerCollisionTick = Long.MIN_VALUE;
         this.playerCollisionLatched = false;
         this.leanLatched = false;
         this.physicsWakeUntilTick = Long.MIN_VALUE;
      }
   }
}

package dev.rilith.swinginglanterns.physics;

import dev.rilith.swinginglanterns.client.ui.preview.PreviewDynamics;
import dev.rilith.swinginglanterns.client.ui.preview.PreviewWind;
import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.LanternConfig;

public final class PreviewPhysicsWorld implements PreviewDynamics {
   static final double HERO_PUNCH_MATCH = 1.65;
   public static final double K_PREVIEW = Math.toRadians(1.0) * 0.62 * 1.65;
   static final double HANGER_NODE_MASS_PER_BODY_MASS = 0.5;
   static final float WIND_SUPPRESSION_FROM_HIT = 0.98F;
   static final float WIND_SUPPRESSION_FROM_BLAST = 0.72F;
   static final float WIND_SUPPRESSION_DECAY_PER_TICK = 0.02F;
   private static final double BLAST_FORCE_MULTIPLIER = 1.0;
   private static final double REST_ENERGY = 1.0E-6;
   private final LanternXpbdSolver[] solvers = new LanternXpbdSolver[6];
   private final LanternSimulationClock[] clocks = new LanternSimulationClock[6];
   private final LanternBodyProfile[] profiles = new LanternBodyProfile[6];
   private final int[] links = new int[6];
   private final float[] windTiltX = new float[6];
   private final float[] windTiltZ = new float[6];
   private final float[] suppression = new float[6];
   private LanternPhysicsTuning tuning;
   private int lastSubsteps;

   public PreviewPhysicsWorld() {
      for (int i = 0; i < 6; i++) {
         this.solvers[i] = new LanternXpbdSolver();
         this.clocks[i] = new LanternSimulationClock();
      }
   }

   @Override
   public void setBody(int index, LanternBodyProfile profile, int links, boolean lantern) {
      if (profile == null) {
         this.clearBody(index);
      } else {
         int count = Math.max(0, Math.min(7, links));
         boolean fresh = this.profiles[index] == null;
         if (fresh || !profile.equals(this.profiles[index]) || count != this.links[index]) {
            LanternXpbdSolver solver = this.solvers[index];
            this.profiles[index] = profile;
            this.links[index] = count;
            solver.setLanternSuspensionLength(profile.suspensionLength());
            solver.setHinge(profile.hingeX(), profile.hingeZ());
            solver.setMaxSwingAngle(profile.maxAngleRadians());
            solver.setImpulseScale(profile.impulseScale() * PreviewWind.chainSwingScale(count));
            solver.setHangerLength(profile.hangerLength());
            solver.setLanternMass(profile.mass());
            solver.setHangerNodeMass(profile.hangerLength() > 0.0 ? profile.mass() * 0.5 : 0.0);
            if (fresh) {
               solver.reset(count);
               this.clocks[index].reset();
               this.suppression[index] = 0.0F;
            } else {
               solver.ensureTopology(count);
            }
         }
      }
   }

   @Override
   public void clearBody(int index) {
      this.profiles[index] = null;
      this.windTiltX[index] = 0.0F;
      this.windTiltZ[index] = 0.0F;
      this.suppression[index] = 0.0F;
      this.clocks[index].reset();
   }

   @Override
   public boolean hasBody(int index) {
      return this.profiles[index] != null;
   }

   @Override
   public void setWind(int index, float tiltX, float tiltZ) {
      this.windTiltX[index] = Float.isFinite(tiltX) ? LanternWindForce.clampTilt(tiltX) : 0.0F;
      this.windTiltZ[index] = Float.isFinite(tiltZ) ? LanternWindForce.clampTilt(tiltZ) : 0.0F;
   }

   @Override
   public int advance(double timeTicks, LanternConfig config) {
      LanternPhysicsTuning current = this.tuningFor(config);
      double gravity = Math.toRadians(current.pendulumGravity());
      float stepDt = 0.2F;
      int most = 0;

      for (int i = 0; i < 6; i++) {
         LanternBodyProfile profile = this.profiles[i];
         if (profile != null) {
            int steps = this.clocks[i].advance(timeTicks);
            most = Math.max(most, steps);
            if (steps > 0) {
               double windX = LanternWindForce.accelX(gravity, this.windTiltZ[i]);
               double windZ = LanternWindForce.accelZ(gravity, this.windTiltX[i]);
               double timeScale = profile.timeScale();
               float simulatedDt = timeScale == 1.0 ? stepDt : (float)(stepDt * timeScale);
               LanternXpbdSolver solver = this.solvers[i];

               for (int s = 0; s < steps; s++) {
                  solver.beginStep(this.links[i], simulatedDt, current, 0.0, -1.0, 0.0, windX, 0.0, windZ);
                  solver.endStep();
                  this.suppression[i] = Math.max(0.0F, this.suppression[i] - 0.02F * stepDt);
               }
            }
         }
      }

      this.lastSubsteps = most;
      return most;
   }

   public int lastSubsteps() {
      return this.lastSubsteps;
   }

   private LanternPhysicsTuning tuningFor(LanternConfig config) {
      LanternPhysicsTuning current = this.tuning;
      if (config == null) {
         if (current == null) {
            current = LanternPhysicsTuning.fromConfig(new LanternConfig());
            this.tuning = current;
         }

         return current;
      } else {
         if (current == null || !current.matches(config)) {
            current = LanternPhysicsTuning.fromConfig(config);
            this.tuning = current;
         }

         return current;
      }
   }

   @Override
   public int segmentCount(int index) {
      return this.profiles[index] != null ? this.solvers[index].segmentCount() : 0;
   }

   @Override
   public void segment(int index, int segment, float[] out) {
      LanternXpbdSolver solver = this.solvers[index];
      if (this.profiles[index] != null && segment >= 0 && segment < solver.segmentCount()) {
         float alpha = this.clocks[index].interpolationAlpha();
         float sx = segment == 0 ? 0.0F : node(solver, segment - 1, 0, alpha);
         float sy = segment == 0 ? 0.0F : node(solver, segment - 1, 1, alpha);
         float sz = segment == 0 ? 0.0F : node(solver, segment - 1, 2, alpha);
         float dx = node(solver, segment, 0, alpha) - sx;
         float dy = node(solver, segment, 1, alpha) - sy;
         float dz = node(solver, segment, 2, alpha) - sz;
         float length = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
         out[0] = sx;
         out[1] = sy;
         out[2] = sz;
         if (length > 1.0E-6F && Float.isFinite(length)) {
            out[3] = dx / length;
            out[4] = dy / length;
            out[5] = dz / length;
         } else {
            out[3] = 0.0F;
            out[4] = -1.0F;
            out[5] = 0.0F;
         }
      } else {
         out[0] = out[1] = out[2] = 0.0F;
         out[3] = 0.0F;
         out[4] = -1.0F;
         out[5] = 0.0F;
      }
   }

   private static float node(LanternXpbdSolver solver, int index, int axis, float alpha) {
      double previous;
      double now;
      if (axis == 0) {
         previous = solver.previousNodeX(index);
         now = solver.nodeX(index);
      } else if (axis == 1) {
         previous = solver.previousNodeY(index);
         now = solver.nodeY(index);
      } else {
         previous = solver.previousNodeZ(index);
         now = solver.nodeZ(index);
      }

      return (float)(previous + (now - previous) * alpha);
   }

   @Override
   public boolean simulates() {
      return true;
   }

   @Override
   public boolean hit(int index, double dirX, double dirY, double dirZ, LanternConfig config) {
      if (this.profiles[index] != null && finiteUnit(dirX, dirY, dirZ)) {
         float force = config != null ? Math.max(0.0F, Math.min(2.0F, config.hitSwingForceMultiplier)) : 1.0F;
         if (!(force > 0.0F)) {
            return false;
         }

         double impulse = K_PREVIEW * this.tuningFor(config).blockHitImpulse() * force;
         this.solvers[index].applyImpulseToLantern(dirX * impulse, dirY * impulse, dirZ * impulse);
         this.suppression[index] = Math.max(this.suppression[index], 0.98F);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean gust(int index, double dirX, double dirZ, double strength) {
      if (this.profiles[index] != null && strength > 0.0 && finiteUnit(dirX, 0.0, dirZ)) {
         LanternXpbdSolver solver = this.solvers[index];
         double scale = solver.impulseScale();
         double shove = strength * solver.lanternMass();
         solver.setImpulseScale(1.0);
         solver.applyImpulseToLantern(dirX * shove, 0.0, dirZ * shove);
         solver.setImpulseScale(scale);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean blast(int index, double offsetX, double offsetY, double offsetZ, double reach, double speed) {
      if (this.profiles[index] == null) {
         return false;
      }

      double distance = Math.sqrt(offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ);
      double shove = LanternExplosionBurstQueue.speedAt(distance, reach, speed);
      if (shove <= 0.0) {
         return false;
      }

      double directionX = 1.0;
      double directionY = 0.0;
      double directionZ = 0.0;
      if (distance > 1.0E-4) {
         directionX = offsetX / distance;
         directionY = offsetY / distance;
         directionZ = offsetZ / distance;
      }

      double scale = LanternExplosionBurstQueue.impactImpulseScale(shove, 1.0);
      double impulseX = directionX * shove * scale;
      double impulseY = directionY * shove * scale;
      double impulseZ = directionZ * shove * scale;
      double magnitude = Math.sqrt(impulseX * impulseX + impulseY * impulseY + impulseZ * impulseZ);
      if (magnitude > 0.32) {
         double cap = 0.32 / magnitude;
         impulseX *= cap;
         impulseY *= cap;
         impulseZ *= cap;
      }

      this.solvers[index].applyImpulseToLantern(impulseX, impulseY, impulseZ);
      this.suppression[index] = Math.max(this.suppression[index], 0.72F);
      return true;
   }

   @Override
   public float windSuppression(int index) {
      return this.suppression[index];
   }

   @Override
   public boolean resting(int index) {
      return this.profiles[index] == null || this.solvers[index].kineticEnergy() < 1.0E-6;
   }

   public double kineticEnergy(int index) {
      return this.profiles[index] == null ? 0.0 : this.solvers[index].kineticEnergy();
   }

   @Override
   public void reset() {
      for (int i = 0; i < 6; i++) {
         if (this.profiles[i] != null) {
            this.solvers[i].reset(this.links[i]);
         }

         this.clocks[i].reset();
         this.suppression[i] = 0.0F;
      }
   }

   private static boolean finiteUnit(double x, double y, double z) {
      double length = x * x + y * y + z * z;
      return Double.isFinite(length) && length > 1.0E-12;
   }
}

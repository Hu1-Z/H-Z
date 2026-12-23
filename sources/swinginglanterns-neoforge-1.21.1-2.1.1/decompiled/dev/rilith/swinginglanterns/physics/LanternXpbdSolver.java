package dev.rilith.swinginglanterns.physics;

public final class LanternXpbdSolver {
   public static final int MAX_CHAIN_SEGMENTS = 32;
   public static final int MAX_DYNAMIC_NODES = 33;
   private static final int DISTANCE_ITERATIONS = 8;
   private static final int CONTACT_RECOVERY_ITERATIONS = 3;
   private static final double CHAIN_SEGMENT_LENGTH = 1.0;
   private static final double LANTERN_SUSPENSION_LENGTH = 0.5;
   private static final double MIN_LANTERN_SUSPENSION_LENGTH = 0.05;
   private static final double MAX_LANTERN_SUSPENSION_LENGTH = 2.0;
   private static final double DAMPING_REFERENCE_LENGTH = 3.5;
   private static final double CHAIN_NODE_MASS = 0.18;
   private static final double LANTERN_MASS = 1.0;
   private static final double MIN_LANTERN_MASS = 0.18;
   private static final double MAX_LANTERN_MASS = 8.0;
   private static final double MAX_HANGER_LENGTH = 1.0;
   private static final double MAX_BEND_RADIANS = Math.toRadians(62.0);
   private static final double COS_MAX_BEND = Math.cos(MAX_BEND_RADIANS);
   private static final double POSITION_EPSILON = 1.0E-9;
   private static final double VELOCITY_EPSILON = 1.0E-8;
   private static final double MAX_NODE_SPEED = 3.25;
   private static final double STILL_AIR_FADE_START = 1.7875;
   private static final double STILL_AIR_FADE_END = 4.2250000000000005;
   private static final double MAX_EXTERNAL_ACCELERATION = 0.3;
   private static final double MAX_ROTATING_FRAME_ACCELERATION = 0.3;
   private static final double CONTACT_SLOP = 1.0E-4;
   private static final double CONTACT_CORRECTION = 0.82;
   private static final double ATTACHMENT_CONTACT_DEAD_ZONE = 0.08;
   private final double[] x = new double[33];
   private final double[] y = new double[33];
   private final double[] z = new double[33];
   private final double[] previousX = new double[33];
   private final double[] previousY = new double[33];
   private final double[] previousZ = new double[33];
   private final double[] stepStartX = new double[33];
   private final double[] stepStartY = new double[33];
   private final double[] stepStartZ = new double[33];
   private final double[] velocityX = new double[33];
   private final double[] velocityY = new double[33];
   private final double[] velocityZ = new double[33];
   private final double[] inverseMass = new double[33];
   private final double[] contactNormalX = new double[33];
   private final double[] contactNormalY = new double[33];
   private final double[] contactNormalZ = new double[33];
   private final double[] contactWeight = new double[33];
   private final double[] contactRestitution = new double[33];
   private final double[] contactFriction = new double[33];
   private int chainCount;
   private int nodeCount;
   private boolean initialized;
   private double lanternSuspensionLength = 0.5;
   private double hangerLength;
   private double lanternMass = 1.0;
   private double hangerNodeMass = 0.18;
   private double hingeAxisX;
   private double hingeAxisZ;
   private double maxSwingRadians;
   private double cosMaxSwing = 1.0;
   private double sinMaxSwing;
   private double impulseScale = 1.0;
   private double stepDownX;
   private double stepDownY = -1.0;
   private double stepDownZ;
   private final double[] centrifugalScratch = new double[3];
   private double stepSpinX;
   private double stepSpinY;
   private double stepSpinZ;
   private double stepStillAir;
   private boolean stepOpen;
   private double stepDt;
   private float previousChainAngleX;
   private float previousChainAngleZ;
   private float previousLanternAngleX;
   private float previousLanternAngleZ;
   private float chainAngleX;
   private float chainAngleZ;
   private float lanternAngleX;
   private float lanternAngleZ;
   private float chainAngularVelocityX;
   private float chainAngularVelocityZ;
   private float lanternAngularVelocityX;
   private float lanternAngularVelocityZ;

   public LanternXpbdSolver() {
      this.reset(0);
   }

   public void reset(int requestedChainCount) {
      this.chainCount = clampChainCount(requestedChainCount);
      this.nodeCount = this.chainCount + 1;
      double cursorY = 0.0;

      for (int i = 0; i < this.nodeCount; i++) {
         double length = this.segmentLength(i);
         cursorY -= length;
         this.x[i] = 0.0;
         this.y[i] = cursorY;
         this.z[i] = 0.0;
         this.previousX[i] = this.x[i];
         this.previousY[i] = this.y[i];
         this.previousZ[i] = this.z[i];
         this.stepStartX[i] = this.x[i];
         this.stepStartY[i] = this.y[i];
         this.stepStartZ[i] = this.z[i];
         this.velocityX[i] = 0.0;
         this.velocityY[i] = 0.0;
         this.velocityZ[i] = 0.0;
         this.inverseMass[i] = i == this.nodeCount - 1 ? 1.0 / this.lanternMass : (i == this.nodeCount - 2 ? 1.0 / this.hangerNodeMass : 5.555555555555555);
         this.clearContact(i);
      }

      for (int i = this.nodeCount; i < 33; i++) {
         this.x[i] = this.y[i] = this.z[i] = 0.0;
         this.previousX[i] = this.previousY[i] = this.previousZ[i] = 0.0;
         this.stepStartX[i] = this.stepStartY[i] = this.stepStartZ[i] = 0.0;
         this.velocityX[i] = this.velocityY[i] = this.velocityZ[i] = 0.0;
         this.inverseMass[i] = 0.0;
         this.clearContact(i);
      }

      this.chainAngleX = this.chainAngleZ = this.lanternAngleX = this.lanternAngleZ = 0.0F;
      this.previousChainAngleX = this.previousChainAngleZ = this.previousLanternAngleX = this.previousLanternAngleZ = 0.0F;
      this.chainAngularVelocityX = this.chainAngularVelocityZ = this.lanternAngularVelocityX = this.lanternAngularVelocityZ = 0.0F;
      this.initialized = true;
      this.stepOpen = false;
      this.stepDt = 0.0;
   }

   public boolean ensureTopology(int requestedChainCount) {
      int clamped = clampChainCount(requestedChainCount);
      if (this.initialized && clamped == this.chainCount) {
         return false;
      }

      this.reset(clamped);
      return true;
   }

   public boolean setLanternSuspensionLength(double length) {
      if (!Double.isFinite(length)) {
         return false;
      }

      double clamped = clamp(length, 0.05, 2.0);
      if (Math.abs(clamped - this.lanternSuspensionLength) < 1.0E-9) {
         return false;
      }

      this.lanternSuspensionLength = clamped;
      this.reset(this.chainCount);
      return true;
   }

   public double lanternSuspensionLength() {
      return this.lanternSuspensionLength;
   }

   public boolean setHangerLength(double length) {
      double clamped = Double.isFinite(length) ? clamp(length, 0.0, 1.0) : 0.0;
      if (Math.abs(clamped - this.hangerLength) < 1.0E-9) {
         return false;
      }

      this.hangerLength = clamped;
      this.reset(this.chainCount);
      return true;
   }

   public double hangerLength() {
      return this.hangerLength;
   }

   public void setLanternMass(double mass) {
      this.lanternMass = Double.isFinite(mass) ? clamp(mass, 0.18, 8.0) : 1.0;
      if (this.initialized) {
         this.inverseMass[this.nodeCount - 1] = 1.0 / this.lanternMass;
      }
   }

   public double lanternMass() {
      return this.lanternMass;
   }

   public void setHangerNodeMass(double mass) {
      this.hangerNodeMass = Double.isFinite(mass) ? clamp(mass, 0.18, 32.0) : 0.18;
      if (this.initialized && this.nodeCount >= 2) {
         this.inverseMass[this.nodeCount - 2] = 1.0 / this.hangerNodeMass;
      }
   }

   public double hangerNodeMass() {
      return this.hangerNodeMass;
   }

   public double maxReachFromPivot() {
      return this.assemblyLength();
   }

   private double assemblyLength() {
      double length = this.chainCount * 1.0 + this.lanternSuspensionLength;
      return this.chainCount > 0 ? length + this.hangerLength : length;
   }

   public boolean setHinge(double axisX, double axisZ) {
      double length = Math.sqrt(axisX * axisX + axisZ * axisZ);
      double normalizedX = 0.0;
      double normalizedZ = 0.0;
      if (Double.isFinite(length) && length > 1.0E-9) {
         normalizedX = axisX / length;
         normalizedZ = axisZ / length;
      }

      if (Math.abs(normalizedX - this.hingeAxisX) < 1.0E-9 && Math.abs(normalizedZ - this.hingeAxisZ) < 1.0E-9) {
         return false;
      }

      this.hingeAxisX = normalizedX;
      this.hingeAxisZ = normalizedZ;
      this.reset(this.chainCount);
      return true;
   }

   public void setMaxSwingAngle(double radians) {
      double clamped = Double.isFinite(radians) ? clamp(radians, 0.0, Math.PI / 2) : 0.0;
      this.maxSwingRadians = clamped;
      this.cosMaxSwing = Math.cos(clamped);
      this.sinMaxSwing = Math.sin(clamped);
   }

   public void setImpulseScale(double scale) {
      this.impulseScale = Double.isFinite(scale) ? Math.max(0.0, scale) : 1.0;
   }

   public double impulseScale() {
      return this.impulseScale;
   }

   public void beginStep(
      int requestedChainCount,
      double dtTicks,
      LanternPhysicsTuning tuning,
      double gravityDirectionX,
      double gravityDirectionY,
      double gravityDirectionZ,
      double externalAccelerationX,
      double externalAccelerationY,
      double externalAccelerationZ
   ) {
      this.beginStep(
         requestedChainCount,
         dtTicks,
         tuning,
         gravityDirectionX,
         gravityDirectionY,
         gravityDirectionZ,
         externalAccelerationX,
         externalAccelerationY,
         externalAccelerationZ,
         0.0,
         0.0,
         0.0
      );
   }

   public void beginStep(
      int requestedChainCount,
      double dtTicks,
      LanternPhysicsTuning tuning,
      double gravityDirectionX,
      double gravityDirectionY,
      double gravityDirectionZ,
      double externalAccelerationX,
      double externalAccelerationY,
      double externalAccelerationZ,
      double spinX,
      double spinY,
      double spinZ
   ) {
      if (tuning == null) {
         throw new IllegalArgumentException("tuning must not be null");
      }

      if (Double.isFinite(dtTicks) && !(dtTicks <= 0.0)) {
         this.ensureTopology(requestedChainCount);
         if (this.stepOpen) {
            throw new IllegalStateException("endStep must be called before beginStep");
         }

         this.stepOpen = true;
         this.stepDt = dtTicks;
         this.stepSpinX = spinX;
         this.stepSpinY = spinY;
         this.stepSpinZ = spinZ;
         this.previousChainAngleX = this.chainAngleX;
         this.previousChainAngleZ = this.chainAngleZ;
         this.previousLanternAngleX = this.lanternAngleX;
         this.previousLanternAngleZ = this.lanternAngleZ;
         double gravityLength = length(gravityDirectionX, gravityDirectionY, gravityDirectionZ);
         if (Double.isFinite(gravityLength) && !(gravityLength <= 1.0E-9)) {
            gravityDirectionX /= gravityLength;
            gravityDirectionY /= gravityLength;
            gravityDirectionZ /= gravityLength;
         } else {
            gravityDirectionX = 0.0;
            gravityDirectionY = -1.0;
            gravityDirectionZ = 0.0;
         }

         this.stepDownX = gravityDirectionX;
         this.stepDownY = gravityDirectionY;
         this.stepDownZ = gravityDirectionZ;
         externalAccelerationX = finiteClamped(externalAccelerationX, 0.3);
         externalAccelerationY = finiteClamped(externalAccelerationY, 0.3);
         externalAccelerationZ = finiteClamped(externalAccelerationZ, 0.3);
         double gravity = Math.toRadians(tuning.pendulumGravity());
         double accelerationX = gravityDirectionX * gravity + externalAccelerationX;
         double accelerationY = gravityDirectionY * gravity + externalAccelerationY;
         double accelerationZ = gravityDirectionZ * gravity + externalAccelerationZ;
         double totalLength = this.assemblyLength();
         double dampingScale = Math.sqrt(3.5 / Math.max(3.5, totalLength));
         double damping = Math.exp(-Math.max(0.0, tuning.pendulumDamping()) * dampingScale * dtTicks);
         double spinSquared = spinX * spinX + spinY * spinY + spinZ * spinZ;
         boolean rotating = Double.isFinite(spinSquared) && spinSquared > 0.0;
         double stillAirFactor = 1.0;
         double rotatingFieldScale = 1.0;
         if (rotating) {
            double reach = this.assemblyLength();
            double coRotationSpeed = Math.sqrt(spinSquared) * reach;
            if (coRotationSpeed > 1.7875) {
               stillAirFactor = coRotationSpeed >= 4.2250000000000005 ? 0.0 : (4.2250000000000005 - coRotationSpeed) / 2.4375000000000004;
            }

            double peak = spinSquared * reach;
            if (peak > 0.3) {
               rotatingFieldScale = 0.3 / peak;
            }
         }

         this.stepStillAir = stillAirFactor;
         double coriolisCos = 1.0;
         double coriolisSin = 0.0;
         double coriolisAxisX = 0.0;
         double coriolisAxisY = 0.0;
         double coriolisAxisZ = 0.0;
         if (rotating) {
            double spinMagnitude = Math.sqrt(spinSquared);
            coriolisAxisX = spinX / spinMagnitude;
            coriolisAxisY = spinY / spinMagnitude;
            coriolisAxisZ = spinZ / spinMagnitude;
            double turn = -2.0 * spinMagnitude * dtTicks;
            coriolisCos = Math.cos(turn);
            coriolisSin = Math.sin(turn);
         }

         for (int i = 0; i < this.nodeCount; i++) {
            double nodeAccelerationX = accelerationX;
            double nodeAccelerationY = accelerationY;
            double nodeAccelerationZ = accelerationZ;
            if (rotating) {
               LanternFrameSpin.centrifugalAt(spinX, spinY, spinZ, this.x[i], this.y[i], this.z[i], this.centrifugalScratch);
               double centrifugalX = this.centrifugalScratch[0];
               double centrifugalY = this.centrifugalScratch[1];
               double centrifugalZ = this.centrifugalScratch[2];
               centrifugalX *= rotatingFieldScale;
               centrifugalY *= rotatingFieldScale;
               centrifugalZ *= rotatingFieldScale;
               double magnitude = length(centrifugalX, centrifugalY, centrifugalZ);
               LanternPhysicsDebug.recordCentrifugal(magnitude, rotatingFieldScale < 1.0);
               if (!Double.isFinite(magnitude)) {
                  centrifugalZ = 0.0;
                  centrifugalY = 0.0;
                  centrifugalX = 0.0;
               }

               nodeAccelerationX += centrifugalX;
               nodeAccelerationY += centrifugalY;
               nodeAccelerationZ += centrifugalZ;
            }

            this.previousX[i] = this.x[i];
            this.previousY[i] = this.y[i];
            this.previousZ[i] = this.z[i];
            this.stepStartX[i] = this.x[i];
            this.stepStartY[i] = this.y[i];
            this.stepStartZ[i] = this.z[i];
            double integratedX = this.velocityX[i] + nodeAccelerationX * dtTicks;
            double integratedY = this.velocityY[i] + nodeAccelerationY * dtTicks;
            double integratedZ = this.velocityZ[i] + nodeAccelerationZ * dtTicks;
            if (rotating) {
               double coRotationX = (spinY * this.z[i] - spinZ * this.y[i]) * stillAirFactor;
               double coRotationY = (spinZ * this.x[i] - spinX * this.z[i]) * stillAirFactor;
               double coRotationZ = (spinX * this.y[i] - spinY * this.x[i]) * stillAirFactor;
               this.velocityX[i] = (integratedX + coRotationX) * damping - coRotationX;
               this.velocityY[i] = (integratedY + coRotationY) * damping - coRotationY;
               this.velocityZ[i] = (integratedZ + coRotationZ) * damping - coRotationZ;
            } else {
               this.velocityX[i] = integratedX * damping;
               this.velocityY[i] = integratedY * damping;
               this.velocityZ[i] = integratedZ * damping;
            }

            if (rotating) {
               double vx = this.velocityX[i];
               double vy = this.velocityY[i];
               double vz = this.velocityZ[i];
               double along = coriolisAxisX * vx + coriolisAxisY * vy + coriolisAxisZ * vz;
               double crossX = coriolisAxisY * vz - coriolisAxisZ * vy;
               double crossY = coriolisAxisZ * vx - coriolisAxisX * vz;
               double crossZ = coriolisAxisX * vy - coriolisAxisY * vx;
               double keep = 1.0 - coriolisCos;
               this.velocityX[i] = vx * coriolisCos + crossX * coriolisSin + coriolisAxisX * along * keep;
               this.velocityY[i] = vy * coriolisCos + crossY * coriolisSin + coriolisAxisY * along * keep;
               this.velocityZ[i] = vz * coriolisCos + crossZ * coriolisSin + coriolisAxisZ * along * keep;
            }

            this.limitVelocity(i);
            this.x[i] = this.x[i] + this.velocityX[i] * dtTicks;
            this.y[i] = this.y[i] + this.velocityY[i] * dtTicks;
            this.z[i] = this.z[i] + this.velocityZ[i] * dtTicks;
            this.clearContact(i);
         }

         this.solveStructuralConstraints(8);
      } else {
         throw new IllegalArgumentException("dtTicks must be finite and positive");
      }
   }

   public void step(
      int requestedChainCount,
      double dtTicks,
      LanternPhysicsTuning tuning,
      double gravityDirectionX,
      double gravityDirectionY,
      double gravityDirectionZ,
      double externalAccelerationX,
      double externalAccelerationY,
      double externalAccelerationZ
   ) {
      this.beginStep(
         requestedChainCount,
         dtTicks,
         tuning,
         gravityDirectionX,
         gravityDirectionY,
         gravityDirectionZ,
         externalAccelerationX,
         externalAccelerationY,
         externalAccelerationZ
      );
      this.endStep();
   }

   public void addSegmentContact(
      int segmentIndex, double segmentT, double normalX, double normalY, double normalZ, double penetration, double restitution, double friction
   ) {
      this.requireOpenStep();
      if (segmentIndex >= 0 && segmentIndex < this.nodeCount && Double.isFinite(penetration) && !(penetration <= 1.0E-4)) {
         double normalLength = length(normalX, normalY, normalZ);
         if (Double.isFinite(normalLength) && !(normalLength <= 1.0E-9)) {
            normalX /= normalLength;
            normalY /= normalLength;
            normalZ /= normalLength;
            double t = clamp(segmentT, 0.0, 1.0);
            if (segmentIndex != 0 || !(t <= 0.08)) {
               int firstNode = segmentIndex - 1;
               int secondNode = segmentIndex;
               double firstShapeWeight = 1.0 - t;
               double secondShapeWeight = t;
               double firstInverseMass = firstNode >= 0 ? this.inverseMass[firstNode] : 0.0;
               double secondInverseMass = this.inverseMass[secondNode];
               double effectiveInverseMass = firstShapeWeight * firstShapeWeight * firstInverseMass + secondShapeWeight * secondShapeWeight * secondInverseMass;
               if (!(effectiveInverseMass <= 1.0E-9)) {
                  double correction = Math.max(0.0, penetration - 1.0E-4) * 0.82 / effectiveInverseMass;
                  if (firstNode >= 0) {
                     this.applyPositionCorrection(firstNode, normalX, normalY, normalZ, correction * firstShapeWeight * firstInverseMass);
                     this.accumulateContact(firstNode, normalX, normalY, normalZ, firstShapeWeight, restitution, friction);
                  }

                  this.applyPositionCorrection(secondNode, normalX, normalY, normalZ, correction * secondShapeWeight * secondInverseMass);
                  this.accumulateContact(secondNode, normalX, normalY, normalZ, secondShapeWeight, restitution, friction);
               }
            }
         }
      }
   }

   public void addNodeContact(int nodeIndex, double normalX, double normalY, double normalZ, double penetration, double restitution, double friction) {
      if (nodeIndex >= 0 && nodeIndex < this.nodeCount) {
         this.addSegmentContact(nodeIndex, 1.0, normalX, normalY, normalZ, penetration, restitution, friction);
      }
   }

   public void endStep() {
      this.requireOpenStep();

      for (int i = 0; i < 3; i++) {
         this.solveStructuralConstraints(1);
      }

      for (int i = 0; i < this.nodeCount; i++) {
         this.velocityX[i] = (this.x[i] - this.stepStartX[i]) / this.stepDt;
         this.velocityY[i] = (this.y[i] - this.stepStartY[i]) / this.stepDt;
         this.velocityZ[i] = (this.z[i] - this.stepStartZ[i]) / this.stepDt;
         this.applyContactVelocityResponse(i);
         this.limitVelocity(i);
      }

      this.updateAngularPose(this.stepDt);
      if (!this.isFinite()) {
         this.reset(this.chainCount);
      } else {
         this.stepOpen = false;
         this.stepDt = 0.0;
      }
   }

   public void applyImpulseToSegment(int segmentIndex, double segmentT, double impulseX, double impulseY, double impulseZ) {
      if (this.impulseScale != 1.0) {
         impulseX *= this.impulseScale;
         impulseY *= this.impulseScale;
         impulseZ *= this.impulseScale;
      }

      this.addImpulse(segmentIndex, segmentT, impulseX, impulseY, impulseZ);
   }

   private void addImpulse(int segmentIndex, double segmentT, double impulseX, double impulseY, double impulseZ) {
      if (segmentIndex >= 0 && segmentIndex < this.nodeCount && finite3(impulseX, impulseY, impulseZ)) {
         double t = clamp(segmentT, 0.0, 1.0);
         int firstNode = segmentIndex - 1;
         int secondNode = segmentIndex;
         if (firstNode >= 0) {
            double scale = (1.0 - t) * this.inverseMass[firstNode];
            this.velocityX[firstNode] = this.velocityX[firstNode] + impulseX * scale;
            this.velocityY[firstNode] = this.velocityY[firstNode] + impulseY * scale;
            this.velocityZ[firstNode] = this.velocityZ[firstNode] + impulseZ * scale;
            this.limitVelocity(firstNode);
         }

         double secondScale = t * this.inverseMass[secondNode];
         this.velocityX[secondNode] = this.velocityX[secondNode] + impulseX * secondScale;
         this.velocityY[secondNode] = this.velocityY[secondNode] + impulseY * secondScale;
         this.velocityZ[secondNode] = this.velocityZ[secondNode] + impulseZ * secondScale;
         this.limitVelocity(secondNode);
      }
   }

   public void applyContactImpulseToSegment(int segmentIndex, double segmentT, double impulseX, double impulseY, double impulseZ) {
      if (segmentIndex >= 0 && segmentIndex < this.nodeCount && finite3(impulseX, impulseY, impulseZ)) {
         if (this.impulseScale != 1.0) {
            impulseX *= this.impulseScale;
            impulseY *= this.impulseScale;
            impulseZ *= this.impulseScale;
         }

         double magnitude = length(impulseX, impulseY, impulseZ);
         if (!(magnitude <= 1.0E-8)) {
            double t = clamp(segmentT, 0.0, 1.0);
            int firstNode = segmentIndex - 1;
            double effectiveInverseMass = (firstNode >= 0 ? (1.0 - t) * (1.0 - t) * this.inverseMass[firstNode] : 0.0) + t * t * this.inverseMass[segmentIndex];
            double target = magnitude * effectiveInverseMass;
            if (!(target <= 1.0E-8)) {
               double directionX = impulseX / magnitude;
               double directionY = impulseY / magnitude;
               double directionZ = impulseZ / magnitude;
               double already = this.pointVelocityX(segmentIndex, t) * directionX
                  + this.pointVelocityY(segmentIndex, t) * directionY
                  + this.pointVelocityZ(segmentIndex, t) * directionZ;
               double shortfall = target - already;
               if (!(shortfall <= 0.0)) {
                  double scale = Math.min(1.0, shortfall / target);
                  this.addImpulse(segmentIndex, t, impulseX * scale, impulseY * scale, impulseZ * scale);
               }
            }
         }
      }
   }

   public void applyContactImpulseToLantern(double impulseX, double impulseY, double impulseZ) {
      this.applyContactImpulseToSegment(this.nodeCount - 1, 1.0, impulseX, impulseY, impulseZ);
   }

   public void applyImpulseToLantern(double impulseX, double impulseY, double impulseZ) {
      this.applyImpulseToSegment(this.nodeCount - 1, 1.0, impulseX, impulseY, impulseZ);
   }

   public double pointVelocityX(int segmentIndex, double segmentT) {
      return this.interpolateSegmentComponent(segmentIndex, segmentT, this.velocityX);
   }

   public double pointVelocityY(int segmentIndex, double segmentT) {
      return this.interpolateSegmentComponent(segmentIndex, segmentT, this.velocityY);
   }

   public double pointVelocityZ(int segmentIndex, double segmentT) {
      return this.interpolateSegmentComponent(segmentIndex, segmentT, this.velocityZ);
   }

   public int chainCount() {
      return this.chainCount;
   }

   public int nodeCount() {
      return this.nodeCount;
   }

   public int segmentCount() {
      return this.nodeCount;
   }

   public int lanternNodeIndex() {
      return this.nodeCount - 1;
   }

   public int lanternSegmentIndex() {
      return this.nodeCount - 1;
   }

   public double nodeX(int nodeIndex) {
      return checked(this.x, nodeIndex);
   }

   public double nodeY(int nodeIndex) {
      return checked(this.y, nodeIndex);
   }

   public double nodeZ(int nodeIndex) {
      return checked(this.z, nodeIndex);
   }

   public double previousNodeX(int nodeIndex) {
      return checked(this.previousX, nodeIndex);
   }

   public double previousNodeY(int nodeIndex) {
      return checked(this.previousY, nodeIndex);
   }

   public double previousNodeZ(int nodeIndex) {
      return checked(this.previousZ, nodeIndex);
   }

   public double segmentStartX(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return segmentIndex == 0 ? 0.0 : this.x[segmentIndex - 1];
   }

   public double segmentStartY(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return segmentIndex == 0 ? 0.0 : this.y[segmentIndex - 1];
   }

   public double segmentStartZ(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return segmentIndex == 0 ? 0.0 : this.z[segmentIndex - 1];
   }

   public double segmentEndX(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return this.x[segmentIndex];
   }

   public double segmentEndY(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return this.y[segmentIndex];
   }

   public double segmentEndZ(int segmentIndex) {
      this.checkSegment(segmentIndex);
      return this.z[segmentIndex];
   }

   public float chainAngleX() {
      return this.chainAngleX;
   }

   public float chainAngleZ() {
      return this.chainAngleZ;
   }

   public float lanternAngleX() {
      return this.lanternAngleX;
   }

   public float lanternAngleZ() {
      return this.lanternAngleZ;
   }

   public float totalLanternAngleX() {
      return this.chainAngleX + this.lanternAngleX;
   }

   public float totalLanternAngleZ() {
      return this.chainAngleZ + this.lanternAngleZ;
   }

   public float previousChainAngleX() {
      return this.previousChainAngleX;
   }

   public float previousChainAngleZ() {
      return this.previousChainAngleZ;
   }

   public float previousLanternAngleX() {
      return this.previousLanternAngleX;
   }

   public float previousLanternAngleZ() {
      return this.previousLanternAngleZ;
   }

   public float chainAngularVelocityX() {
      return this.chainAngularVelocityX;
   }

   public float chainAngularVelocityZ() {
      return this.chainAngularVelocityZ;
   }

   public float lanternAngularVelocityX() {
      return this.lanternAngularVelocityX;
   }

   public float lanternAngularVelocityZ() {
      return this.lanternAngularVelocityZ;
   }

   public double kineticEnergy() {
      double energy = 0.0;

      for (int i = 0; i < this.nodeCount; i++) {
         double mass = 1.0 / this.inverseMass[i];
         energy += 0.5 * mass * (this.velocityX[i] * this.velocityX[i] + this.velocityY[i] * this.velocityY[i] + this.velocityZ[i] * this.velocityZ[i]);
      }

      return energy;
   }

   public double totalSegmentLength() {
      double total = 0.0;

      for (int segment = 0; segment < this.nodeCount; segment++) {
         double ax = segment == 0 ? 0.0 : this.x[segment - 1];
         double ay = segment == 0 ? 0.0 : this.y[segment - 1];
         double az = segment == 0 ? 0.0 : this.z[segment - 1];
         total += length(this.x[segment] - ax, this.y[segment] - ay, this.z[segment] - az);
      }

      return total;
   }

   public double nominalSegmentLength() {
      return this.assemblyLength();
   }

   public double maxConstraintError() {
      double maxError = 0.0;

      for (int segment = 0; segment < this.nodeCount; segment++) {
         double ax = segment == 0 ? 0.0 : this.x[segment - 1];
         double ay = segment == 0 ? 0.0 : this.y[segment - 1];
         double az = segment == 0 ? 0.0 : this.z[segment - 1];
         double actual = length(this.x[segment] - ax, this.y[segment] - ay, this.z[segment] - az);
         maxError = Math.max(maxError, Math.abs(actual - this.segmentLength(segment)));
      }

      return maxError;
   }

   public boolean isFinite() {
      for (int i = 0; i < this.nodeCount; i++) {
         if (!finite3(this.x[i], this.y[i], this.z[i]) || !finite3(this.velocityX[i], this.velocityY[i], this.velocityZ[i])) {
            return false;
         }
      }

      return true;
   }

   private void solveStructuralConstraints(int iterations) {
      boolean limited = this.hingeAxisX != 0.0 || this.hingeAxisZ != 0.0 || this.maxSwingRadians > 0.0;

      for (int iteration = 0; iteration < iterations; iteration++) {
         for (int segment = 0; segment < this.nodeCount; segment++) {
            this.solveDistanceConstraint(segment);
         }

         for (int middle = 0; middle < this.nodeCount - 1; middle++) {
            this.solveMaximumBendConstraint(middle);
         }

         if (limited) {
            this.applyMotionLimits();
         }
      }
   }

   private void applyMotionLimits() {
      boolean hinged = this.hingeAxisX != 0.0 || this.hingeAxisZ != 0.0;

      for (int i = 0; i < this.nodeCount; i++) {
         if (hinged) {
            double along = this.x[i] * this.hingeAxisX + this.z[i] * this.hingeAxisZ;
            this.x[i] = this.x[i] - along * this.hingeAxisX;
            this.z[i] = this.z[i] - along * this.hingeAxisZ;
         }

         if (this.maxSwingRadians > 0.0) {
            double distance = length(this.x[i], this.y[i], this.z[i]);
            if (!(distance <= 1.0E-9)) {
               double down = (this.x[i] * this.stepDownX + this.y[i] * this.stepDownY + this.z[i] * this.stepDownZ) / distance;
               if (!(down >= this.cosMaxSwing)) {
                  double perpendicularX = this.x[i] / distance - down * this.stepDownX;
                  double perpendicularY = this.y[i] / distance - down * this.stepDownY;
                  double perpendicularZ = this.z[i] / distance - down * this.stepDownZ;
                  double perpendicular = length(perpendicularX, perpendicularY, perpendicularZ);
                  if (perpendicular <= 1.0E-9) {
                     this.x[i] = this.stepDownX * distance;
                     this.y[i] = this.stepDownY * distance;
                     this.z[i] = this.stepDownZ * distance;
                  } else {
                     double scale = this.sinMaxSwing / perpendicular;
                     this.x[i] = (this.stepDownX * this.cosMaxSwing + perpendicularX * scale) * distance;
                     this.y[i] = (this.stepDownY * this.cosMaxSwing + perpendicularY * scale) * distance;
                     this.z[i] = (this.stepDownZ * this.cosMaxSwing + perpendicularZ * scale) * distance;
                  }
               }
            }
         }
      }
   }

   private void solveDistanceConstraint(int segmentIndex) {
      int firstNode = segmentIndex - 1;
      int secondNode = segmentIndex;
      double ax = firstNode < 0 ? 0.0 : this.x[firstNode];
      double ay = firstNode < 0 ? 0.0 : this.y[firstNode];
      double az = firstNode < 0 ? 0.0 : this.z[firstNode];
      double dx = this.x[secondNode] - ax;
      double dy = this.y[secondNode] - ay;
      double dz = this.z[secondNode] - az;
      double distance = length(dx, dy, dz);
      if (distance <= 1.0E-9) {
         dx = 0.0;
         dy = -1.0;
         dz = 0.0;
         distance = 1.0;
      }

      double firstInverseMass = firstNode < 0 ? 0.0 : this.inverseMass[firstNode];
      double secondInverseMass = this.inverseMass[secondNode];
      double inverseMassSum = firstInverseMass + secondInverseMass;
      if (!(inverseMassSum <= 1.0E-9)) {
         double correction = (distance - this.segmentLength(segmentIndex)) / (distance * inverseMassSum);
         if (firstNode >= 0) {
            this.x[firstNode] = this.x[firstNode] + dx * correction * firstInverseMass;
            this.y[firstNode] = this.y[firstNode] + dy * correction * firstInverseMass;
            this.z[firstNode] = this.z[firstNode] + dz * correction * firstInverseMass;
         }

         this.x[secondNode] = this.x[secondNode] - dx * correction * secondInverseMass;
         this.y[secondNode] = this.y[secondNode] - dy * correction * secondInverseMass;
         this.z[secondNode] = this.z[secondNode] - dz * correction * secondInverseMass;
      }
   }

   private void solveMaximumBendConstraint(int middleNode) {
      int firstNode = middleNode - 1;
      int lastNode = middleNode + 1;
      double firstX = firstNode < 0 ? 0.0 : this.x[firstNode];
      double firstY = firstNode < 0 ? 0.0 : this.y[firstNode];
      double firstZ = firstNode < 0 ? 0.0 : this.z[firstNode];
      double firstLength = this.segmentLength(middleNode);
      double secondLength = this.segmentLength(middleNode + 1);
      double minimumDistance = Math.sqrt(firstLength * firstLength + secondLength * secondLength + 2.0 * firstLength * secondLength * COS_MAX_BEND);
      double dx = this.x[lastNode] - firstX;
      double dy = this.y[lastNode] - firstY;
      double dz = this.z[lastNode] - firstZ;
      double distance = length(dx, dy, dz);
      if (!(distance >= minimumDistance) && !(distance <= 1.0E-9)) {
         double firstInverseMass = firstNode < 0 ? 0.0 : this.inverseMass[firstNode];
         double lastInverseMass = this.inverseMass[lastNode];
         double inverseMassSum = firstInverseMass + lastInverseMass;
         if (!(inverseMassSum <= 1.0E-9)) {
            double correction = (minimumDistance - distance) / (distance * inverseMassSum);
            if (firstNode >= 0) {
               this.x[firstNode] = this.x[firstNode] - dx * correction * firstInverseMass;
               this.y[firstNode] = this.y[firstNode] - dy * correction * firstInverseMass;
               this.z[firstNode] = this.z[firstNode] - dz * correction * firstInverseMass;
            }

            this.x[lastNode] = this.x[lastNode] + dx * correction * lastInverseMass;
            this.y[lastNode] = this.y[lastNode] + dy * correction * lastInverseMass;
            this.z[lastNode] = this.z[lastNode] + dz * correction * lastInverseMass;
         }
      }
   }

   private void applyContactVelocityResponse(int nodeIndex) {
      if (!(this.contactWeight[nodeIndex] <= 1.0E-9)) {
         double nx = this.contactNormalX[nodeIndex] / this.contactWeight[nodeIndex];
         double ny = this.contactNormalY[nodeIndex] / this.contactWeight[nodeIndex];
         double nz = this.contactNormalZ[nodeIndex] / this.contactWeight[nodeIndex];
         double normalLength = length(nx, ny, nz);
         if (!(normalLength <= 1.0E-9)) {
            nx /= normalLength;
            ny /= normalLength;
            nz /= normalLength;
            double normalVelocity = this.velocityX[nodeIndex] * nx + this.velocityY[nodeIndex] * ny + this.velocityZ[nodeIndex] * nz;
            if (normalVelocity < 0.0) {
               double bounce = -(1.0 + clamp(this.contactRestitution[nodeIndex], 0.0, 0.45)) * normalVelocity;
               this.velocityX[nodeIndex] = this.velocityX[nodeIndex] + nx * bounce;
               this.velocityY[nodeIndex] = this.velocityY[nodeIndex] + ny * bounce;
               this.velocityZ[nodeIndex] = this.velocityZ[nodeIndex] + nz * bounce;
            }

            double projected = this.velocityX[nodeIndex] * nx + this.velocityY[nodeIndex] * ny + this.velocityZ[nodeIndex] * nz;
            double tangentX = this.velocityX[nodeIndex] - nx * projected;
            double tangentY = this.velocityY[nodeIndex] - ny * projected;
            double tangentZ = this.velocityZ[nodeIndex] - nz * projected;
            double friction = clamp(this.contactFriction[nodeIndex], 0.0, 0.75);
            this.velocityX[nodeIndex] = this.velocityX[nodeIndex] - tangentX * friction;
            this.velocityY[nodeIndex] = this.velocityY[nodeIndex] - tangentY * friction;
            this.velocityZ[nodeIndex] = this.velocityZ[nodeIndex] - tangentZ * friction;
         }
      }
   }

   private void updateAngularPose(double dtTicks) {
      float newChainX;
      float newChainZ;
      if (this.chainCount <= 0) {
         newChainX = 0.0F;
         newChainZ = 0.0F;
      } else {
         int lastChainNode = this.chainCount - 1;
         newChainX = angleX(this.x[lastChainNode], this.y[lastChainNode], this.z[lastChainNode]);
         newChainZ = angleZ(this.x[lastChainNode], this.y[lastChainNode], this.z[lastChainNode]);
      }

      int lanternNode = this.nodeCount - 1;
      double startX = lanternNode == 0 ? 0.0 : this.x[lanternNode - 1];
      double startY = lanternNode == 0 ? 0.0 : this.y[lanternNode - 1];
      double startZ = lanternNode == 0 ? 0.0 : this.z[lanternNode - 1];
      float totalX = angleX(this.x[lanternNode] - startX, this.y[lanternNode] - startY, this.z[lanternNode] - startZ);
      float totalZ = angleZ(this.x[lanternNode] - startX, this.y[lanternNode] - startY, this.z[lanternNode] - startZ);
      this.chainAngleX = newChainX;
      this.chainAngleZ = newChainZ;
      this.lanternAngleX = shortestAngle(totalX - newChainX);
      this.lanternAngleZ = shortestAngle(totalZ - newChainZ);
      this.chainAngularVelocityX = shortestAngle(this.chainAngleX - this.previousChainAngleX) / (float)dtTicks;
      this.chainAngularVelocityZ = shortestAngle(this.chainAngleZ - this.previousChainAngleZ) / (float)dtTicks;
      this.lanternAngularVelocityX = shortestAngle(this.lanternAngleX - this.previousLanternAngleX) / (float)dtTicks;
      this.lanternAngularVelocityZ = shortestAngle(this.lanternAngleZ - this.previousLanternAngleZ) / (float)dtTicks;
   }

   private void accumulateContact(int nodeIndex, double nx, double ny, double nz, double weight, double restitution, double friction) {
      double clampedWeight = Math.max(1.0E-9, weight);
      this.contactNormalX[nodeIndex] = this.contactNormalX[nodeIndex] + nx * clampedWeight;
      this.contactNormalY[nodeIndex] = this.contactNormalY[nodeIndex] + ny * clampedWeight;
      this.contactNormalZ[nodeIndex] = this.contactNormalZ[nodeIndex] + nz * clampedWeight;
      this.contactWeight[nodeIndex] = this.contactWeight[nodeIndex] + clampedWeight;
      this.contactRestitution[nodeIndex] = Math.max(this.contactRestitution[nodeIndex], restitution);
      this.contactFriction[nodeIndex] = Math.max(this.contactFriction[nodeIndex], friction);
   }

   private void clearContact(int nodeIndex) {
      this.contactNormalX[nodeIndex] = 0.0;
      this.contactNormalY[nodeIndex] = 0.0;
      this.contactNormalZ[nodeIndex] = 0.0;
      this.contactWeight[nodeIndex] = 0.0;
      this.contactRestitution[nodeIndex] = 0.0;
      this.contactFriction[nodeIndex] = 0.0;
   }

   private void applyPositionCorrection(int nodeIndex, double nx, double ny, double nz, double magnitude) {
      this.x[nodeIndex] = this.x[nodeIndex] + nx * magnitude;
      this.y[nodeIndex] = this.y[nodeIndex] + ny * magnitude;
      this.z[nodeIndex] = this.z[nodeIndex] + nz * magnitude;
   }

   private void limitVelocity(int nodeIndex) {
      double coRotationX = (this.stepSpinY * this.z[nodeIndex] - this.stepSpinZ * this.y[nodeIndex]) * this.stepStillAir;
      double coRotationY = (this.stepSpinZ * this.x[nodeIndex] - this.stepSpinX * this.z[nodeIndex]) * this.stepStillAir;
      double coRotationZ = (this.stepSpinX * this.y[nodeIndex] - this.stepSpinY * this.x[nodeIndex]) * this.stepStillAir;
      double relativeX = this.velocityX[nodeIndex] + coRotationX;
      double relativeY = this.velocityY[nodeIndex] + coRotationY;
      double relativeZ = this.velocityZ[nodeIndex] + coRotationZ;
      double speedSq = relativeX * relativeX + relativeY * relativeY + relativeZ * relativeZ;
      if (!Double.isFinite(speedSq)) {
         this.velocityX[nodeIndex] = this.velocityY[nodeIndex] = this.velocityZ[nodeIndex] = 0.0;
      } else {
         if (speedSq > 10.5625) {
            double scale = 3.25 / Math.sqrt(speedSq);
            this.velocityX[nodeIndex] = relativeX * scale - coRotationX;
            this.velocityY[nodeIndex] = relativeY * scale - coRotationY;
            this.velocityZ[nodeIndex] = relativeZ * scale - coRotationZ;
         }
      }
   }

   private double interpolateSegmentComponent(int segmentIndex, double segmentT, double[] values) {
      this.checkSegment(segmentIndex);
      double first = segmentIndex == 0 ? 0.0 : values[segmentIndex - 1];
      double second = values[segmentIndex];
      return first + (second - first) * clamp(segmentT, 0.0, 1.0);
   }

   private double segmentLength(int segmentIndex) {
      if (segmentIndex == this.chainCount) {
         return this.lanternSuspensionLength;
      } else {
         return segmentIndex == this.chainCount - 1 ? 1.0 + this.hangerLength : 1.0;
      }
   }

   private static float angleX(double vectorX, double vectorY, double vectorZ) {
      return (float)Math.toDegrees(Math.atan2(-vectorZ, -vectorY));
   }

   private static float angleZ(double vectorX, double vectorY, double vectorZ) {
      double vectorLength = length(vectorX, vectorY, vectorZ);
      return vectorLength <= 1.0E-9 ? 0.0F : (float)Math.toDegrees(Math.asin(clamp(vectorX / vectorLength, -1.0, 1.0)));
   }

   private static float shortestAngle(float degrees) {
      float wrapped = degrees % 360.0F;
      if (wrapped > 180.0F) {
         wrapped -= 360.0F;
      }

      if (wrapped < -180.0F) {
         wrapped += 360.0F;
      }

      return wrapped;
   }

   private static int clampChainCount(int value) {
      return Math.max(0, Math.min(32, value));
   }

   private static double finiteClamped(double value, double maxMagnitude) {
      return Double.isFinite(value) ? clamp(value, -maxMagnitude, maxMagnitude) : 0.0;
   }

   private static double checked(double[] values, int index) {
      if (index >= 0 && index < 33) {
         return values[index];
      } else {
         throw new IndexOutOfBoundsException("node index " + index);
      }
   }

   private void checkSegment(int segmentIndex) {
      if (segmentIndex < 0 || segmentIndex >= this.nodeCount) {
         throw new IndexOutOfBoundsException("segment index " + segmentIndex);
      }
   }

   private void requireOpenStep() {
      if (!this.stepOpen) {
         throw new IllegalStateException("beginStep must be called before adding contacts or ending a step");
      }
   }

   private static double length(double x, double y, double z) {
      return Math.sqrt(x * x + y * y + z * z);
   }

   private static double clamp(double value, double min, double max) {
      return value < min ? min : Math.min(value, max);
   }

   private static boolean finite3(double x, double y, double z) {
      return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
   }
}

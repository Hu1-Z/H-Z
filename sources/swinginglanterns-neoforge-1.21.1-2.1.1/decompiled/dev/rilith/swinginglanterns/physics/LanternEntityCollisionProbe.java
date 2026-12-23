package dev.rilith.swinginglanterns.physics;

public final class LanternEntityCollisionProbe {
   public static final double BROAD_PHASE_PADDING = 0.55;
   private static final int MAX_IMPULSES = 33;
   private static final double MIN_IMPULSE_SQ = 1.0E-10;
   private static final double MIN_CLOSING_SPEED = 0.004;
   private static final double PRESS_CLOSING_SPEED = 0.05;
   private static final double PRESS_MAX_IMPULSE_RATIO = 0.35;
   private static final double REST_CHAIN_SEGMENT_LENGTH = 1.0;
   private static final double REST_LANTERN_SUSPENSION_LENGTH = 0.5;
   private static final double CHAIN_RADIUS = 0.055;
   private static final double LANTERN_RADIUS = 0.215;
   private static final double LANTERN_HALF_LENGTH = 0.255;
   private static final double CHAIN_IMPULSE_SCALE = 0.24;
   private static final double LANTERN_IMPULSE_SCALE = 0.85;
   private static final double TANGENT_FRICTION = 0.18;
   private static final double MAX_TANGENT_RATIO = 0.32;
   private static final double MAX_CHAIN_IMPULSE = 0.1;
   private static final double MAX_LANTERN_IMPULSE = 0.24;
   private final LanternCollisionMath.Contact contact = new LanternCollisionMath.Contact();
   private double restSuspensionLength = 0.5;
   private double lanternHalfLength = 0.255;
   private double lanternRadius = 0.215;
   private LanternXpbdSolver solver;
   private int chainCount;
   private boolean transformedMode;
   private double pivotX;
   private double pivotY;
   private double pivotZ;
   private double forceMultiplier;
   private double minX;
   private double minY;
   private double minZ;
   private double maxX;
   private double maxY;
   private double maxZ;
   private final int[] transformedSegment = new int[33];
   private final double[] transformedStartX = new double[33];
   private final double[] transformedStartY = new double[33];
   private final double[] transformedStartZ = new double[33];
   private final double[] transformedEndX = new double[33];
   private final double[] transformedEndY = new double[33];
   private final double[] transformedEndZ = new double[33];
   private final double[] transformedStartVelocityX = new double[33];
   private final double[] transformedStartVelocityY = new double[33];
   private final double[] transformedStartVelocityZ = new double[33];
   private final double[] transformedEndVelocityX = new double[33];
   private final double[] transformedEndVelocityY = new double[33];
   private final double[] transformedEndVelocityZ = new double[33];
   private final double[] transformedRadius = new double[33];
   private int transformedCapsuleCount;
   private final int[] entryBySlot = new int[33];
   private final int[] impulseSegment = new int[33];
   private final double[] impulseSegmentT = new double[33];
   private final double[] impulseX = new double[33];
   private final double[] impulseY = new double[33];
   private final double[] impulseZ = new double[33];
   private final double[] impulseContactWeight = new double[33];
   private final boolean[] impulseFromPlayer = new boolean[33];
   private int impulseCount;
   private int strongestImpulse = -1;
   private double strongestMagnitudeSq;
   private boolean anyPlayer;
   private double candidateMagnitudeSq;
   private boolean candidateFromLean;
   private boolean leanApplied;
   private int candidateSegment;
   private double candidateSegmentT;
   private double candidateImpulseX;
   private double candidateImpulseY;
   private double candidateImpulseZ;
   private int sweptSegment = -2;
   private double sweptT;
   private double sweptPointX;
   private double sweptPointY;
   private double sweptPointZ;

   public void setLanternBody(double suspensionLength, double halfLength, double radius) {
      if (isUsableLength(suspensionLength)) {
         this.restSuspensionLength = suspensionLength;
      }

      if (isUsableLength(halfLength)) {
         this.lanternHalfLength = halfLength;
      }

      if (isUsableLength(radius)) {
         this.lanternRadius = radius;
      }
   }

   private static boolean isUsableLength(double value) {
      return Double.isFinite(value) && value >= 0.0;
   }

   public void reset(LanternXpbdSolver solver, int chainCount, double pivotX, double pivotY, double pivotZ, double forceMultiplier) {
      if (solver == null) {
         throw new IllegalArgumentException("solver must not be null");
      }

      this.solver = solver;
      this.transformedMode = false;
      this.transformedCapsuleCount = 0;
      this.chainCount = Math.max(0, Math.min(chainCount, solver.chainCount()));
      this.pivotX = pivotX;
      this.pivotY = pivotY;
      this.pivotZ = pivotZ;
      this.forceMultiplier = Math.max(0.0, finite(forceMultiplier));
      this.minX = this.maxX = pivotX;
      this.minY = this.maxY = pivotY;
      this.minZ = this.maxZ = pivotZ;

      for (int node = 0; node < solver.nodeCount(); node++) {
         double x = pivotX + solver.nodeX(node);
         double y = pivotY + solver.nodeY(node);
         double z = pivotZ + solver.nodeZ(node);
         this.minX = Math.min(this.minX, x);
         this.minY = Math.min(this.minY, y);
         this.minZ = Math.min(this.minZ, z);
         this.maxX = Math.max(this.maxX, x);
         this.maxY = Math.max(this.maxY, y);
         this.maxZ = Math.max(this.maxZ, z);
      }

      this.clearAccumulatedImpulses();
   }

   public void resetTransformed(int chainCount, double forceMultiplier) {
      this.solver = null;
      this.chainCount = Math.max(0, Math.min(chainCount, 32));
      this.forceMultiplier = Math.max(0.0, finite(forceMultiplier));
      this.transformedMode = true;
      this.transformedCapsuleCount = 0;
      this.minX = this.minY = this.minZ = Double.POSITIVE_INFINITY;
      this.maxX = this.maxY = this.maxZ = Double.NEGATIVE_INFINITY;
      this.clearAccumulatedImpulses();
   }

   public void resetStaticColliders(int chainCount, double pivotX, double pivotY, double pivotZ, double forceMultiplier) {
      this.resetTransformed(chainCount, forceMultiplier);
      int links = this.chainCount;

      for (int segment = 0; segment < links; segment++) {
         this.addTransformedCapsule(
            segment, pivotX, pivotY - segment * 1.0, pivotZ, pivotX, pivotY - (segment + 1) * 1.0, pivotZ, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.055
         );
      }

      double bodyCenterY = pivotY - links * 1.0 - this.restSuspensionLength;
      this.addTransformedCapsule(
         -1,
         pivotX,
         bodyCenterY + this.lanternHalfLength,
         pivotZ,
         pivotX,
         bodyCenterY - this.lanternHalfLength,
         pivotZ,
         0.0,
         0.0,
         0.0,
         0.0,
         0.0,
         0.0,
         this.lanternRadius
      );
   }

   public boolean resetStaticCollidersTransformed(
      int chainCount, double pivotX, double pivotY, double pivotZ, double forceMultiplier, LanternEntityCollisionProbe.PointTransform transform
   ) {
      this.resetTransformed(chainCount, forceMultiplier);
      int links = this.chainCount;
      boolean any = false;

      for (int segment = 0; segment < links; segment++) {
         any |= this.addCapsuleVia(transform, segment, pivotX, pivotY - segment * 1.0, pivotZ, pivotX, pivotY - (segment + 1) * 1.0, pivotZ, 0.055);
      }

      double bodyCenterY = pivotY - links * 1.0 - this.restSuspensionLength;
      return any
         | this.addCapsuleVia(
            transform, -1, pivotX, bodyCenterY + this.lanternHalfLength, pivotZ, pivotX, bodyCenterY - this.lanternHalfLength, pivotZ, this.lanternRadius
         );
   }

   public boolean resetSolvedCollidersTransformed(
      LanternXpbdSolver solver,
      int chainCount,
      double pivotX,
      double pivotY,
      double pivotZ,
      double forceMultiplier,
      LanternEntityCollisionProbe.PointTransform transform
   ) {
      if (solver == null) {
         throw new IllegalArgumentException("solver must not be null");
      }

      this.resetTransformed(chainCount, forceMultiplier);
      int links = Math.min(this.chainCount, solver.chainCount());
      boolean any = false;

      for (int segment = 0; segment < links; segment++) {
         any |= this.addCapsuleVia(
            transform,
            segment,
            pivotX + solver.segmentStartX(segment),
            pivotY + solver.segmentStartY(segment),
            pivotZ + solver.segmentStartZ(segment),
            pivotX + solver.segmentEndX(segment),
            pivotY + solver.segmentEndY(segment),
            pivotZ + solver.segmentEndZ(segment),
            0.055
         );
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
      double centerX = pivotX + solver.nodeX(lanternNode);
      double centerY = pivotY + solver.nodeY(lanternNode);
      double centerZ = pivotZ + solver.nodeZ(lanternNode);
      return any
         | this.addCapsuleVia(
            transform,
            -1,
            centerX - axisX * this.lanternHalfLength,
            centerY - axisY * this.lanternHalfLength,
            centerZ - axisZ * this.lanternHalfLength,
            centerX + axisX * this.lanternHalfLength,
            centerY + axisY * this.lanternHalfLength,
            centerZ + axisZ * this.lanternHalfLength,
            this.lanternRadius
         );
   }

   private boolean addCapsuleVia(
      LanternEntityCollisionProbe.PointTransform transform,
      int segment,
      double startX,
      double startY,
      double startZ,
      double endX,
      double endY,
      double endZ,
      double radius
   ) {
      double[] start = transform.apply(startX, startY, startZ);
      double[] end = transform.apply(endX, endY, endZ);
      return start != null && end != null
         ? this.addTransformedCapsule(segment, start[0], start[1], start[2], end[0], end[1], end[2], 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, radius)
         : false;
   }

   public boolean addTransformedCapsule(
      int candidateSegment,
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
      if (this.transformedMode
         && this.transformedCapsuleCount < 33
         && candidateSegment >= -1
         && candidateSegment < this.chainCount
         && finite3(startX, startY, startZ)
         && finite3(endX, endY, endZ)
         && finite3(startVelocityX, startVelocityY, startVelocityZ)
         && finite3(endVelocityX, endVelocityY, endVelocityZ)
         && Double.isFinite(radius)
         && !(radius < 0.0)) {
         int capsule = this.transformedCapsuleCount++;
         this.transformedSegment[capsule] = candidateSegment;
         this.transformedStartX[capsule] = startX;
         this.transformedStartY[capsule] = startY;
         this.transformedStartZ[capsule] = startZ;
         this.transformedEndX[capsule] = endX;
         this.transformedEndY[capsule] = endY;
         this.transformedEndZ[capsule] = endZ;
         this.transformedStartVelocityX[capsule] = startVelocityX;
         this.transformedStartVelocityY[capsule] = startVelocityY;
         this.transformedStartVelocityZ[capsule] = startVelocityZ;
         this.transformedEndVelocityX[capsule] = endVelocityX;
         this.transformedEndVelocityY[capsule] = endVelocityY;
         this.transformedEndVelocityZ[capsule] = endVelocityZ;
         this.transformedRadius[capsule] = radius;
         this.minX = Math.min(this.minX, Math.min(startX, endX) - radius);
         this.minY = Math.min(this.minY, Math.min(startY, endY) - radius);
         this.minZ = Math.min(this.minZ, Math.min(startZ, endZ) - radius);
         this.maxX = Math.max(this.maxX, Math.max(startX, endX) + radius);
         this.maxY = Math.max(this.maxY, Math.max(startY, endY) + radius);
         this.maxZ = Math.max(this.maxZ, Math.max(startZ, endZ) + radius);
         return true;
      } else {
         return false;
      }
   }

   @Deprecated
   public void considerTransformedEntity(
      double boxMinX,
      double boxMinY,
      double boxMinZ,
      double boxMaxX,
      double boxMaxY,
      double boxMaxZ,
      double entityVelocityX,
      double entityVelocityY,
      double entityVelocityZ,
      double entityVolume,
      boolean player
   ) {
      this.considerTransformedEntity(
         boxMinX, boxMinY, boxMinZ, boxMaxX, boxMaxY, boxMaxZ, entityVelocityX, entityVelocityY, entityVelocityZ, entityVolume, player, false
      );
   }

   public void considerTransformedEntity(
      double boxMinX,
      double boxMinY,
      double boxMinZ,
      double boxMaxX,
      double boxMaxY,
      double boxMaxZ,
      double entityVelocityX,
      double entityVelocityY,
      double entityVelocityZ,
      double entityVolume,
      boolean player,
      boolean pressing
   ) {
      if (this.transformedMode && finite3(entityVelocityX, entityVelocityY, entityVelocityZ)) {
         this.beginCandidate();
         double massScale = clamp(entityVolume, 0.6, 2.6);

         for (int capsule = 0; capsule < this.transformedCapsuleCount; capsule++) {
            if (LanternCollisionMath.capsuleAabb(
               this.transformedStartX[capsule],
               this.transformedStartY[capsule],
               this.transformedStartZ[capsule],
               this.transformedEndX[capsule],
               this.transformedEndY[capsule],
               this.transformedEndZ[capsule],
               this.transformedRadius[capsule],
               boxMinX,
               boxMinY,
               boxMinZ,
               boxMaxX,
               boxMaxY,
               boxMaxZ,
               this.contact
            )) {
               double t = this.contact.firstT;
               int segment = this.transformedSegment[capsule];
               double pointVelocityX = lerp(this.transformedStartVelocityX[capsule], this.transformedEndVelocityX[capsule], t);
               double pointVelocityY = lerp(this.transformedStartVelocityY[capsule], this.transformedEndVelocityY[capsule], t);
               double pointVelocityZ = lerp(this.transformedStartVelocityZ[capsule], this.transformedEndVelocityZ[capsule], t);
               this.considerRelativeContact(
                  segment,
                  t,
                  this.contact.normalX,
                  this.contact.normalY,
                  this.contact.normalZ,
                  pointVelocityX - entityVelocityX,
                  pointVelocityY - entityVelocityY,
                  pointVelocityZ - entityVelocityZ,
                  massScale,
                  segment < 0 ? 0.85 : 0.24,
                  segment < 0 ? 0.24 : 0.1,
                  pressing
               );
            }
         }

         if (this.candidateSegment != -2 && this.candidateMagnitudeSq > 1.0E-10) {
            this.accumulateCandidate(player);
         }
      }
   }

   public void consider(
      double boxMinX,
      double boxMinY,
      double boxMinZ,
      double boxMaxX,
      double boxMaxY,
      double boxMaxZ,
      double entityVelocityX,
      double entityVelocityY,
      double entityVelocityZ,
      double entityVolume,
      boolean player
   ) {
      this.consider(boxMinX, boxMinY, boxMinZ, boxMaxX, boxMaxY, boxMaxZ, entityVelocityX, entityVelocityY, entityVelocityZ, entityVolume, player, false);
   }

   public void consider(
      double boxMinX,
      double boxMinY,
      double boxMinZ,
      double boxMaxX,
      double boxMaxY,
      double boxMaxZ,
      double entityVelocityX,
      double entityVelocityY,
      double entityVelocityZ,
      double entityVolume,
      boolean player,
      boolean pressing
   ) {
      if (this.solver != null && finite3(entityVelocityX, entityVelocityY, entityVelocityZ)) {
         this.beginCandidate();
         double massScale = clamp(entityVolume, 0.6, 2.6);

         for (int segment = 0; segment < this.chainCount; segment++) {
            if (LanternCollisionMath.capsuleAabb(
               this.pivotX + this.solver.segmentStartX(segment),
               this.pivotY + this.solver.segmentStartY(segment),
               this.pivotZ + this.solver.segmentStartZ(segment),
               this.pivotX + this.solver.segmentEndX(segment),
               this.pivotY + this.solver.segmentEndY(segment),
               this.pivotZ + this.solver.segmentEndZ(segment),
               0.055,
               boxMinX,
               boxMinY,
               boxMinZ,
               boxMaxX,
               boxMaxY,
               boxMaxZ,
               this.contact
            )) {
               this.considerContact(
                  segment,
                  this.contact.firstT,
                  this.contact.normalX,
                  this.contact.normalY,
                  this.contact.normalZ,
                  entityVelocityX,
                  entityVelocityY,
                  entityVelocityZ,
                  massScale,
                  0.24,
                  0.1,
                  player,
                  pressing
               );
            }
         }

         int lanternSegment = this.solver.lanternSegmentIndex();
         int lanternNode = this.solver.lanternNodeIndex();
         double centerX = this.pivotX + this.solver.nodeX(lanternNode);
         double centerY = this.pivotY + this.solver.nodeY(lanternNode);
         double centerZ = this.pivotZ + this.solver.nodeZ(lanternNode);
         double axisX = this.solver.segmentEndX(lanternSegment) - this.solver.segmentStartX(lanternSegment);
         double axisY = this.solver.segmentEndY(lanternSegment) - this.solver.segmentStartY(lanternSegment);
         double axisZ = this.solver.segmentEndZ(lanternSegment) - this.solver.segmentStartZ(lanternSegment);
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

         if (LanternCollisionMath.capsuleAabb(
            centerX - axisX * this.lanternHalfLength,
            centerY - axisY * this.lanternHalfLength,
            centerZ - axisZ * this.lanternHalfLength,
            centerX + axisX * this.lanternHalfLength,
            centerY + axisY * this.lanternHalfLength,
            centerZ + axisZ * this.lanternHalfLength,
            this.lanternRadius,
            boxMinX,
            boxMinY,
            boxMinZ,
            boxMaxX,
            boxMaxY,
            boxMaxZ,
            this.contact
         )) {
            this.considerContact(
               -1,
               1.0,
               this.contact.normalX,
               this.contact.normalY,
               this.contact.normalZ,
               entityVelocityX,
               entityVelocityY,
               entityVelocityZ,
               massScale,
               0.85,
               0.24,
               player,
               pressing
            );
         }

         if (this.candidateSegment != -2 && this.candidateMagnitudeSq > 1.0E-10) {
            this.accumulateCandidate(player);
         }
      }
   }

   private void considerContact(
      int candidateSegment,
      double candidateT,
      double normalX,
      double normalY,
      double normalZ,
      double entityVelocityX,
      double entityVelocityY,
      double entityVelocityZ,
      double massScale,
      double impulseScale,
      double maxImpulse,
      boolean player,
      boolean pressing
   ) {
      int velocitySegment = candidateSegment < 0 ? this.solver.lanternSegmentIndex() : candidateSegment;
      double velocityT = candidateSegment < 0 ? 1.0 : candidateT;
      double relativeX = this.solver.pointVelocityX(velocitySegment, velocityT) - entityVelocityX;
      double relativeY = this.solver.pointVelocityY(velocitySegment, velocityT) - entityVelocityY;
      double relativeZ = this.solver.pointVelocityZ(velocitySegment, velocityT) - entityVelocityZ;
      this.considerRelativeContact(
         candidateSegment, candidateT, normalX, normalY, normalZ, relativeX, relativeY, relativeZ, massScale, impulseScale, maxImpulse, pressing
      );
   }

   private void considerRelativeContact(
      int candidateSegment,
      double candidateT,
      double normalX,
      double normalY,
      double normalZ,
      double relativeX,
      double relativeY,
      double relativeZ,
      double massScale,
      double impulseScale,
      double maxImpulse
   ) {
      this.considerRelativeContact(
         candidateSegment, candidateT, normalX, normalY, normalZ, relativeX, relativeY, relativeZ, massScale, impulseScale, maxImpulse, false
      );
   }

   private void considerRelativeContact(
      int candidateSegment,
      double candidateT,
      double normalX,
      double normalY,
      double normalZ,
      double relativeX,
      double relativeY,
      double relativeZ,
      double massScale,
      double impulseScale,
      double maxImpulse,
      boolean pressing
   ) {
      double normalVelocity = relativeX * normalX + relativeY * normalY + relativeZ * normalZ;
      double closingSpeed = Math.max(0.0, -normalVelocity);
      boolean leaning = false;
      if (closingSpeed < 0.004) {
         if (!pressing) {
            return;
         }

         double alreadyLeaving = Math.max(0.0, normalVelocity);
         closingSpeed = 0.05 - alreadyLeaving;
         if (closingSpeed <= 0.0) {
            return;
         }

         leaning = true;
      }

      double ceilingScale = Math.max(1.0, this.forceMultiplier);
      double impulseCeiling = (leaning ? maxImpulse * 0.35 : maxImpulse) * ceilingScale;
      double normalImpulse = Math.min(impulseCeiling, closingSpeed * massScale * impulseScale * this.forceMultiplier);
      double tangentX = relativeX - normalVelocity * normalX;
      double tangentY = relativeY - normalVelocity * normalY;
      double tangentZ = relativeZ - normalVelocity * normalZ;
      double tangentLength = Math.sqrt(tangentX * tangentX + tangentY * tangentY + tangentZ * tangentZ);
      double tangentImpulse = Math.min(normalImpulse * 0.32, tangentLength * massScale * 0.18 * this.forceMultiplier);
      double candidateX = normalX * normalImpulse;
      double candidateY = normalY * normalImpulse;
      double candidateZ = normalZ * normalImpulse;
      if (tangentLength > 1.0E-8) {
         candidateX -= tangentX / tangentLength * tangentImpulse;
         candidateY -= tangentY / tangentLength * tangentImpulse;
         candidateZ -= tangentZ / tangentLength * tangentImpulse;
      }

      double magnitudeSq = candidateX * candidateX + candidateY * candidateY + candidateZ * candidateZ;
      if (!(magnitudeSq <= this.candidateMagnitudeSq)) {
         this.candidateMagnitudeSq = magnitudeSq;
         this.candidateSegment = candidateSegment;
         this.candidateSegmentT = clamp(candidateT, 0.0, 1.0);
         this.candidateImpulseX = candidateX;
         this.candidateImpulseY = candidateY;
         this.candidateImpulseZ = candidateZ;
         this.candidateFromLean = leaning;
      }
   }

   private void beginCandidate() {
      this.candidateMagnitudeSq = 0.0;
      this.candidateFromLean = false;
      this.candidateSegment = -2;
      this.candidateSegmentT = 1.0;
      this.candidateImpulseX = this.candidateImpulseY = this.candidateImpulseZ = 0.0;
   }

   private void clearAccumulatedImpulses() {
      for (int slot = 0; slot < 33; slot++) {
         this.entryBySlot[slot] = -1;
      }

      this.impulseCount = 0;
      this.strongestImpulse = -1;
      this.strongestMagnitudeSq = 0.0;
      this.anyPlayer = false;
      this.leanApplied = false;
   }

   private void accumulateCandidate(boolean player) {
      if (this.candidateFromLean) {
         this.leanApplied = true;
      }

      int slot = this.candidateSegment < 0 ? 0 : this.candidateSegment + 1;
      int entry = this.entryBySlot[slot];
      double candidateWeight = Math.sqrt(this.candidateMagnitudeSq);
      if (entry < 0) {
         entry = this.impulseCount++;
         this.entryBySlot[slot] = entry;
         this.impulseSegment[entry] = this.candidateSegment;
         this.impulseSegmentT[entry] = this.candidateSegmentT;
         this.impulseX[entry] = this.candidateImpulseX;
         this.impulseY[entry] = this.candidateImpulseY;
         this.impulseZ[entry] = this.candidateImpulseZ;
         this.impulseContactWeight[entry] = candidateWeight;
         this.impulseFromPlayer[entry] = player;
      } else {
         double totalWeight = this.impulseContactWeight[entry] + candidateWeight;
         if (totalWeight > 1.0E-12) {
            this.impulseSegmentT[entry] = (this.impulseSegmentT[entry] * this.impulseContactWeight[entry] + this.candidateSegmentT * candidateWeight)
               / totalWeight;
         }

         this.impulseContactWeight[entry] = totalWeight;
         this.impulseX[entry] = this.impulseX[entry] + this.candidateImpulseX;
         this.impulseY[entry] = this.impulseY[entry] + this.candidateImpulseY;
         this.impulseZ[entry] = this.impulseZ[entry] + this.candidateImpulseZ;
         this.impulseFromPlayer[entry] = this.impulseFromPlayer[entry] | player;
      }

      double maxImpulse = this.candidateSegment < 0 ? 0.24 : 0.1;
      double magnitudeSq = this.magnitudeSq(entry);
      if (magnitudeSq > maxImpulse * maxImpulse) {
         double scale = maxImpulse / Math.sqrt(magnitudeSq);
         this.impulseX[entry] = this.impulseX[entry] * scale;
         this.impulseY[entry] = this.impulseY[entry] * scale;
         this.impulseZ[entry] = this.impulseZ[entry] * scale;
         magnitudeSq = maxImpulse * maxImpulse;
      }

      if (magnitudeSq <= 1.0E-10) {
         this.removeImpulse(entry);
      }

      this.recomputeStrongest();
   }

   private void removeImpulse(int entry) {
      int removedSlot = this.impulseSegment[entry] < 0 ? 0 : this.impulseSegment[entry] + 1;
      int last = --this.impulseCount;
      this.entryBySlot[removedSlot] = -1;
      if (entry != last) {
         this.impulseSegment[entry] = this.impulseSegment[last];
         this.impulseSegmentT[entry] = this.impulseSegmentT[last];
         this.impulseX[entry] = this.impulseX[last];
         this.impulseY[entry] = this.impulseY[last];
         this.impulseZ[entry] = this.impulseZ[last];
         this.impulseContactWeight[entry] = this.impulseContactWeight[last];
         this.impulseFromPlayer[entry] = this.impulseFromPlayer[last];
         int movedSlot = this.impulseSegment[entry] < 0 ? 0 : this.impulseSegment[entry] + 1;
         this.entryBySlot[movedSlot] = entry;
      }
   }

   private void recomputeStrongest() {
      this.strongestImpulse = -1;
      this.strongestMagnitudeSq = 0.0;
      this.anyPlayer = false;

      for (int entry = 0; entry < this.impulseCount; entry++) {
         this.anyPlayer = this.anyPlayer | this.impulseFromPlayer[entry];
         double magnitudeSq = this.magnitudeSq(entry);
         if (magnitudeSq > this.strongestMagnitudeSq) {
            this.strongestMagnitudeSq = magnitudeSq;
            this.strongestImpulse = entry;
         }
      }
   }

   private double magnitudeSq(int entry) {
      return this.impulseX[entry] * this.impulseX[entry] + this.impulseY[entry] * this.impulseY[entry] + this.impulseZ[entry] * this.impulseZ[entry];
   }

   public double broadMinX() {
      return finiteBound(this.minX) - 0.55;
   }

   public double broadMinY() {
      return finiteBound(this.minY) - 0.55;
   }

   public double broadMinZ() {
      return finiteBound(this.minZ) - 0.55;
   }

   public double broadMaxX() {
      return finiteBound(this.maxX) + 0.55;
   }

   public double broadMaxY() {
      return finiteBound(this.maxY) + 0.55;
   }

   public double broadMaxZ() {
      return finiteBound(this.maxZ) + 0.55;
   }

   public boolean hasImpulse() {
      return this.impulseCount > 0;
   }

   public boolean leanApplied() {
      return this.leanApplied;
   }

   public boolean sweepProjectile(double fromX, double fromY, double fromZ, double toX, double toY, double toZ, double radius) {
      this.sweptSegment = -2;
      if (this.transformedMode) {
         return this.sweepTransformedCapsules(fromX, fromY, fromZ, toX, toY, toZ, radius);
      }

      if (this.solver != null && finite3(fromX, fromY, fromZ) && finite3(toX, toY, toZ) && Double.isFinite(radius) && !(radius < 0.0)) {
         double best = Double.MAX_VALUE;

         for (int segment = 0; segment < this.chainCount; segment++) {
            if (LanternCollisionMath.capsuleCapsule(
                  fromX,
                  fromY,
                  fromZ,
                  toX,
                  toY,
                  toZ,
                  radius,
                  this.pivotX + this.solver.segmentStartX(segment),
                  this.pivotY + this.solver.segmentStartY(segment),
                  this.pivotZ + this.solver.segmentStartZ(segment),
                  this.pivotX + this.solver.segmentEndX(segment),
                  this.pivotY + this.solver.segmentEndY(segment),
                  this.pivotZ + this.solver.segmentEndZ(segment),
                  0.055,
                  this.contact
               )
               && this.contact.firstT < best) {
               best = this.contact.firstT;
               this.sweptSegment = segment;
               this.sweptT = this.contact.secondT;
               this.sweptPointX = this.contact.pointX;
               this.sweptPointY = this.contact.pointY;
               this.sweptPointZ = this.contact.pointZ;
            }
         }

         int lanternSegment = this.solver.lanternSegmentIndex();
         int lanternNode = this.solver.lanternNodeIndex();
         double centerX = this.pivotX + this.solver.nodeX(lanternNode);
         double centerY = this.pivotY + this.solver.nodeY(lanternNode);
         double centerZ = this.pivotZ + this.solver.nodeZ(lanternNode);
         double axisX = this.solver.segmentEndX(lanternSegment) - this.solver.segmentStartX(lanternSegment);
         double axisY = this.solver.segmentEndY(lanternSegment) - this.solver.segmentStartY(lanternSegment);
         double axisZ = this.solver.segmentEndZ(lanternSegment) - this.solver.segmentStartZ(lanternSegment);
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

         if (LanternCollisionMath.capsuleCapsule(
               fromX,
               fromY,
               fromZ,
               toX,
               toY,
               toZ,
               radius,
               centerX - axisX * this.lanternHalfLength,
               centerY - axisY * this.lanternHalfLength,
               centerZ - axisZ * this.lanternHalfLength,
               centerX + axisX * this.lanternHalfLength,
               centerY + axisY * this.lanternHalfLength,
               centerZ + axisZ * this.lanternHalfLength,
               this.lanternRadius,
               this.contact
            )
            && this.contact.firstT <= best) {
            this.sweptSegment = -1;
            this.sweptT = 1.0;
            this.sweptPointX = this.contact.pointX;
            this.sweptPointY = this.contact.pointY;
            this.sweptPointZ = this.contact.pointZ;
         }

         return this.sweptSegment != -2;
      } else {
         return false;
      }
   }

   private boolean sweepTransformedCapsules(double fromX, double fromY, double fromZ, double toX, double toY, double toZ, double radius) {
      if (finite3(fromX, fromY, fromZ) && finite3(toX, toY, toZ) && Double.isFinite(radius) && !(radius < 0.0)) {
         double best = Double.MAX_VALUE;

         for (int capsule = 0; capsule < this.transformedCapsuleCount; capsule++) {
            double capsuleRadius = this.transformedRadius[capsule];
            if (LanternCollisionMath.capsuleCapsule(
               fromX,
               fromY,
               fromZ,
               toX,
               toY,
               toZ,
               radius,
               this.transformedStartX[capsule],
               this.transformedStartY[capsule],
               this.transformedStartZ[capsule],
               this.transformedEndX[capsule],
               this.transformedEndY[capsule],
               this.transformedEndZ[capsule],
               capsuleRadius,
               this.contact
            )) {
               boolean body = this.transformedSegment[capsule] < 0;
               if (this.contact.firstT < best || body && this.contact.firstT <= best) {
                  best = this.contact.firstT;
                  this.sweptSegment = this.transformedSegment[capsule];
                  this.sweptT = body ? 1.0 : this.contact.secondT;
                  this.sweptPointX = this.contact.pointX;
                  this.sweptPointY = this.contact.pointY;
                  this.sweptPointZ = this.contact.pointZ;
               }
            }
         }

         return this.sweptSegment != -2;
      } else {
         return false;
      }
   }

   public int sweptSegmentIndex() {
      return this.sweptSegment;
   }

   public double sweptSegmentT() {
      return this.sweptT;
   }

   public double sweptPointX() {
      return this.sweptPointX;
   }

   public double sweptPointY() {
      return this.sweptPointY;
   }

   public double sweptPointZ() {
      return this.sweptPointZ;
   }

   public int impulseCount() {
      return this.impulseCount;
   }

   public int segmentIndex(int impulse) {
      return this.impulseSegment[this.checkedImpulse(impulse)];
   }

   public double segmentT(int impulse) {
      return this.impulseSegmentT[this.checkedImpulse(impulse)];
   }

   public double impulseX(int impulse) {
      return this.impulseX[this.checkedImpulse(impulse)];
   }

   public double impulseY(int impulse) {
      return this.impulseY[this.checkedImpulse(impulse)];
   }

   public double impulseZ(int impulse) {
      return this.impulseZ[this.checkedImpulse(impulse)];
   }

   public boolean fromPlayer(int impulse) {
      return this.impulseFromPlayer[this.checkedImpulse(impulse)];
   }

   public double magnitude(int impulse) {
      return Math.sqrt(this.magnitudeSq(this.checkedImpulse(impulse)));
   }

   public int segmentIndex() {
      return this.strongestImpulse < 0 ? -2 : this.impulseSegment[this.strongestImpulse];
   }

   public double segmentT() {
      return this.strongestImpulse < 0 ? 1.0 : this.impulseSegmentT[this.strongestImpulse];
   }

   public double impulseX() {
      return this.strongestImpulse < 0 ? 0.0 : this.impulseX[this.strongestImpulse];
   }

   public double impulseY() {
      return this.strongestImpulse < 0 ? 0.0 : this.impulseY[this.strongestImpulse];
   }

   public double impulseZ() {
      return this.strongestImpulse < 0 ? 0.0 : this.impulseZ[this.strongestImpulse];
   }

   public boolean fromPlayer() {
      return this.anyPlayer;
   }

   public double magnitude() {
      return Math.sqrt(this.strongestMagnitudeSq);
   }

   private int checkedImpulse(int impulse) {
      if (impulse >= 0 && impulse < this.impulseCount) {
         return impulse;
      } else {
         throw new IndexOutOfBoundsException("impulse " + impulse + " of " + this.impulseCount);
      }
   }

   private static double finite(double value) {
      return Double.isFinite(value) ? value : 0.0;
   }

   private static double finiteBound(double value) {
      return Double.isFinite(value) ? value : 0.0;
   }

   private static double lerp(double start, double end, double t) {
      return start + (end - start) * t;
   }

   private static boolean finite3(double x, double y, double z) {
      return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(z);
   }

   private static double clamp(double value, double min, double max) {
      if (!Double.isFinite(value)) {
         return min;
      } else {
         return value < min ? min : Math.min(value, max);
      }
   }

   public interface PointTransform {
      double[] apply(double var1, double var3, double var5);
   }
}

package dev.rilith.swinginglanterns.client.util;

import dev.rilith.swinginglanterns.api.SwingBody;

public record LanternBodyProfile(
   double pivotOffsetX,
   double pivotOffsetY,
   double pivotOffsetZ,
   double suspensionLength,
   double capsuleHalfLength,
   double capsuleRadius,
   boolean alwaysSolid,
   boolean serverAuthoredSwings,
   double hingeX,
   double hingeZ,
   double maxAngleRadians,
   double windResponse,
   double twist,
   double serverSwingScale,
   boolean alwaysPassable,
   double impulseScale,
   boolean neighbourContacts,
   double hangerLength,
   double mass,
   double timeScale
) {
   public static final LanternBodyProfile HANGING = new LanternBodyProfile(0.5, 1.0, 0.5, 0.5, 0.255, 0.215, false, false);
   private static final double CONTACT_MARGIN = 0.027499999999999997;
   private static final double WALL_HOOK_GAP = 0.0625;
   private static final double WALL_PIVOT_HEIGHT = 0.75;
   private static final double WALL_CAPSULE_RADIUS = 0.215;
   private static final double MIN_MEASURED_SUSPENSION = 0.1;
   private static final double MAX_MEASURED_SUSPENSION = 1.5;

   public LanternBodyProfile(
      double pivotOffsetX,
      double pivotOffsetY,
      double pivotOffsetZ,
      double suspensionLength,
      double capsuleHalfLength,
      double capsuleRadius,
      boolean alwaysSolid,
      boolean serverAuthoredSwings
   ) {
      this(
         pivotOffsetX,
         pivotOffsetY,
         pivotOffsetZ,
         suspensionLength,
         capsuleHalfLength,
         capsuleRadius,
         alwaysSolid,
         serverAuthoredSwings,
         0.0,
         0.0,
         0.0,
         1.0,
         1.0,
         1.0,
         false,
         1.0,
         true,
         0.0,
         1.0,
         1.0
      );
   }

   public static LanternBodyProfile fromSwingBody(SwingBody body) {
      boolean passable = body.solidity() == SwingBody.Solidity.PASSABLE;
      return new LanternBodyProfile(
         body.pivotX(),
         body.pivotY(),
         body.pivotZ(),
         body.suspension(),
         body.capsuleHalfLength(),
         body.capsuleRadius(),
         !passable,
         body.serverSwingImpulse() > 0.0,
         body.hingeX(),
         body.hingeZ(),
         Math.toRadians(body.maxAngleDegrees()),
         body.windResponse(),
         body.twist(),
         Math.max(0.0, body.serverSwingImpulse()),
         passable,
         body.pushScale(),
         false,
         0.0,
         body.mass(),
         body.swingSpeed()
      );
   }

   public static LanternBodyProfile chainHungFrom(SwingBody body) {
      boolean passable = body.solidity() == SwingBody.Solidity.PASSABLE;
      double hanger = Math.max(0.0, Math.min(1.0, 1.0 - body.pivotY()));
      return new LanternBodyProfile(
         0.5,
         1.0,
         0.5,
         body.suspension(),
         body.capsuleHalfLength(),
         body.capsuleRadius(),
         !passable,
         body.serverSwingImpulse() > 0.0,
         0.0,
         0.0,
         0.0,
         Math.min(1.0, body.windResponse()),
         body.twist(),
         Math.max(0.0, body.serverSwingImpulse()),
         passable,
         body.pushScale(),
         false,
         hanger,
         body.mass(),
         body.swingSpeed()
      );
   }

   public double ownPivotOffsetY() {
      return this.pivotOffsetY - this.hangerLength;
   }

   public LanternBodyProfile withPlayerScales(double windScale, double pushScale) {
      double wind = Double.isFinite(windScale) ? Math.max(0.0, windScale) : 1.0;
      double push = Double.isFinite(pushScale) ? Math.max(0.0, pushScale) : 1.0;
      return new LanternBodyProfile(
         this.pivotOffsetX,
         this.pivotOffsetY,
         this.pivotOffsetZ,
         this.suspensionLength,
         this.capsuleHalfLength,
         this.capsuleRadius,
         this.alwaysSolid,
         this.serverAuthoredSwings,
         this.hingeX,
         this.hingeZ,
         this.maxAngleRadians,
         this.windResponse * wind,
         this.twist,
         this.serverSwingScale,
         this.alwaysPassable,
         this.impulseScale * push,
         this.neighbourContacts,
         this.hangerLength,
         this.mass,
         this.timeScale
      );
   }

   public boolean hinged() {
      return this.hingeX != 0.0 || this.hingeZ != 0.0;
   }

   public double pivotX(int blockX) {
      return blockX + this.pivotOffsetX;
   }

   public double pivotY(int blockY, int chainCount) {
      return blockY + chainCount + this.pivotOffsetY;
   }

   public double pivotZ(int blockZ) {
      return blockZ + this.pivotOffsetZ;
   }

   public static LanternBodyProfile wallMounted(int stepX, int stepZ, int extensionPixels, double minY, double maxY) {
      double extension = extensionPixels / 16.0;
      double height = maxY - minY;
      double drop = 0.0625 + height;
      double suspension = clampMeasuredSuspension(drop - (minY + maxY) / 2.0);
      return new LanternBodyProfile(0.5 - stepX * extension, 0.75, 0.5 - stepZ * extension, suspension, Math.max(0.0, height / 2.0 - 0.215), 0.215, true, true);
   }

   public static LanternBodyProfile wallHookHung(double pivotOffsetX, double hookHeight, double pivotOffsetZ, double minY, double maxY, boolean solid) {
      double height = maxY - minY;
      double suspension = clampMeasuredSuspension(hookHeight - (minY + maxY) / 2.0);
      LanternBodyProfile body = new LanternBodyProfile(
         pivotOffsetX, hookHeight, pivotOffsetZ, suspension, Math.max(0.0, height / 2.0 - 0.215), 0.215, solid, false
      );
      return solid ? body : body.walkedThrough();
   }

   public static LanternBodyProfile ceilingHung(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
      if (Double.isFinite(minX) && Double.isFinite(minY) && Double.isFinite(minZ) && Double.isFinite(maxX) && Double.isFinite(maxY) && Double.isFinite(maxZ)) {
         double reach = Math.max(Math.max(0.5 - minX, maxX - 0.5), Math.max(0.5 - minZ, maxZ - 0.5));
         double radius = reach + 0.027499999999999997;
         double suspension = clampMeasuredSuspension(HANGING.pivotOffsetY() - (minY + maxY) / 2.0);
         return new LanternBodyProfile(
            HANGING.pivotOffsetX(),
            HANGING.pivotOffsetY(),
            HANGING.pivotOffsetZ(),
            suspension,
            Math.max(0.0, (maxY - minY) / 2.0 - radius),
            radius,
            false,
            false
         );
      } else {
         return HANGING;
      }
   }

   public LanternBodyProfile keptSolid() {
      return new LanternBodyProfile(
         this.pivotOffsetX,
         this.pivotOffsetY,
         this.pivotOffsetZ,
         this.suspensionLength,
         this.capsuleHalfLength,
         this.capsuleRadius,
         true,
         this.serverAuthoredSwings,
         this.hingeX,
         this.hingeZ,
         this.maxAngleRadians,
         this.windResponse,
         this.twist,
         this.serverSwingScale,
         false,
         this.impulseScale,
         this.neighbourContacts,
         this.hangerLength,
         this.mass,
         this.timeScale
      );
   }

   public LanternBodyProfile walkedThrough() {
      return new LanternBodyProfile(
         this.pivotOffsetX,
         this.pivotOffsetY,
         this.pivotOffsetZ,
         this.suspensionLength,
         this.capsuleHalfLength,
         this.capsuleRadius,
         false,
         this.serverAuthoredSwings,
         this.hingeX,
         this.hingeZ,
         this.maxAngleRadians,
         this.windResponse,
         this.twist,
         this.serverSwingScale,
         true,
         this.impulseScale,
         this.neighbourContacts,
         this.hangerLength,
         this.mass,
         this.timeScale
      );
   }

   private static double clampMeasuredSuspension(double suspension) {
      return Math.max(0.1, Math.min(1.5, suspension));
   }

   public static float wallModelDrop(double minY, double maxY) {
      return (float)(0.0625 + (maxY - minY));
   }

   public static float wallModelYawDegrees(int stepX, int stepZ) {
      if (stepZ < 0) {
         return 90.0F;
      } else if (stepX > 0) {
         return 180.0F;
      } else {
         return stepZ > 0 ? 270.0F : 0.0F;
      }
   }
}

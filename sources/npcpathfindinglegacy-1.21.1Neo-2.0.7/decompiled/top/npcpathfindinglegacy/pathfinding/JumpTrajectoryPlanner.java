package top.npcpathfindinglegacy.pathfinding;

final class JumpTrajectoryPlanner {
   static final double MAX_JUMP_VELOCITY = 0.5;
   static final double MAX_PARKOUR_SPEED = 0.54;
   private static final double GRAVITY = 0.08;
   private static final double VERTICAL_DRAG = 0.98;
   private static final int MAX_FLIGHT_TICKS = 32;

   private JumpTrajectoryPlanner() {
   }

   static double parkourVelocity(int tendency, int rise) {
      double speed = 0.37 + 0.13 * tendency / 100.0 + Math.max(0, rise) * 0.055;
      if (rise <= -2) {
         speed = Math.max(0.38, speed - 0.04);
      }

      return ensureReachableVerticalSpeed(speed, Math.max(0, rise));
   }

   static int estimateFlightTicks(double startY, double initialVelocityY, double landingY) {
      double y = startY;
      double velocityY = initialVelocityY;
      boolean reachedLandingHeight = startY >= landingY - 0.02;

      for (int tick = 1; tick <= 32; tick++) {
         y += velocityY;
         if (y >= landingY + 0.02) {
            reachedLandingHeight = true;
         }

         if (reachedLandingHeight && velocityY <= 0.0 && y <= landingY) {
            return tick;
         }

         velocityY = (velocityY - 0.08) * 0.98;
      }

      return 32;
   }

   static double horizontalSpeed(double remainingDistance, int remainingTicks, double maxSpeed) {
      if (!(remainingDistance <= 0.0) && !(maxSpeed <= 0.0)) {
         int ticks = Math.max(1, remainingTicks);
         return Math.min(maxSpeed, remainingDistance / ticks);
      } else {
         return 0.0;
      }
   }

   static double ensureReachableVerticalSpeed(double requestedSpeed, int rise) {
      if (rise <= 0) {
         return Math.min(0.5, requestedSpeed);
      }

      double speed = Math.min(0.5, Math.max(0.35, requestedSpeed));
      double requiredApex = rise + 0.12;

      while (speed < 0.5 && apexHeight(speed) < requiredApex) {
         speed += 0.01;
      }

      return Math.min(0.5, speed);
   }

   static double apexHeight(double initialVelocityY) {
      double y = 0.0;
      double velocityY = initialVelocityY;

      for (int tick = 0; tick < 32 && velocityY > 0.0; tick++) {
         y += velocityY;
         velocityY = (velocityY - 0.08) * 0.98;
      }

      return y;
   }
}

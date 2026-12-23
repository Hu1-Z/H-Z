package dev.rilith.swinginglanterns.api;

public final class SwingEvent {
   private final long blockPos;
   private final SwingEvent.Cause cause;
   private final double speed;
   private final double directionX;
   private final double directionY;
   private final double directionZ;
   private final boolean serverAuthored;
   private final boolean localPlayer;

   public SwingEvent(
      long blockPos, SwingEvent.Cause cause, double speed, double directionX, double directionY, double directionZ, boolean serverAuthored, boolean localPlayer
   ) {
      this.blockPos = blockPos;
      this.cause = cause;
      this.speed = speed;
      this.directionX = directionX;
      this.directionY = directionY;
      this.directionZ = directionZ;
      this.serverAuthored = serverAuthored;
      this.localPlayer = localPlayer;
   }

   public long blockPos() {
      return this.blockPos;
   }

   public SwingEvent.Cause cause() {
      return this.cause;
   }

   public double speed() {
      return this.speed;
   }

   public double directionX() {
      return this.directionX;
   }

   public double directionY() {
      return this.directionY;
   }

   public double directionZ() {
      return this.directionZ;
   }

   public boolean serverAuthored() {
      return this.serverAuthored;
   }

   public boolean localPlayer() {
      return this.localPlayer;
   }

   @Override
   public String toString() {
      return "SwingEvent["
         + this.cause
         + ", speed="
         + this.speed
         + ", dir="
         + this.directionX
         + ","
         + this.directionY
         + ","
         + this.directionZ
         + (this.serverAuthored ? ", server" : "")
         + (this.localPlayer ? ", local player" : "")
         + "]";
   }

   public enum Cause {
      ENTITY,
      HAND,
      PROJECTILE,
      BLAST,
      SERVER_EVENT;
   }
}

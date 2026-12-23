package com.macatmovie.livingwind.wind;

public record WindSnapshot(
   float strength,
   float directionDegrees,
   float turbulence,
   float directionInstability,
   float gustStrength,
   boolean windyPeriod,
   boolean stormFront,
   long gameTime
) {
   public float windX() {
      return WindMath.windX(this.strength, this.directionDegrees);
   }

   public float windZ() {
      return WindMath.windZ(this.strength, this.directionDegrees);
   }
}

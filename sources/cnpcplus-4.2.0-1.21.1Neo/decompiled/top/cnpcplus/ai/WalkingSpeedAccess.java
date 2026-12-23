package top.cnpcplus.ai;

public interface WalkingSpeedAccess {
   float cnpcplus$getWalkingSpeed();

   void cnpcplus$setWalkingSpeed(float var1);

   default float getWalkingSpeedFloat() {
      return this.cnpcplus$getWalkingSpeed();
   }

   default void setWalkingSpeedFloat(float speed) {
      this.cnpcplus$setWalkingSpeed(speed);
   }
}

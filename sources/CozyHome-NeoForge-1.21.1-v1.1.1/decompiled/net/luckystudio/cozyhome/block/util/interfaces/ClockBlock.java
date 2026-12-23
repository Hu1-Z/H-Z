package net.luckystudio.cozyhome.block.util.interfaces;

import net.minecraft.world.level.Level;

public interface ClockBlock {
   int getTicks();

   void incrementTicks();

   float getCurrentHourHandAngle();

   void setCurrentHourHandAngle(float var1);

   float getLastHourHandAngle();

   void setLastHourHandAngle(float var1);

   float getCurrentMinuteHandAngle();

   void setCurrentMinuteHandAngle(float var1);

   float getLastMinuteHandAngle();

   void setLastMinuteHandAngle(float var1);

   float getCurrentPendulumAngle();

   void setCurrentPendulumAngle(float var1);

   float getLastPendulumAngle();

   void setLastPendulumAngle(float var1);

   Level getLevel();
}

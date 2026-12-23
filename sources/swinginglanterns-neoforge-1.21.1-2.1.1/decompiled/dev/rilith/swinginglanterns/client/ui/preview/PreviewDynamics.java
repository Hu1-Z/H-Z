package dev.rilith.swinginglanterns.client.ui.preview;

import dev.rilith.swinginglanterns.client.util.LanternBodyProfile;
import dev.rilith.swinginglanterns.config.LanternConfig;

public interface PreviewDynamics {
   int MAX_BODIES = 6;
   int MAX_SEGMENTS = 8;

   void setBody(int var1, LanternBodyProfile var2, int var3, boolean var4);

   void clearBody(int var1);

   boolean hasBody(int var1);

   void setWind(int var1, float var2, float var3);

   int advance(double var1, LanternConfig var3);

   int segmentCount(int var1);

   void segment(int var1, int var2, float[] var3);

   boolean simulates();

   boolean hit(int var1, double var2, double var4, double var6, LanternConfig var8);

   boolean gust(int var1, double var2, double var4, double var6);

   boolean blast(int var1, double var2, double var4, double var6, double var8, double var10);

   float windSuppression(int var1);

   boolean resting(int var1);

   void reset();
}

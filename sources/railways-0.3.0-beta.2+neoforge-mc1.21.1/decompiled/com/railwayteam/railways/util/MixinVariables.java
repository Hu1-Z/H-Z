package com.railwayteam.railways.util;

import org.jetbrains.annotations.ApiStatus.Internal;

public class MixinVariables {
   @Internal
   public static boolean trackEdgeTemporarilyFlipped = false;
   @Internal
   public static boolean trackEdgeCarriageTravelling = false;
   @Internal
   public static boolean temporarilySkipSwitches = false;
   @Internal
   public static int signalPropagatorCallDepth = 0;
   @Internal
   public static int navigationCallDepth = 0;
   @Internal
   public static boolean largeGhastFireballExplosion = false;
}

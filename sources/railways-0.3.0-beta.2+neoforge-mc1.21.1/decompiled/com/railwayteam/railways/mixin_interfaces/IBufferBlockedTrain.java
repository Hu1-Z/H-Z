package com.railwayteam.railways.mixin_interfaces;

public interface IBufferBlockedTrain {
   boolean railways$isControlBlocked();

   void railways$setControlBlocked(boolean var1, boolean var2);

   int railways$getBlockedSign();
}

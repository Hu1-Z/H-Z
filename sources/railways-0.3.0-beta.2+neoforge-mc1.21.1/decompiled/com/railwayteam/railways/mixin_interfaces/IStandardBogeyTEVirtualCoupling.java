package com.railwayteam.railways.mixin_interfaces;

import net.minecraft.core.Direction;

public interface IStandardBogeyTEVirtualCoupling {
   void setCouplingDistance(double var1);

   double getCouplingDistance();

   void setCouplingDirection(Direction var1);

   Direction getCouplingDirection();

   void setFront(boolean var1);

   boolean getFront();
}

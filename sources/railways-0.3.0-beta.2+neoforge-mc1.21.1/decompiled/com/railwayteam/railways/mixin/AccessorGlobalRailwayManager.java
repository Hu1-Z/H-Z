package com.railwayteam.railways.mixin;

import com.simibubi.create.content.trains.GlobalRailwayManager;
import com.simibubi.create.content.trains.RailwaySavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlobalRailwayManager.class)
public interface AccessorGlobalRailwayManager {
   @Accessor("savedData")
   RailwaySavedData railways$getSavedData();
}

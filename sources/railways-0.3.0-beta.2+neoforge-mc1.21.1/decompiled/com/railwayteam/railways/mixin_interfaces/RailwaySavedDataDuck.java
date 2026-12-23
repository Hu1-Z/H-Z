package com.railwayteam.railways.mixin_interfaces;

import com.simibubi.create.content.trains.entity.Train;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;

public interface RailwaySavedDataDuck {
   Map<UUID, Train> railway$getShadowTrains();

   Map<ResourceLocation, UUID> railways$getShadowKeys();
}

package com.railwayteam.railways.registry.neoforge;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.registry.CREntities;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public class CREntityAttributesImpl {
   public static void registerAttributes(EntityAttributeCreationEvent event) {
      event.put((EntityType)CREntities.CONDUCTOR.get(), ConductorEntity.createAttributes().build());
   }
}

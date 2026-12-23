package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;

@RegistryContainer
public class ModEntities {
   public static final RegistryEntry<EntityType<Seat>> SEAT = RegistryEntry.entityType(
      Utils.resource("seat"), () -> Builder.of((entityType, level) -> new Seat(level), MobCategory.MISC).sized(0.0F, 0.0F).build("seat")
   );
}

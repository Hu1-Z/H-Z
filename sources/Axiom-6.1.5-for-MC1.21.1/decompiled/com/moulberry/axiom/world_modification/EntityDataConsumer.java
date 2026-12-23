package com.moulberry.axiom.world_modification;

import java.util.Map;
import java.util.UUID;
import net.minecraft.class_2487;

@FunctionalInterface
public interface EntityDataConsumer {
   void accept(Map<UUID, class_2487> var1);
}

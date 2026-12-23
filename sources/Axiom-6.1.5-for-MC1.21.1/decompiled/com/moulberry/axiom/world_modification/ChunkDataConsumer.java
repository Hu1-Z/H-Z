package com.moulberry.axiom.world_modification;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.class_2680;
import net.minecraft.class_2841;

@FunctionalInterface
public interface ChunkDataConsumer {
   void accept(Long2ObjectMap<CompressedBlockEntity> var1, Long2ObjectMap<class_2841<class_2680>> var2);
}

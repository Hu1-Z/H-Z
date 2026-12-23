package com.railwayteam.railways.neoforge.mixin;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import java.util.Set;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.network.ServerPlayerConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ChunkMap.class)
public interface ChunkMapAccessor {
   @Accessor
   Int2ObjectMap<?> getEntityMap();

   @Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
   interface TrackedEntityAccessor {
      @Accessor
      Set<ServerPlayerConnection> getSeenBy();
   }
}

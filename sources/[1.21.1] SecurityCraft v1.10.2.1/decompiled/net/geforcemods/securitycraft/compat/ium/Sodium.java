package net.geforcemods.securitycraft.compat.ium;

import net.caffeinemc.mods.sodium.client.render.chunk.map.ChunkTrackerHolder;
import net.minecraft.client.multiplayer.ClientLevel;

public class Sodium implements IumCompat.IumMod {
   @Override
   public void onChunkStatusAdded(ClientLevel level, int x, int z) {
      ChunkTrackerHolder.get(level).onChunkStatusAdded(x, z, 1);
   }

   @Override
   public void onChunkStatusRemoved(ClientLevel level, int x, int z) {
      ChunkTrackerHolder.get(level).onChunkStatusRemoved(x, z, 1);
   }
}

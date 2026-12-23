package net.geforcemods.securitycraft.compat.ium;

import net.minecraft.client.multiplayer.ClientLevel;
import org.embeddedt.embeddium.impl.render.chunk.map.ChunkTrackerHolder;

public class Embeddium implements IumCompat.IumMod {
   @Override
   public void onChunkStatusAdded(ClientLevel level, int x, int z) {
      ChunkTrackerHolder.get(level).onChunkStatusAdded(x, z, 1);
   }

   @Override
   public void onChunkStatusRemoved(ClientLevel level, int x, int z) {
      ChunkTrackerHolder.get(level).onChunkStatusRemoved(x, z, 1);
   }
}

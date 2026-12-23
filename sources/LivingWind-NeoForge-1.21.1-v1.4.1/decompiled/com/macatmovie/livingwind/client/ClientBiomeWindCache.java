package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.wind.WindBiomeModifiers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public final class ClientBiomeWindCache {
   private static final int STEP = 8;
   private static final int SIZE = 15;
   private static final int RADIUS = 7;
   private static volatile ClientBiomeWindCache.Snapshot snapshot;
   private static int lastUpdateTick = Integer.MIN_VALUE;

   private ClientBiomeWindCache() {
   }

   public static void tick(ClientLevel level, Player player, int tick) {
      if (level.dimension() == Level.NETHER
         && !ClientWindState.dimensionWindDisabled()
         && level.registryAccess().registryOrThrow(Registries.BIOME).containsKey(WindBiomeModifiers.BLACK_ICE_GLACIERS.location())) {
         ClientWindState.setBiomeWeight(level.getBiome(player.blockPosition()).is(WindBiomeModifiers.BLACK_ICE_GLACIERS) ? 1.0F : 0.0F);
         ClientBiomeWindCache.Snapshot old = snapshot;
         int px = player.getBlockX();
         int pz = player.getBlockZ();
         int py = player.getBlockY();
         if (old == null
            || tick - lastUpdateTick >= 12
            || Math.abs(px - (old.originX + 56)) >= 7
            || Math.abs(pz - (old.originZ + 56)) >= 7
            || Math.abs(py - old.y) >= 8) {
            int x0 = px - 56;
            int z0 = pz - 56;
            float[] sampled = new float[225];
            MutableBlockPos pos = new MutableBlockPos();

            for (int z = 0; z < 15; z++) {
               int bz = z0 + z * 8;

               for (int x = 0; x < 15; x++) {
                  int bx = x0 + x * 8;
                  if (level.hasChunk(bx >> 4, bz >> 4)) {
                     sampled[z * 15 + x] = level.getBiome(pos.set(bx, py, bz)).is(WindBiomeModifiers.BLACK_ICE_GLACIERS) ? 1.0F : 0.0F;
                  }
               }
            }

            snapshot = new ClientBiomeWindCache.Snapshot(x0, z0, py, sampled);
            lastUpdateTick = tick;
         }
      } else {
         snapshot = null;
         ClientWindState.setBiomeWeight(0.0F);
      }
   }

   public static float glacierWeightAt(double x, double z) {
      ClientBiomeWindCache.Snapshot grid = snapshot;
      if (grid == null) {
         return 0.0F;
      } else {
         float gx = (float)((x - grid.originX) / 8.0);
         float gz = (float)((z - grid.originZ) / 8.0);
         if (!(gx < 0.0F) && !(gz < 0.0F) && !(gx >= 14.0F) && !(gz >= 14.0F)) {
            int ix = (int)gx;
            int iz = (int)gz;
            float fx = gx - ix;
            float fz = gz - iz;
            int i = iz * 15 + ix;
            float[] a = grid.samples;
            float top = a[i] + (a[i + 1] - a[i]) * fx;
            float bottom = a[i + 15] + (a[i + 15 + 1] - a[i + 15]) * fx;
            return top + (bottom - top) * fz;
         } else {
            return 0.0F;
         }
      }
   }

   public static void reset() {
      snapshot = null;
      lastUpdateTick = Integer.MIN_VALUE;
   }

   private record Snapshot(int originX, int originZ, int y, float[] samples) {
   }
}

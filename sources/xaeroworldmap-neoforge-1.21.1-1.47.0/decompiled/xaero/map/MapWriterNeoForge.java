package xaero.map;

import xaero.map.biome.BiomeGetter;
import xaero.map.cache.BlockStateShortShapeCache;
import xaero.map.region.OverlayManager;

public class MapWriterNeoForge extends MapWriter {
   public MapWriterNeoForge(OverlayManager overlayManager, BlockStateShortShapeCache blockStateShortShapeCache, BiomeGetter biomeGetter) {
      super(overlayManager, blockStateShortShapeCache, biomeGetter);
   }
}

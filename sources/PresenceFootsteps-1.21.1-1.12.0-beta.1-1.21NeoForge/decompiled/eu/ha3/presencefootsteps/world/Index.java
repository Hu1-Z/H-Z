package eu.ha3.presencefootsteps.world;

import eu.ha3.presencefootsteps.util.BlockReport;
import net.minecraft.resources.ResourceLocation;

public interface Index<K, V> extends Loadable, BlockReport.Reportable {
   V lookup(K var1);

   boolean contains(ResourceLocation var1);
}

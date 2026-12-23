package eu.ha3.presencefootsteps.world;

import eu.ha3.presencefootsteps.util.BlockReport;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Set;

public interface Lookup<T> extends Loadable, BlockReport.Reportable {
   SoundsKey getAssociation(T var1, String var2);

   Set<String> getSubstrates();

   default Map<String, SoundsKey> getAssociations(T state) {
      Map<String, SoundsKey> result = new Object2ObjectOpenHashMap();

      for (String substrate : this.getSubstrates()) {
         SoundsKey association = this.getAssociation(state, substrate);
         if (association.isResult()) {
            result.put(substrate, association);
         }
      }

      return Object2ObjectMaps.unmodifiable(new Object2ObjectOpenHashMap(result));
   }

   boolean contains(T var1);
}

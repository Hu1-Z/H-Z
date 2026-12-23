package reloc.org.sat4j.minisat.learning;

import reloc.org.sat4j.annotations.Feature;
import reloc.org.sat4j.minisat.core.DataStructureFactory;
import reloc.org.sat4j.specs.Constr;

@Feature(value = "learning", parent = "expert")
public final class NoLearningNoHeuristics<D extends DataStructureFactory> extends AbstractLearning<D> {
   private static final long serialVersionUID = 1L;

   @Override
   public void learns(Constr reason) {
   }
}

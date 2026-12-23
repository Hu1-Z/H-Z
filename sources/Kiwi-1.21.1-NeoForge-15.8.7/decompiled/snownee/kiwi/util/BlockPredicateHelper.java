package snownee.kiwi.util;

import java.util.Optional;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.world.level.block.state.BlockState;
import org.apache.commons.lang3.NotImplementedException;

public class BlockPredicateHelper {
   public static final BlockPredicate ANY = new BlockPredicate(Optional.empty(), Optional.empty(), Optional.empty());

   public static boolean fastMatch(BlockPredicate predicate, BlockState blockstate) {
      if (predicate == null) {
         return true;
      } else if (predicate.blocks().isPresent() && !((HolderSet)predicate.blocks().get()).contains(blockstate.getBlockHolder())) {
         return false;
      } else if (!predicate.properties().map(propPredicate -> propPredicate.matches(blockstate)).orElse(Boolean.TRUE)) {
         return false;
      } else if (predicate.nbt().isPresent()) {
         throw new NotImplementedException();
      } else {
         return true;
      }
   }
}

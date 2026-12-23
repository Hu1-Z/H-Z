package eu.ha3.presencefootsteps.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;

public interface Solver {
   String MESSY_FOLIAGE_STRATEGY = "find_messy_foliage";

   Association findAssociation(AssociationPool var1, LivingEntity var2, double var3, boolean var5);

   Association findAssociation(AssociationPool var1, LivingEntity var2, BlockPos var3, String var4);
}

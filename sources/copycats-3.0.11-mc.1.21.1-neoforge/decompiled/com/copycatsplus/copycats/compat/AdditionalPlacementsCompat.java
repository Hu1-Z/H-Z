package com.copycatsplus.copycats.compat;

import com.copycatsplus.copycats.foundation.copycat.ICopycatBlock;
import com.firemerald.additionalplacements.generation.IBlockBlacklister;
import com.firemerald.additionalplacements.generation.RegistrationInitializer;
import java.util.function.Consumer;
import net.minecraft.world.level.block.Block;

public class AdditionalPlacementsCompat implements RegistrationInitializer {
   public void addGlobalBlacklisters(Consumer<IBlockBlacklister<Block>> register) {
      register.accept((t, rl) -> t instanceof ICopycatBlock);
   }
}

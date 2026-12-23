package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public interface IExplosive {
   void explode(Level var1, BlockPos var2);

   boolean activateMine(Level var1, BlockPos var2);

   boolean defuseMine(Level var1, BlockPos var2);

   boolean isActive(Level var1, BlockPos var2);

   boolean isDefusable();
}

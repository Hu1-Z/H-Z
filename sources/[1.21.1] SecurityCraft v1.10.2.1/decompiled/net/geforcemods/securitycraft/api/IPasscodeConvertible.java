package net.geforcemods.securitycraft.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IPasscodeConvertible {
   boolean isUnprotectedBlock(BlockState var1);

   boolean isProtectedBlock(BlockState var1);

   boolean protect(Player var1, Level var2, BlockPos var3);

   boolean unprotect(Player var1, Level var2, BlockPos var3);

   default int getRequiredKeyPanels(BlockState state) {
      return 1;
   }
}

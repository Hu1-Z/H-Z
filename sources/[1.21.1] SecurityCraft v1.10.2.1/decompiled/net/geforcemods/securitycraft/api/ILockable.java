package net.geforcemods.securitycraft.api;

import net.geforcemods.securitycraft.blockentities.SonicSecuritySystemBlockEntity;
import net.geforcemods.securitycraft.misc.BlockEntityTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface ILockable {
   default BlockEntity getThisBlockEntity() {
      return (BlockEntity)this;
   }

   default boolean isLockedBySSS() {
      BlockEntity thisBe = this.getThisBlockEntity();

      for (SonicSecuritySystemBlockEntity be : BlockEntityTracker.SONIC_SECURITY_SYSTEM.getBlockEntitiesInRange(thisBe.getLevel(), thisBe.getBlockPos())) {
         if (be.isActive() && be.isLinkedToBlock(thisBe.getBlockPos())) {
            return be.wasCorrectTunePlayed() == be.disablesBlocksWhenTuneIsPlayed();
         }
      }

      return false;
   }

   default boolean disableInteractionWhenLocked(Level level, BlockPos pos, Player player) {
      return true;
   }
}

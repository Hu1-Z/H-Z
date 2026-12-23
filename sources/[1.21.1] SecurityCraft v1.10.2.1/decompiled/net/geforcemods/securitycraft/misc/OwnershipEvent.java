package net.geforcemods.securitycraft.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public class OwnershipEvent extends Event {
   private Level level;
   private BlockPos pos;
   private Player player;

   public OwnershipEvent(Level level, BlockPos pos, Player player) {
      this.level = level;
      this.pos = pos;
      this.player = player;
   }

   public Level getLevel() {
      return this.level;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Player getPlayer() {
      return this.player;
   }
}

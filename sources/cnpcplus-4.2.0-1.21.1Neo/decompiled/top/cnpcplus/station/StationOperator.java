package top.cnpcplus.station;

import java.util.UUID;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public interface StationOperator {
   UUID cnpcplus$getOperator();

   void cnpcplus$setOperator(UUID var1);

   static Player player(BlockEntity block) {
      UUID id = ((StationOperator)block).cnpcplus$getOperator();
      return id != null && block.getLevel().getServer() != null ? block.getLevel().getServer().getPlayerList().getPlayer(id) : null;
   }
}

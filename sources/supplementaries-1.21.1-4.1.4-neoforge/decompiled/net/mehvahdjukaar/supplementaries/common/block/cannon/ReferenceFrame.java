package net.mehvahdjukaar.supplementaries.common.block.cannon;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.common.network.SyncCannonPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public interface ReferenceFrame {
   Vec3 position(float var1);

   Quaternionf getRotation(float var1);

   Vec3 velocity();

   void applyRecoil(Vec3 var1);

   TileOrEntityTarget makeNetworkTarget();

   boolean isStillValid(Player var1);

   boolean shouldRotatePlayerFaceWhenManeuvering();

   boolean impedePlayerMovementWhenManeuvering();

   boolean canManeuverFromGUI(Player var1);

   default void syncToServer(CannonBlockTile tile, Quaternionf localRot, byte firePower, boolean ignite, boolean removeOwner, Player player) {
      NetworkHelper.sendToServer(new SyncCannonPacket(localRot, firePower, ignite, removeOwner, Optional.empty(), this.makeNetworkTarget()));
   }

   default void syncToClients(CannonBlockTile tile, Quaternionf localRot, byte firePower, boolean ignite, Optional<BallisticData> ballisticData) {
      if (tile.getLevel() instanceof ServerLevel sl) {
         NetworkHelper.sendToAllClientPlayersInDefaultRange(
            sl, BlockPos.containing(this.position(1.0F)), new SyncCannonPacket(localRot, firePower, ignite, false, ballisticData, this.makeNetworkTarget())
         );
      }
   }
}

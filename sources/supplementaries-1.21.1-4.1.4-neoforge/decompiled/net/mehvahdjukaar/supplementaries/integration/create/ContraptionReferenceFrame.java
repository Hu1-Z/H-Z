package net.mehvahdjukaar.supplementaries.integration.create;

import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.common.block.cannon.ReferenceFrame;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.mehvahdjukaar.supplementaries.common.block.tiles.CannonBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public record ContraptionReferenceFrame(Entity contraption, BlockPos localPos) implements ReferenceFrame {
   @Override
   public Vec3 position(float partialTicks) {
      return CreateCompat.contraptionPosToGlobalPos(this.contraption, Vec3.atCenterOf(this.localPos), partialTicks);
   }

   @Override
   public Quaternionf getRotation(float partialTicks) {
      return CreateCompat.getContraptionRotation(this.contraption, partialTicks);
   }

   @Override
   public Vec3 velocity() {
      return CreateCompat.getContactPointMotion(this.contraption, this.position(1.0F));
   }

   @Override
   public void applyRecoil(Vec3 recoil) {
      this.contraption.addDeltaMovement(recoil);
   }

   @Override
   public TileOrEntityTarget makeNetworkTarget() {
      return TileOrEntityTarget.of(this.contraption);
   }

   @Override
   public boolean isStillValid(Player player) {
      return !this.contraption.isRemoved();
   }

   @Override
   public boolean shouldRotatePlayerFaceWhenManeuvering() {
      return true;
   }

   @Override
   public boolean impedePlayerMovementWhenManeuvering() {
      return true;
   }

   @Override
   public boolean canManeuverFromGUI(Player player) {
      return true;
   }

   @Override
   public void syncToServer(CannonBlockTile tile, Quaternionf localRot, byte firePower, boolean ignite, boolean removeOwner, Player player) {
      NetworkHelper.sendToServer(
         new SyncContraptionCannonPacket(
            this.contraption.getUUID(), this.localPos, localRot, firePower, ignite, removeOwner, Optional.empty(), player.getUUID()
         )
      );
   }

   @Override
   public void syncToClients(CannonBlockTile tile, Quaternionf localRot, byte firePower, boolean ignite, Optional<BallisticData> ballisticData) {
   }
}

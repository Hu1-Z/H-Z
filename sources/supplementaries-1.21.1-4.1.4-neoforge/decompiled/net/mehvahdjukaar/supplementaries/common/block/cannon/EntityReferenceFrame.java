package net.mehvahdjukaar.supplementaries.common.block.cannon;

import net.mehvahdjukaar.moonlight.api.misc.TileOrEntityTarget;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.moonlight.api.util.math.EntityAngles;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSendKnockbackPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class EntityReferenceFrame implements ReferenceFrame {
   private final Entity entity;

   public EntityReferenceFrame(Entity entity) {
      this.entity = entity;
   }

   @Override
   public Vec3 position(float partialTicks) {
      return this.entity.getPosition(partialTicks);
   }

   @Override
   public Quaternionf getRotation(float partialTicks) {
      return EntityAngles.of(this.entity.getViewXRot(partialTicks), this.entity.getViewYRot(partialTicks)).toQuaternion();
   }

   @Override
   public Vec3 velocity() {
      return this.entity.getDeltaMovement();
   }

   @Override
   public boolean isStillValid(Player player) {
      return !this.entity.isRemoved();
   }

   @Override
   public void applyRecoil(Vec3 recoil) {
      if (this.entity.hasControllingPassenger()) {
         NetworkHelper.sendToAllClientPlayersTrackingEntity(this.entity, new ClientBoundSendKnockbackPacket(this.entity.getId(), recoil));
      } else {
         this.entity.addDeltaMovement(recoil);
      }
   }

   @Override
   public TileOrEntityTarget makeNetworkTarget() {
      return TileOrEntityTarget.of(this.entity);
   }

   @Override
   public boolean shouldRotatePlayerFaceWhenManeuvering() {
      return false;
   }

   @Override
   public boolean impedePlayerMovementWhenManeuvering() {
      return false;
   }

   @Override
   public boolean canManeuverFromGUI(Player player) {
      return false;
   }
}

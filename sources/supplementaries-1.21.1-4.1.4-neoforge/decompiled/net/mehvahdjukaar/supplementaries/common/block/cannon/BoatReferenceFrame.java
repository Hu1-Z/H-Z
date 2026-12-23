package net.mehvahdjukaar.supplementaries.common.block.cannon;

import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class BoatReferenceFrame extends EntityReferenceFrame {
   private final CannonBoatEntity boat;

   public BoatReferenceFrame(CannonBoatEntity boat) {
      super(boat);
      this.boat = boat;
   }

   @Override
   public boolean isStillValid(Player player) {
      return this.boat.stillValid(player);
   }

   @Override
   public Vec3 position(float partialTicks) {
      float yaw = this.boat.getViewYRot(partialTicks);
      Vec3 vv = this.boat.getCannonOffset();
      vv = vv.yRot(-((float) (Math.PI / 180.0) * (yaw + 180.0F)));
      return this.boat.getPosition(partialTicks).add(vv);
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
      return this.boat.getControllingPassenger() == player;
   }
}

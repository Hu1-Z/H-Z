package net.mehvahdjukaar.supplementaries.common.entities.controllers;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.MoveControl.Operation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;

public class BoatMoveController extends MoveControl {
   private static final float PLAYER_PADDLE_POWER = 0.04F;
   private static final float PLAYER_MOVEMENT_SPEED = 0.1F;
   private static final float PADDLE_POWER_SCALE = 0.25F;
   private static final float MAX_TURN_PER_TICK = 45.0F;
   private static final float ONE_PADDLE_TURN_ANGLE = 60.0F;

   public BoatMoveController(Mob mob) {
      super(mob);
   }

   public void tick() {
      if (this.mob.getControlledVehicle() instanceof Boat boat) {
         if (this.operation == Operation.MOVE_TO) {
            this.operation = Operation.WAIT;
            double dx = this.wantedX - boat.getX();
            double dz = this.wantedZ - boat.getZ();
            if (dx * dx + dz * dz < 2.5000003E-7F) {
               this.mob.setZza(0.0F);
               return;
            }

            float wantedYaw = (float)(Mth.atan2(dz, dx) * 180.0F / (float)Math.PI) - 90.0F;
            float speed = (float)(this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED));
            this.mob.setSpeed(speed);
            this.mob.setZza(0.0F);
            this.driveBoat(boat, wantedYaw, speed);
         } else {
            this.mob.setZza(0.0F);
         }
      } else {
         super.tick();
      }
   }

   private void driveBoat(Boat boat, float wantedYaw, float speed) {
      float oldYaw = boat.getYRot();
      float newYaw = this.rotlerp(oldYaw, wantedYaw, 45.0F);
      boat.setYRot(newYaw);
      this.mob.setYRot(newYaw);
      this.mob.setYBodyRot(newYaw);
      float power = speed / 0.1F * 0.04F * 0.25F;
      Vec3 push = new Vec3(Mth.sin(-newYaw * (float) (Math.PI / 180.0)) * power, 0.0, Mth.cos(newYaw * (float) (Math.PI / 180.0)) * power);
      boat.setDeltaMovement(boat.getDeltaMovement().add(push));
      float turn = Mth.wrapDegrees(wantedYaw - oldYaw);
      boolean forward = Math.abs(turn) < 60.0F;
      boat.setPaddleState(forward || turn > 0.0F, forward || turn < 0.0F);
   }
}

package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleType;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.OBB;
import frontline.combat.fcp.entity.vehicle.GroundContact;
import frontline.combat.fcp.entity.vehicle.RigidTerrainRest;
import frontline.combat.fcp.team.VehicleTeamLock;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VehicleEntity.class)
public abstract class VehicleGroundContactMixin implements GroundContact {
   @Unique
   private float fcp$groundShift;
   @Unique
   private float fcp$groundShiftO;
   @Unique
   private static final double FCP$CLIMB_EASE = 0.1;
   @Unique
   private static final double FCP$STEP_MIN = 0.2;
   @Unique
   private static final double FCP$STEP_MAX = 2.0;
   @Unique
   private static final double FCP$REST_DEADBAND = 0.15;
   @Unique
   private final RigidTerrainRest.RestMemo fcp$restMemo = new RigidTerrainRest.RestMemo();
   @Unique
   private double fcp$restHeight = Double.NaN;
   @Unique
   private double fcp$midHeight = Double.NaN;
   @Unique
   private static final double FCP$MAX_SINK = 0.2;
   @Unique
   private static final double FCP$SINK_EASE = 0.4;
   @Unique
   private double fcp$shownY;
   @Unique
   private boolean fcp$climbing;
   @Unique
   private float fcp$stepShift;
   @Unique
   private float fcp$stepShiftO;

   @Inject(method = "baseTick", at = @At("TAIL"))
   private void fcp$updateGroundShift(CallbackInfo ci) {
      this.fcp$groundShiftO = this.fcp$groundShift;
      float target = GroundContact.solve((VehicleEntity)this);
      this.fcp$groundShift = this.fcp$groundShift + (target - this.fcp$groundShift) * 0.4F;
      if (Math.abs(this.fcp$groundShift) < 1.0E-4F) {
         this.fcp$groundShift = 0.0F;
      }
   }

   @Inject(
      method = "baseTick",
      at = @At(value = "INVOKE", remap = false, target = "Lcom/atsuishio/superbwarfare/entity/vehicle/base/VehicleEntity;lowHealthWarning()V")
   )
   private void fcp$easeStep(CallbackInfo ci) {
      VehicleEntity self = (VehicleEntity)this;
      if (VehicleTeamLock.isFcpVehicle(self)) {
         this.fcp$stepShiftO = this.fcp$stepShift;
         VehicleType type = self.getVehicleType();
         double rise = self.getY() - self.yo;
         double rest = this.fcp$restHeight;
         this.fcp$restHeight = Double.NaN;
         double mid = Double.isNaN(this.fcp$midHeight) ? -2.0 : this.fcp$midHeight;
         this.fcp$midHeight = Double.NaN;
         if (rise > 2.0) {
            this.fcp$climbing = false;
            this.fcp$stepShift = this.fcp$stepShiftO = 0.0F;
         } else {
            if (!this.fcp$climbing) {
               if (rise <= 0.2 || type == VehicleType.HELICOPTER || type == VehicleType.AIRPLANE || type == VehicleType.AIRSHIP) {
                  return;
               }

               this.fcp$climbing = true;
               this.fcp$shownY = self.yo;
            }

            double target = self.getY() + (!Double.isNaN(rest) && !(rest > -0.15) ? rest : 0.0);
            double yaw = Math.toRadians(self.getYRot());
            double along = -(self.getX() - self.xo) * Math.sin(yaw) + (self.getZ() - self.zo) * Math.cos(yaw);
            this.fcp$shownY = this.fcp$shownY + along * Math.tan(Math.toRadians(-self.getXRot()));
            this.fcp$shownY = this.fcp$shownY + (target - this.fcp$shownY) * 0.1;
            double lowest = self.getY() + mid - 0.2;
            if (this.fcp$shownY < lowest) {
               this.fcp$shownY = this.fcp$shownY + (lowest - this.fcp$shownY) * 0.4;
            }

            double shift = Mth.clamp(this.fcp$shownY - self.getY(), -2.0, 0.0);
            this.fcp$shownY = self.getY() + shift;
            this.fcp$stepShift = (float)shift;
            if (target == self.getY() && shift > -0.01) {
               this.fcp$climbing = false;
               this.fcp$stepShift = 0.0F;
            }
         }
      }
   }

   @Override
   public RigidTerrainRest.RestMemo fcp$restMemo() {
      return this.fcp$restMemo;
   }

   @Override
   public void fcp$setRestHeight(double height, double midHeight) {
      this.fcp$restHeight = height;
      this.fcp$midHeight = midHeight;
   }

   @Inject(method = "updateOBB", at = @At("RETURN"), remap = false)
   private void fcp$collisionKeepsRealPosition(CallbackInfo ci) {
      if (this.fcp$stepShift != 0.0F) {
         OBB collision = ((VehicleEntity)this).getCollisionOBB();
         if (collision != null) {
            collision.center.y = collision.center.y - this.fcp$stepShift;
         }
      }
   }

   @Inject(method = "terrainCompact", at = @At("HEAD"), cancellable = true, remap = false)
   private void fcp$settleOnGear(List<Vec3> positions, CallbackInfo ci) {
      if (GroundContact.settle((VehicleEntity)this)) {
         ci.cancel();
      }
   }

   @Override
   public float fcp$groundOffset(float partialTick) {
      return Mth.lerp(partialTick, this.fcp$groundShiftO, this.fcp$groundShift) + Mth.lerp(partialTick, this.fcp$stepShiftO, this.fcp$stepShift);
   }
}

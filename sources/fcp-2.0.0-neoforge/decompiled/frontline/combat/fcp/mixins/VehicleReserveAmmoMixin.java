package frontline.combat.fcp.mixins;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import frontline.combat.fcp.entity.vehicle.VehicleInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleEntity.class, remap = false)
public abstract class VehicleReserveAmmoMixin {
   @Inject(method = "updateBackupAmmoCount", at = @At("HEAD"), cancellable = true)
   private void fcp$publishHoldReserve(CallbackInfo ci) {
      if (this instanceof VehicleInventory) {
         VehicleEntity self = (VehicleEntity)this;

         for (int seat = 0; seat < self.getMaxPassengers(); seat++) {
            GunData data = self.getGunData(seat);
            if (data != null) {
               data.cachedBackupAmmo = -1;
               int count = data.countBackupAmmo(self.getAmmoSupplier());
               if (data.backupAmmoCount.get() != count) {
                  self.modifyGunData(seat, d -> d.backupAmmoCount.set(count));
               }
            }
         }

         ci.cancel();
      }
   }
}

package frontline.combat.fcp.entity.vehicle;

import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

public abstract class CamoEmplacementEntity extends CamoVehicleBase {
   private int reservedAmmo = 0;
   private int reloadTicks = 0;
   private Player cachedGunner;
   @Nullable
   private IItemHandler gunnerHandler;

   public CamoEmplacementEntity(EntityType<? extends VehicleEntity> type, Level world) {
      super(type, world);
   }

   public Player fcp$gunner() {
      return this.gunner();
   }

   @Nullable
   @Override
   public IItemHandler fcp$itemHandler() {
      if (this.usesInventoryReload()) {
         Player player = this.gunner();
         if (player != null) {
            if (player != this.cachedGunner || this.gunnerHandler == null) {
               this.cachedGunner = player;
               this.gunnerHandler = new InvWrapper(player.getInventory());
            }

            return this.gunnerHandler;
         }

         this.cachedGunner = null;
         this.gunnerHandler = null;
      }

      return super.fcp$itemHandler();
   }

   protected Player gunner() {
      if (this.getNthEntity(this.getTurretControllerIndex()) instanceof Player p) {
         return p;
      } else if (this.getFirstPassenger() instanceof Player p) {
         return p;
      } else {
         for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof Player p) {
               return p;
            }
         }

         return null;
      }
   }

   protected boolean usesInventoryReload() {
      return true;
   }

   protected boolean isMagazineFed(GunData data) {
      return this.usesInventoryReload() && data != null && !data.useBackpackAmmo() && (Integer)data.get(GunProp.MAGAZINE) > 1;
   }

   protected void tickEmplacementReload(int seatIndex) {
      if (!this.level().isClientSide()) {
         GunData gunData = this.getGunData(seatIndex);
         if (this.isMagazineFed(gunData)) {
            Player player = this.gunner();
            if (this.reloadTicks > 0) {
               if (player == null) {
                  this.refundReservedAmmo(seatIndex);
                  this.cancelReload(seatIndex);
               } else {
                  this.reloadTicks--;
                  int remaining = this.reloadTicks;
                  this.modifyGunData(seatIndex, d -> d.reload.setTime(remaining));
                  if (remaining <= 0) {
                     this.finishReload(seatIndex);
                  }
               }
            } else if (player != null) {
               if (!gunData.reloading()) {
                  if (gunData.ammo.get() <= 0) {
                     this.beginReload(seatIndex, gunData, player);
                  }
               }
            }
         }
      }
   }

   private void beginReload(int seatIndex, GunData gunData, Player player) {
      int needed = (Integer)gunData.get(GunProp.MAGAZINE) - gunData.ammo.get();
      if (needed > 0) {
         boolean creativeBox = InventoryTool.hasCreativeAmmoBox(player);
         int carried = gunData.countBackupAmmoItem(player);
         boolean unlimited = creativeBox || player.isCreative() && carried > 0;
         if (unlimited || carried > 0) {
            int toReserve = unlimited ? needed : Math.min(needed, gunData.countBackupAmmo(player));
            if (toReserve > 0) {
               if (unlimited) {
                  this.reservedAmmo = toReserve;
               } else {
                  int available = gunData.countBackupAmmo(player);
                  this.modifyGunData(seatIndex, d -> d.consumeBackupAmmo(player, toReserve));
                  int remaining = gunData.countBackupAmmo(player);
                  int actuallyTaken = Math.max(0, available - remaining);
                  if (actuallyTaken <= 0) {
                     this.reservedAmmo = 0;
                     return;
                  }

                  this.reservedAmmo = actuallyTaken;
               }

               this.reloadTicks = Math.max(20, (Integer)gunData.get(GunProp.EMPTY_RELOAD_TIME));
               int total = this.reloadTicks;
               this.modifyGunData(seatIndex, d -> {
                  d.reload.setState(ReloadState.EMPTY_RELOADING);
                  d.reload.setTime(total);
               });
            }
         }
      }
   }

   private void finishReload(int seatIndex) {
      int loaded = this.reservedAmmo;
      this.reservedAmmo = 0;
      this.reloadTicks = 0;
      this.modifyGunData(seatIndex, d -> {
         d.ammo.set(d.ammo.get() + loaded);
         d.reload.setTime(0);
         d.reload.setState(ReloadState.NOT_RELOADING);
      });
   }

   private void refundReservedAmmo(int seatIndex) {
      if (this.reservedAmmo > 0) {
         GunData gunData = this.getGunData(seatIndex);
         Player player = this.gunner();
         if (gunData != null && player != null) {
            int refund = this.reservedAmmo;
            gunData.selectedAmmoConsumer().withdraw(player, refund);
         }

         this.reservedAmmo = 0;
      }
   }

   private void cancelReload(int seatIndex) {
      this.reloadTicks = 0;
      this.modifyGunData(seatIndex, d -> {
         d.reload.setTime(0);
         d.reload.setState(ReloadState.NOT_RELOADING);
      });
   }

   public void requestManualReload(Player player) {
      if (!this.level().isClientSide()) {
         if (this.gunner() == player) {
            if (this.reloadTicks <= 0) {
               GunData gunData = this.getGunData(0);
               if (this.isMagazineFed(gunData)) {
                  if (!gunData.reloading()) {
                     if (gunData.ammo.get() < (Integer)gunData.get(GunProp.MAGAZINE)) {
                        this.beginReload(0, gunData, player);
                     }
                  }
               }
            }
         }
      }
   }

   public boolean isReloading() {
      return this.reloadTicks > 0;
   }
}

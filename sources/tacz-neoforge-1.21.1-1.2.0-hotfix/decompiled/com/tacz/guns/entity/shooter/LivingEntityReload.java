package com.tacz.guns.entity.shooter;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.event.common.GunFinishReloadEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.network.NetworkHandler;
import com.tacz.guns.network.message.event.ServerMessageGunFinishReload;
import com.tacz.guns.network.message.event.ServerMessageGunReload;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;

public class LivingEntityReload {
   private final LivingEntity shooter;
   private final ShooterDataHolder data;
   private final LivingEntityDrawGun draw;
   private final LivingEntityShoot shoot;

   public LivingEntityReload(LivingEntity shooter, ShooterDataHolder data, LivingEntityDrawGun draw, LivingEntityShoot shoot) {
      this.shooter = shooter;
      this.data = data;
      this.draw = draw;
      this.shoot = shoot;
   }

   public void reload() {
      if (this.data.currentGunItem != null) {
         ItemStack currentGunItem = this.data.currentGunItem.get();
         if (currentGunItem.getItem() instanceof AbstractGunItem gunItem) {
            ResourceLocation gunId = gunItem.getGunId(currentGunItem);
            TimelessAPI.getCommonGunIndex(gunId)
               .ifPresent(
                  gunIndex -> {
                     if (!gunItem.useInventoryAmmo(currentGunItem)) {
                        if (!this.data.reloadStateType.isReloading()) {
                           if (this.shoot.getShootCoolDown() == 0L) {
                              if (this.draw.getDrawCoolDown() == 0L) {
                                 if (!this.data.isBolting) {
                                    IGunOperator gunOperator = IGunOperator.fromLivingEntity(this.shooter);
                                    if (!gunOperator.needCheckAmmo() || gunItem.canReload(this.shooter, currentGunItem)) {
                                       if (!((GunReloadEvent)NeoForge.EVENT_BUS.post(new GunReloadEvent(this.shooter, currentGunItem, LogicalSide.SERVER)))
                                          .isCanceled()) {
                                          NetworkHandler.sendToTrackingEntity(new ServerMessageGunReload(this.shooter.getId(), currentGunItem), this.shooter);
                                          Bolt boltType = gunIndex.getGunData().getBolt();
                                          int ammoCount = gunItem.getCurrentAmmoCount(currentGunItem)
                                             + (gunItem.hasBulletInBarrel(currentGunItem) && boltType != Bolt.OPEN_BOLT ? 1 : 0);
                                          if (ammoCount <= 0) {
                                             this.data.reloadStateType = ReloadState.StateType.EMPTY_RELOAD_FEEDING;
                                          } else {
                                             this.data.reloadStateType = ReloadState.StateType.TACTICAL_RELOAD_FEEDING;
                                          }

                                          this.data.reloadTimestamp = GunTime.nowMillis();
                                          if (!gunItem.startReload(this.data, currentGunItem, this.shooter)) {
                                             this.data.reloadStateType = ReloadState.StateType.NOT_RELOADING;
                                             this.data.reloadTimestamp = -1L;
                                          } else if (gunIndex.getGunData().isForceAimExitOnReload()) {
                                             gunOperator.aim(false);
                                          }
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               );
         }
      }
   }

   public void cancelReload() {
      if (this.data.currentGunItem != null) {
         ItemStack currentGunItem = this.data.currentGunItem.get();
         if (currentGunItem.getItem() instanceof AbstractGunItem gunItem) {
            if (this.data.reloadStateType.isReloading()) {
               gunItem.interruptReload(this.data, currentGunItem, this.shooter);
            }
         }
      }
   }

   public ReloadState tickReloadState() {
      ReloadState result = new ReloadState();
      if (this.data.reloadTimestamp == -1L) {
         return result;
      }

      ItemStack currentGunItem = this.data.currentGunItem == null ? ItemStack.EMPTY : this.data.currentGunItem.get();
      boolean finishedReload = false;
      if (currentGunItem != null
         && currentGunItem.getItem() instanceof AbstractGunItem abstractGunItem
         && TimelessAPI.getCommonGunIndex(abstractGunItem.getGunId(currentGunItem)).isPresent()) {
         result = abstractGunItem.tickReload(this.data, currentGunItem, this.shooter);
         finishedReload = this.data.reloadTimestamp != -1L
            && this.data.reloadStateType.isReloading()
            && !result.getStateType().isReloading()
            && !currentGunItem.isEmpty();
      }

      this.data.reloadStateType = result.getStateType();
      if (!result.getStateType().isReloading()) {
         this.data.reloadTimestamp = -1L;
      }

      if (finishedReload) {
         NeoForge.EVENT_BUS.post(new GunFinishReloadEvent(this.shooter, currentGunItem, LogicalSide.SERVER));
         NetworkHandler.sendToTrackingEntityAndSelf(this.shooter, new ServerMessageGunFinishReload(this.shooter.getId(), currentGunItem));
      }

      return result;
   }
}

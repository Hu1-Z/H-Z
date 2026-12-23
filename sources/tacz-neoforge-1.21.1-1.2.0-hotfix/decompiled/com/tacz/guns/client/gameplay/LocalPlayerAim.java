package com.tacz.guns.client.gameplay;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.network.message.ClientMessagePlayerAim;
import com.tacz.guns.resource.modifier.custom.AdsModifier;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class LocalPlayerAim {
   private final LocalPlayerDataHolder data;
   private final LocalPlayer player;

   public LocalPlayerAim(LocalPlayerDataHolder data, LocalPlayer player) {
      this.data = data;
      this.player = player;
   }

   public void aim(boolean isAim) {
      ItemStack mainHandItem = this.player.getMainHandItem();
      if (mainHandItem.getItem() instanceof IGun iGun) {
         ResourceLocation gunId = iGun.getGunId(mainHandItem);
         TimelessAPI.getClientGunIndex(gunId).ifPresent(gunIndex -> {
            if (isAim && this.shouldBlockAim(gunIndex.getGunData())) {
               if (this.data.clientIsAiming) {
                  this.data.clientIsAiming = false;
                  PacketDistributor.sendToServer(new ClientMessagePlayerAim(false), new CustomPacketPayload[0]);
               }
            } else {
               this.data.clientIsAiming = isAim;
               PacketDistributor.sendToServer(new ClientMessagePlayerAim(isAim), new CustomPacketPayload[0]);
            }
         });
      }
   }

   public float getClientAimingProgress(float partialTicks) {
      return Mth.lerp(partialTicks, LocalPlayerDataHolder.oldAimingProgress, this.data.clientAimingProgress);
   }

   public boolean isAim() {
      return this.data.clientIsAiming;
   }

   public void tickAimingProgress() {
      ItemStack mainHandItem = this.player.getMainHandItem();
      if (mainHandItem.getItem() instanceof IGun iGun) {
         if (GunTime.nowMillis() - this.data.clientDrawTimestamp < 0L) {
            this.data.clientIsAiming = false;
         }

         ResourceLocation gunId = iGun.getGunId(mainHandItem);
         TimelessAPI.getCommonGunIndex(gunId).ifPresentOrElse(index -> {
            if (this.shouldBlockAim(index.getGunData())) {
               this.data.clientIsAiming = false;
            }

            float alphaProgress = this.getAlphaProgress(index.getGunData());
            this.aimProgressCalculate(alphaProgress);
         }, () -> {
            this.data.clientAimingProgress = 0.0F;
            LocalPlayerDataHolder.oldAimingProgress = 0.0F;
         });
      } else {
         this.data.clientAimingProgress = 0.0F;
         LocalPlayerDataHolder.oldAimingProgress = 0.0F;
      }
   }

   private void aimProgressCalculate(float alphaProgress) {
      LocalPlayerDataHolder.oldAimingProgress = this.data.clientAimingProgress;
      if (this.data.clientIsAiming) {
         this.data.clientAimingProgress += alphaProgress;
         if (this.data.clientAimingProgress > 1.0F) {
            this.data.clientAimingProgress = 1.0F;
         }
      } else {
         this.data.clientAimingProgress -= alphaProgress;
         if (this.data.clientAimingProgress < 0.0F) {
            this.data.clientAimingProgress = 0.0F;
         }
      }

      this.data.clientAimingTimestamp = GunTime.nowMillis();
   }

   private boolean shouldBlockAim(GunData gunData) {
      IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
      boolean isReloading = operator.getSynReloadState().getStateType().isReloading();
      boolean isReloadStarting = this.data.clientReloadStarting;
      boolean isBolting = this.data.isBolting || operator.getSynIsBolting();
      return this.data.isTimedStateLocked()
         || gunData.isForceAimExitOnReload() && (isReloading || isReloadStarting)
         || gunData.isForceAimExitOnBolt() && isBolting;
   }

   private float getAlphaProgress(GunData gunData) {
      float aimTime = gunData.getAimTime();
      IGunOperator operator = IGunOperator.fromLivingEntity(this.player);
      if (operator.getCacheProperty() != null) {
         aimTime = operator.getCacheProperty().<Float>getCache(AdsModifier.ID);
      }

      aimTime = Math.max(0.0F, aimTime);
      return (float)(GunTime.nowMillis() - this.data.clientAimingTimestamp + 1L) / (aimTime * 1000.0F);
   }
}

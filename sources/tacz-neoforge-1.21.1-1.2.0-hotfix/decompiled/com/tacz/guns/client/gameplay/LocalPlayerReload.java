package com.tacz.guns.client.gameplay;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.animation.statemachine.LuaAnimationStateMachine;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.AbstractGunItem;
import com.tacz.guns.client.animation.statemachine.GunAnimationStateContext;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.client.sound.SoundPlayManager;
import com.tacz.guns.network.message.ClientMessagePlayerCancelReload;
import com.tacz.guns.network.message.ClientMessagePlayerReloadGun;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.time.GunTime;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public class LocalPlayerReload {
   private final LocalPlayerDataHolder data;
   private final LocalPlayer player;

   public LocalPlayerReload(LocalPlayerDataHolder data, LocalPlayer player) {
      this.data = data;
      this.player = player;
   }

   public void cancelReload() {
      ItemStack mainHandItem = this.player.getMainHandItem();
      if (mainHandItem.getItem() instanceof AbstractGunItem) {
         TimelessAPI.getGunDisplay(mainHandItem).ifPresent(display -> {
            IGunOperator gunOperator = IGunOperator.fromLivingEntity(this.player);
            ReloadState reloadState = gunOperator.getSynReloadState();
            if (reloadState.getStateType().isReloading()) {
               PacketDistributor.sendToServer(ClientMessagePlayerCancelReload.INSTANCE, new CustomPacketPayload[0]);
               this.cancelReload(display);
            }
         });
      }
   }

   public void reload() {
      ItemStack mainHandItem = this.player.getMainHandItem();
      if (mainHandItem.getItem() instanceof AbstractGunItem gunItem) {
         ResourceLocation gunId = gunItem.getGunId(mainHandItem);
         GunData gunData = TimelessAPI.getClientGunIndex(gunId).map(ClientGunIndex::getGunData).orElse(null);
         if (gunData != null) {
            TimelessAPI.getGunDisplay(mainHandItem)
               .ifPresent(
                  display -> {
                     if (!gunItem.useInventoryAmmo(mainHandItem)) {
                        if (!this.data.clientStateLock && !this.data.isCharging) {
                           if (!GunTime.isWithin(this.data.clientShootTimestamp, 100L)) {
                              boolean canReload = gunItem.canReload(this.player, mainHandItem);
                              if (!IGunOperator.fromLivingEntity(this.player).needCheckAmmo() || canReload) {
                                 this.data.lockState(operator -> operator.getSynReloadState().getStateType().isReloading());
                                 this.data.clientReloadStarting = true;
                                 this.data.chargeProgress = 0.0F;
                                 if (((GunReloadEvent)NeoForge.EVENT_BUS
                                       .post(new GunReloadEvent(this.player, this.player.getMainHandItem(), LogicalSide.CLIENT)))
                                    .isCanceled()) {
                                    this.data.clientReloadStarting = false;
                                 } else {
                                    PacketDistributor.sendToServer(ClientMessagePlayerReloadGun.INSTANCE, new CustomPacketPayload[0]);
                                    if (gunData.isForceAimExitOnReload()) {
                                       IClientPlayerGunOperator.fromLocalPlayer(this.player).aim(false);
                                    }

                                    this.doReload(gunItem, display, gunData, mainHandItem);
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

   private void doReload(IGun iGun, GunDisplayInstance display, GunData gunData, ItemStack mainHandItem) {
      LuaAnimationStateMachine<GunAnimationStateContext> animationStateMachine = display.getAnimationStateMachine();
      if (animationStateMachine != null) {
         Bolt boltType = gunData.getBolt();
         boolean noAmmo;
         if (boltType == Bolt.OPEN_BOLT) {
            noAmmo = iGun.getCurrentAmmoCount(mainHandItem) <= 0;
         } else {
            noAmmo = !iGun.hasBulletInBarrel(mainHandItem);
         }

         SoundPlayManager.stopPlayGunSound();
         SoundPlayManager.playReloadSound(this.player, display, noAmmo);
         animationStateMachine.trigger("reload");
      }
   }

   private void cancelReload(GunDisplayInstance display) {
      LuaAnimationStateMachine<GunAnimationStateContext> animationStateMachine = display.getAnimationStateMachine();
      if (animationStateMachine != null) {
         animationStateMachine.trigger("cancel_reload");
      }
   }
}

package com.tacz.guns.client.gameplay;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.sync.SyncConfig;
import com.tacz.guns.network.message.ClientMessagePlayerCrawl;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

public class LocalPlayerCrawl {
   private static final int COOLDOWN_TICKS = 10;
   private final LocalPlayer player;
   private boolean isCrawling = false;
   private int crawCooldownTicks = 0;

   public LocalPlayerCrawl(LocalPlayer player) {
      this.player = player;
   }

   public void crawl(boolean isCrawl) {
      if (!isCrawl) {
         this.setCrawling(false);
      } else {
         ItemStack mainHandItem = this.player.getMainHandItem();
         if (!this.isCrawling && this.crawCooldownTicks <= 0 && this.canCrawl()) {
            if (!(mainHandItem.getItem() instanceof IGun gun && TimelessAPI.getClientGunIndex(gun.getGunId(mainHandItem)).isEmpty())) {
               this.setCrawling(true);
               this.crawCooldownTicks = 10;
            }
         }
      }
   }

   public void tickCrawl() {
      if (this.crawCooldownTicks > 0) {
         this.crawCooldownTicks--;
      }

      if (this.isCrawling) {
         boolean poseChanged = this.player.getForcedPose() != Pose.SWIMMING;
         if (poseChanged || !this.canCrawl()) {
            this.setCrawling(false);
         }
      }
   }

   public boolean isCrawling() {
      return this.isCrawling;
   }

   private boolean canCrawl() {
      if (!(Boolean)SyncConfig.ENABLE_CRAWL.get()) {
         return false;
      } else {
         boolean invalidState = !this.player.isAlive() || this.player.isSpectator() || this.player.isPassenger();
         boolean invalidMovement = this.player.jumping || this.player.isSwimming() || !this.player.onGround();
         boolean incompatiblePose = this.player.isSleeping() || this.player.isFallFlying() || this.player.isAutoSpinAttack();
         if (!invalidState && !invalidMovement && !incompatiblePose) {
            ItemStack mainHandItem = this.player.getMainHandItem();
            return !(mainHandItem.getItem() instanceof IGun gun)
               ? (Boolean)SyncConfig.ENABLE_CRAWL_WITHOUT_GUN.get()
               : gun.isCanCrawl(mainHandItem) && TimelessAPI.getCommonGunIndex(gun.getGunId(mainHandItem)).isPresent();
         } else {
            return false;
         }
      }
   }

   private void setCrawling(boolean crawling) {
      if (this.isCrawling != crawling) {
         this.isCrawling = crawling;
         if (crawling || this.player.getForcedPose() == Pose.SWIMMING) {
            this.player.setForcedPose(crawling ? Pose.SWIMMING : null);
         }

         PacketDistributor.sendToServer(new ClientMessagePlayerCrawl(crawling), new CustomPacketPayload[0]);
      }
   }
}

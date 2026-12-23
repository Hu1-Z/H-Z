package com.tacz.guns.entity.shooter;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.config.sync.SyncConfig;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class LivingEntityCrawl {
   private final LivingEntity shooter;
   private final ShooterDataHolder data;

   public LivingEntityCrawl(LivingEntity shooter, ShooterDataHolder data) {
      this.shooter = shooter;
      this.data = data;
   }

   public void crawl(boolean isCrawl) {
      this.setCrawling(isCrawl && this.canCrawl());
   }

   public void tickCrawling() {
      if (this.data.isCrawling) {
         boolean poseChanged = this.shooter instanceof Player player && player.getForcedPose() != Pose.SWIMMING;
         if (poseChanged || !this.canCrawl()) {
            this.setCrawling(false);
         }
      }
   }

   private boolean canCrawl() {
      if (!(Boolean)SyncConfig.ENABLE_CRAWL.get()) {
         return false;
      } else {
         boolean invalidState = !this.shooter.isAlive() || this.shooter.isSpectator() || this.shooter.isPassenger();
         boolean invalidMovement = this.shooter.jumping || this.shooter.isSwimming() || !this.shooter.onGround();
         boolean incompatiblePose = this.shooter.isSleeping() || this.shooter.isFallFlying() || this.shooter.isAutoSpinAttack();
         if (!invalidState && !invalidMovement && !incompatiblePose) {
            ItemStack gunItem = this.shooter instanceof Player
               ? this.shooter.getMainHandItem()
               : (this.data.currentGunItem == null ? ItemStack.EMPTY : this.data.currentGunItem.get());
            return gunItem.getItem() instanceof IGun gun
               ? gun.isCanCrawl(gunItem) && TimelessAPI.getCommonGunIndex(gun.getGunId(gunItem)).isPresent()
               : this.shooter instanceof Player && (Boolean)SyncConfig.ENABLE_CRAWL_WITHOUT_GUN.get();
         } else {
            return false;
         }
      }
   }

   private void setCrawling(boolean crawling) {
      if (this.data.isCrawling != crawling) {
         this.data.isCrawling = crawling;
         if (this.shooter instanceof Player player) {
            if (crawling || player.getForcedPose() == Pose.SWIMMING) {
               player.setForcedPose(crawling ? Pose.SWIMMING : null);
            }
         } else {
            this.shooter.setPose(crawling ? Pose.SWIMMING : Pose.STANDING);
         }
      }
   }
}

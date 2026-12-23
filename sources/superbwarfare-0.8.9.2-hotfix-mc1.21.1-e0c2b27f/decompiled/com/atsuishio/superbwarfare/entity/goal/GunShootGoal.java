package com.atsuishio.superbwarfare.entity.goal;

import com.atsuishio.superbwarfare.data.gun.FireMode;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.mob_guns.MobGunData;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.tools.MillisTimer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;

public class GunShootGoal<T extends Mob> extends Goal {
   private final T mob;
   private final MobGunData data;
   private int aimTime = 0;
   private final MillisTimer shootTimer = new MillisTimer();

   public GunShootGoal(T mob, MobGunData data) {
      this.mob = mob;
      this.data = data;
   }

   public boolean canUse() {
      return this.mob.getTarget() != null
         && this.mob.getWeaponItem().getItem() instanceof GunItem
         && this.data.getGunData() != null
         && (this.data.getGunData().countBackupAmmo(this.mob) > 0 || this.data.getGunData().hasEnoughAmmoToShoot(this.mob));
   }

   public boolean canContinueToUse() {
      return (this.canUse() || !this.mob.getNavigation().isDone())
         && this.mob.getWeaponItem().getItem() instanceof GunItem
         && this.data.getGunData() != null
         && (this.data.getGunData().countBackupAmmo(this.mob) > 0 || this.data.getGunData().hasEnoughAmmoToShoot(this.mob));
   }

   public void start() {
      super.start();
      this.mob.setAggressive(true);
   }

   public void stop() {
      super.stop();
      this.mob.setAggressive(false);
      this.mob.stopUsingItem();
   }

   public boolean requiresUpdateEveryTick() {
      return true;
   }

   public void tick() {
      LivingEntity target = this.mob.getTarget();
      if (target != null) {
         double distance = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
         boolean canSeeTarget = this.mob.getSensing().hasLineOfSight(target);
         if (canSeeTarget) {
            this.aimTime = Math.min(this.data.aimTime(), this.aimTime + 1);
         } else if (this.data.clearAimTimeWhenLostSight()) {
            this.aimTime = 0;
         } else {
            this.aimTime--;
         }

         this.mob.lookAt(target, 30.0F, 30.0F);
         if (distance > this.data.shootDistance()) {
            this.mob.getNavigation().moveTo(target, 1.0);
         } else {
            this.mob.getNavigation().stop();
         }

         GunData gunData = GunData.from(this.mob.getWeaponItem());
         gunData.tick(this.mob, true);
         if (gunData.shouldStartReloading(this.mob)) {
            gunData.startReload();
         }

         if (gunData.shouldStartBolt()) {
            gunData.startBolt();
         }

         if (gunData.canShoot(this.mob) && this.aimTime >= this.data.aimTime()) {
            double rps = gunData.get(GunProp.RPM).intValue() / 60.0;
            long cooldown = Math.round(1000.0 / rps);
            FireMode fireMode = gunData.selectedFireModeInfo().mode;
            if (fireMode == FireMode.SEMI || fireMode == FireMode.BURST && gunData.burstAmount.get() == 0) {
               cooldown += this.data.semiFireInterval();
            }

            if (!this.shootTimer.started()) {
               this.shootTimer.start();
               this.shootTimer.setProgress(cooldown + 1L);
            }

            if (this.shootTimer.getProgress() >= cooldown) {
               long newProgress = this.shootTimer.getProgress();

               do {
                  gunData.shoot(this.mob, this.data.spread(), this.data.zoom(), target.getUUID());
                  newProgress -= cooldown;
               } while (newProgress - cooldown > 0L);

               this.shootTimer.setProgress(newProgress);
            }
         } else {
            this.shootTimer.stop();
         }
      }
   }
}

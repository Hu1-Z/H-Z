package com.tacz.guns.client.gameplay;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.entity.ReloadState;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.util.time.GunTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class LocalPlayerDataHolder {
   public static final ScheduledExecutorService SCHEDULED_EXECUTOR_SERVICE = Executors.newScheduledThreadPool(2);
   private final Set<ScheduledFuture<?>> shootFutures = ConcurrentHashMap.newKeySet();
   private static final long AMMO_COUNT_CACHE_MILLIS = 50L;
   private static final long STATE_LOCK_TIMEOUT_MILLIS = 250L;
   private static final Predicate<IGunOperator> TIMED_LOCKED_CONDITION = operator -> false;
   public boolean autoReloadSuppressed = false;
   private ItemStack cachedAmmoGun;
   private long cachedAmmoTimestamp = -1L;
   private long cachedAmmoEpoch = -1L;
   private int cachedAmmoCount;
   public long clientBaseTimestamp = -1L;
   public static float oldAimingProgress = 0.0F;
   public static long clientClickButtonTimestamp = -1L;
   private final LocalPlayer player;
   public volatile long clientShootTimestamp = -1L;
   public volatile long clientLastShootTimestamp = -1L;
   public volatile boolean isShootRecorded = true;
   public float chargeProgress = 0.0F;
   public boolean isCharging = false;
   public volatile boolean clientStateLock = false;
   public volatile boolean clientReloadStarting = false;
   public boolean isBolting = false;
   public float clientAimingProgress = 0.0F;
   public long clientAimingTimestamp = -1L;
   public boolean clientIsAiming = false;
   public long clientDrawTimestamp = -1L;
   @Nullable
   public ScheduledFuture<?> drawFuture = null;
   @Nullable
   public Predicate<IGunOperator> lockedCondition = null;
   public long lockTimestamp = -1L;

   public LocalPlayerDataHolder(LocalPlayer player) {
      this.player = player;
   }

   public int getCachedAmmoCount(ItemStack gun, IGun iGun) {
      long epoch = GunTime.epoch();
      long now = GunTime.nowMillis();
      long elapsed = now - this.cachedAmmoTimestamp;
      if (gun != this.cachedAmmoGun || epoch != this.cachedAmmoEpoch || this.cachedAmmoTimestamp < 0L || elapsed < 0L || elapsed >= 50L) {
         this.cachedAmmoCount = ClientAmmoCount.get(this.player, gun, iGun);
         this.cachedAmmoGun = gun;
         this.cachedAmmoTimestamp = now;
         this.cachedAmmoEpoch = epoch;
      }

      return this.cachedAmmoCount;
   }

   public void resetAmmoCountCache() {
      this.cachedAmmoGun = null;
      this.cachedAmmoTimestamp = -1L;
      this.cachedAmmoEpoch = -1L;
      this.cachedAmmoCount = 0;
   }

   public void lockState(@Nullable Predicate<IGunOperator> lockedCondition) {
      this.clientStateLock = true;
      this.lockTimestamp = GunTime.nowMillis();
      this.lockedCondition = lockedCondition;
   }

   public void lockState() {
      this.lockState(TIMED_LOCKED_CONDITION);
   }

   public boolean isTimedStateLocked() {
      return this.clientStateLock && this.lockedCondition == TIMED_LOCKED_CONDITION;
   }

   public void tickStateLock() {
      IGunOperator gunOperator = IGunOperator.fromLivingEntity(this.player);
      ReloadState reloadState = gunOperator.getSynReloadState();
      long lockTime = GunTime.nowMillis() - this.lockTimestamp;
      if (lockTime < 0L || lockTime >= 250L || this.lockedCondition == null || this.lockedCondition.test(gunOperator)) {
         this.lockedCondition = null;
         if (reloadState.getStateType().isReloading()) {
            this.clientReloadStarting = true;
         } else {
            long shootCoolDown = gunOperator.getSynShootCoolDown();
            if (shootCoolDown <= 0L) {
               if (gunOperator.getSynDrawCoolDown() <= 0L) {
                  if (!gunOperator.getSynIsBolting()) {
                     if (gunOperator.getSynMeleeCoolDown() <= 0L) {
                        this.clientStateLock = false;
                        this.clientReloadStarting = false;
                     }
                  }
               }
            }
         }
      }
   }

   public void registerShootFuture(ScheduledFuture<?> future) {
      this.shootFutures.add(future);
   }

   public boolean hasPendingShoot() {
      this.shootFutures.removeIf(Future::isDone);
      return !this.shootFutures.isEmpty();
   }

   public void unregisterShootFuture(ScheduledFuture<?> future) {
      this.shootFutures.remove(future);
   }

   public void cancelShootFutures() {
      this.shootFutures.forEach(future -> future.cancel(false));
      this.shootFutures.clear();
   }

   public void reset() {
      this.cancelShootFutures();
      this.resetAmmoCountCache();
      this.lockedCondition = null;
      this.lockTimestamp = -1L;
      this.autoReloadSuppressed = false;
      this.isShootRecorded = true;
      this.clientShootTimestamp = -1L;
      this.chargeProgress = 0.0F;
      this.isCharging = false;
      this.clientIsAiming = false;
      this.clientAimingProgress = 0.0F;
      oldAimingProgress = 0.0F;
      this.isBolting = false;
      this.clientReloadStarting = false;
      this.clientStateLock = false;
   }
}

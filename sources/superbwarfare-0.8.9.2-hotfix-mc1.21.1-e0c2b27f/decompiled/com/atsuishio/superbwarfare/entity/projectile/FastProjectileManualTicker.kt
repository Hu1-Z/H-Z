package com.atsuishio.superbwarfare.entity.projectile

import com.atsuishio.superbwarfare.config.server.ProjectileConfig
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post

@EventBusSubscriber
public object FastProjectileManualTicker {
   @SubscribeEvent
   public fun onServerTick(event: Post) {
      if (ProjectileConfig.PROJECTILE_CHUNK_LOADING.get() as java.lang.Boolean) {
         if (!FastThrowableProjectile.Companion.manualTickRegistered$superbwarfare().isEmpty()) {
            for (projectile in FastThrowableProjectile.Companion.manualTickRegistered$superbwarfare()) {
               if (projectile.tickCount >= 1 && projectile.forceLoadChunk()) {
                  if (projectile.getY() <= projectile.level().getMaxBuildHeight()) {
                     FastThrowableProjectile.Companion.unregisterForManualTickInternal$superbwarfare(projectile)
                  } else if (!projectile.isRemoved() && !projectile.level().isClientSide) {
                     val current: Int = projectile.tickCount
                     val var6: Int = FastThrowableProjectile.Companion.lastManualTickCount$superbwarfare(projectile.getId())
                     if (current == (var6 ?: current)) {
                        try {
                           projectile.tick()
                        } catch (var7: Exception) {
                        }
                     }

                     if (FastThrowableProjectile.Companion.manualTickRegistered$superbwarfare().contains(projectile)) {
                        FastThrowableProjectile.Companion.setLastManualTickCount$superbwarfare(projectile.getId(), projectile.tickCount)
                     }
                  } else {
                     FastThrowableProjectile.Companion.unregisterForManualTickInternal$superbwarfare(projectile)
                  }
               }
            }
         }
      }
   }
}

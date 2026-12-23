package com.atsuishio.superbwarfare.event

import com.atsuishio.superbwarfare.config.server.SpawnConfig
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.mob_guns.MobGunData
import com.atsuishio.superbwarfare.entity.goal.GunShootGoal
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent

@EventBusSubscriber(modid = "superbwarfare")
public object EntityUseGunEventHandler {
   @SubscribeEvent
   public fun entityJoin(event: EntityJoinLevelEvent) {
      if (!event.loadedFromDisk() && SpawnConfig.SPAWN_MOB_WITH_GUNS.get() as java.lang.Boolean) {
         val entity: Entity = event.getEntity()
         if (entity is Mob) {
            val var10000: MobGunData = MobGunData.from(entity as Mob)
            if (var10000 != null) {
               if (!(var10000.probability() <= 0.0) && !(var10000.probability() < (entity as Mob).level().random.nextDouble())) {
                  val var5: GunData = var10000.getGunData()
                  if (var5 != null) {
                     (entity as Mob).goalSelector.addGoal(var10000.goalWeight(), GunShootGoal(entity as Mob, var10000))
                     if (var10000.backupAmmoCount() > 0) {
                        var5.virtualAmmo.set(var10000.backupAmmoCount())
                     }

                     if (var10000.spawnWithLoadedAmmo()) {
                        GunData.reloadAmmo$default(var5, entity, false, 2, null)
                     }

                     var5.save()
                     (entity as Mob).setItemInHand(InteractionHand.MAIN_HAND, var5.stack)
                  }
               }
            }
         }
      }
   }
}

package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.GunType
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import com.atsuishio.superbwarfare.tools.InventoryTool
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile

public object Subsistence : Perk("subsistence", Perk.Type.FUNCTIONAL) {
   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val sourceEntity: Entity = source.getEntity()
      var var10000: Player = sourceEntity as? Player
      if ((sourceEntity as? Player) == null) {
         if (sourceEntity !is Projectile || (sourceEntity as Projectile).getOwner() !is Player) {
            return
         }

         val var9: Entity = (sourceEntity as Projectile).getOwner()
         var10000 = var9 as Player
      }

      if (DamageTypeTool.isGunDamage(source)) {
         val type: GunType = data.get(GunProp.GUN_TYPE)
         PlayerVariable.Companion.modify(var10000, { it: PlayerVariable ->
            val mag: Int = `$data`.get(GunProp.MAGAZINE).intValue()
            val ammo: Int = `$data`.ammo.get()
            val ammoNeed: Int = RangesKt.coerceAtMost(mag - ammo, Math.min(mag, (int)((float)mag * `$rate`)))
            val flag: Boolean = `$attacker`.isCreative() || InventoryTool.hasCreativeAmmoBox(`$attacker` as Entity)
            var ammoFinal: Int = RangesKt.coerceAtMost(`$data`.countBackupAmmo(`$attacker` as Entity), ammoNeed)
            if (flag) {
               ammoFinal = ammoNeed
            } else {
               `$data`.consumeBackupAmmo(`$attacker` as Entity, ammoFinal)
            }

            `$data`.ammo.set(RangesKt.coerceAtMost(mag, ammo + ammoFinal))
         })
      }
   }
}

package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.capability.player.PlayerVariable
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.InventoryTool
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player

public object CastNoShadows : Perk("cast_no_shadows", Perk.Type.FUNCTIONAL) {
   public override fun onMeleeAttack(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      super.onMeleeAttack(data, instance, target, source)
      val var7: Entity = source.getEntity()
      val var10000: Player = var7 as? Player
      if ((var7 as? Player) != null) {
         val rate: Float = 0.2F + (instance.level - 1) * 0.03F
         var10000.heal(var10000.getMaxHealth() * rate / 2.0F)
         PlayerVariable.Companion.modify(var10000, { it: PlayerVariable ->
            val mag: Int = `$data`.get(GunProp.MAGAZINE).intValue()
            val ammo: Int = `$data`.ammo.get()
            val ammoNeed: Int = RangesKt.coerceAtMost(mag - ammo, RangesKt.coerceAtMost(mag, (int)((float)mag * `$rate`)))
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

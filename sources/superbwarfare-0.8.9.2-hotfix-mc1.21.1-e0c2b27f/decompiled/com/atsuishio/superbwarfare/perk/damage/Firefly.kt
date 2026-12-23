package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.CustomExplosion
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.Projectile

public object Firefly : Perk("firefly", Perk.Type.DAMAGE) {
   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      if (DamageTypeTool.isHeadshotDamage(source)) {
         val sourceEntity: Entity = source.getEntity()
         var var10000: Player = sourceEntity as? Player
         if ((sourceEntity as? Player) == null) {
            if (sourceEntity !is Projectile || (sourceEntity as Projectile).getOwner() !is Player) {
               return
            }

            val var7: Entity = (sourceEntity as Projectile).getOwner()
            var10000 = var7 as Player
         }

         CustomExplosion.Builder(target)
            .damage((float)6 + (float)instance.level * 2.0F)
            .radius((float)2 + (float)instance.level * 0.5F)
            .directSource(var10000 as Entity)
            .source(null)
            .keepBlock()
            .fireTime(3 + instance.level / 3)
            .explode()
         }
   }
}

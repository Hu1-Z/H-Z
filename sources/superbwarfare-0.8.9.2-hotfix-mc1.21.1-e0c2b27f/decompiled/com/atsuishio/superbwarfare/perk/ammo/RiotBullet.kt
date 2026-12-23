package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.core.Holder
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.monster.Vex

public object RiotBullet : AmmoPerk {
   init {
      var var10001: AmmoPerk.Builder = AmmoPerk.Builder("riot_bullet", Perk.Type.AMMO)
         .bypassArmorRate(-0.3)
         .damageRate(0.9)
         .speedRate(0.8)
         .slug()
         .rgb(70, 35, 230)
         var var10002: Holder = MobEffects.MOVEMENT_SLOWDOWN
      var10001 = var10001.mobEffect(var10002)
      var10002 = MobEffects.WEAKNESS
      super(var10001.mobEffect(var10002))
   }

   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      return if (!target.getType().is(EntityTypeTags.RAIDERS) && target !is Vex)
         super.getModifiedDamage(damage, data, instance, target, source)
         else
         damage * (1 + 0.5F * instance.level)
      }

   public override fun getEffectAmplifier(instance: PerkInstance): Int {
      return instance.level / 4
   }

   public override fun getEffectDuration(instance: PerkInstance): Int {
      return 20 + instance.level * 10
   }
}

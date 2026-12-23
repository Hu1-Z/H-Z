package com.atsuishio.superbwarfare.perk.functional

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.init.ModDamageTypes
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public object FourthTimesCharm : Perk("fourth_times_charm", Perk.Type.FUNCTIONAL) {
   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "FourthTimesCharmTick")
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("FourthTimesCharmCount") >= 4) {
            var10000.remove("FourthTimesCharmTick")
            var10000.remove("FourthTimesCharmCount")
            val mag: Int = data.get(GunProp.MAGAZINE).intValue()
            if (mag > 0) {
               data.ammo.set(RangesKt.coerceAtMost(mag, data.ammo.get() + 2))
            } else {
               data.virtualAmmo.add(2)
            }
         }
      }
   }

   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      super.onHurtEntity(damage, data, instance, target, source)
      val projectile: Entity = source.getDirectEntity()
      if (projectile is ProjectileEntity) {
         if ((projectile as ProjectileEntity).getBypassArmorRate() >= 1.0F && source.is(ModDamageTypes.GUN_FIRE_HEADSHOT_ABSOLUTE)) {
            this.handleFourthTimesCharm(data, instance)
         } else if (source.is(ModDamageTypes.GUN_FIRE_HEADSHOT)) {
            this.handleFourthTimesCharm(data, instance)
         }
      }
   }

   public fun handleFourthTimesCharm(data: GunData, instance: PerkInstance) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("FourthTimesCharmTick") <= 0) {
            var10000.putInt("FourthTimesCharmTick", 40 + 10 * instance.level)
            var10000.putInt("FourthTimesCharmCount", 1)
         } else {
            val count: Int = var10000.getInt("FourthTimesCharmCount")
            if (count < 4) {
               var10000.putInt("FourthTimesCharmCount", RangesKt.coerceAtMost(4, count + 1))
            }
         }
      }
   }
}

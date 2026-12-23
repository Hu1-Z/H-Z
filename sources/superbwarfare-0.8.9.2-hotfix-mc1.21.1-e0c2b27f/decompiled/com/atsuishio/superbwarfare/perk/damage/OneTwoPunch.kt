package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

public object OneTwoPunch : Perk("one_two_punch", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("OneTwoPunchTime") > 0) {
            modifier.set(
               GunProp.MELEE_DAMAGE,
               modifier.get(GunProp.MELEE_DAMAGE).doubleValue() * (1.5 + 0.75 * (double)((modifier.data as GunData).perk.getLevel(this) - 1))
            )
         }
      }
   }

   public override fun onHit(attacker: LivingEntity, data: GunData, instance: PerkInstance, target: Entity) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.putInt("OneTwoPunchCount", var10000.getInt("OneTwoPunchCount") + 1)
         var10000.putInt("OneTwoPunchCountTime", 2)
         if (var10000.getInt("OneTwoPunchCount")
            >= Math.floor(data.get(GunProp.PROJECTILE_AMOUNT).doubleValue() * ((double)1 - 0.05 * (double)(instance.level - 1)))) {
            var10000.putInt("OneTwoPunchTime", 60)
            var10000.remove("OneTwoPunchCount")
            var10000.remove("OneTwoPunchCountTime")
         }
      }
   }

   public override fun onChangeSlot(data: GunData, instance: PerkInstance, living: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.remove("OneTwoPunchTime")
         var10000.remove("OneTwoPunchCount")
         var10000.remove("OneTwoPunchCountTime")
      }
   }

   public override fun onMeleeAttack(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.remove("OneTwoPunchTime")
         var10000.remove("OneTwoPunchCount")
         var10000.remove("OneTwoPunchCountTime")
      }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "OneTwoPunchTime")
      data.perk.reduceCooldown(this, "OneTwoPunchCountTime")
   }
}

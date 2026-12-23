package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public object HeadSeeker : Perk("head_seeker", Perk.Type.DAMAGE) {
   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 == null) {
         return super.getModifiedDamage(damage, data, instance, target, source)
      } else {
         return if (DamageTypeTool.isHeadshotDamage(source) && var10000.getInt("HeadSeeker") > 0)
            damage * (1.095F + 0.0225F * instance.level)
            else
            super.getModifiedDamage(damage, data, instance, target, source)
         }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "HeadSeeker")
   }

   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (DamageTypeTool.isGunFireDamage(source)) {
            var10000.putInt("HeadSeeker", 11 + instance.level * 2)
         }
      }
   }
}

package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.tools.DamageTypeTool
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public object KillingTally : Perk("killing_tally", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         modifier.set(
            GunProp.DAMAGE,
            modifier.get(GunProp.DAMAGE).doubleValue()
               * ((double)1 + 0.1 * (double)(modifier.data as GunData).perk.getLevel(this) * (double)var10000.getInt("KillingTally"))
         )
      }
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.remove("KillingTally")
      }
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (DamageTypeTool.isGunDamage(source)) {
            var10000.putInt("KillingTally", RangesKt.coerceAtMost(3, var10000.getInt("KillingTally") + 1))
         }
      }
   }

   public override fun onChangeSlot(data: GunData, instance: PerkInstance, living: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.remove("KillingTally")
      }
   }
}

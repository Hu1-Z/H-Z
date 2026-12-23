package com.atsuishio.superbwarfare.perk.damage

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.init.ModTags
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public object FairMeans : Perk("fair_means", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
         if (var10000.getBoolean("FairMeans")) {
            modifier.set(
               GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (1.5 + 0.225 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE))
            )
         } else {
            modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (0.2 + 0.04 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE)))
         }
      }
   }

   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (data.get(GunProp.BYPASSES_ARMOR).doubleValue() > 0.0) {
            if (source.is(ModTags.DamageTypes.PROJECTILE_ABSOLUTE)) {
               var10000.putBoolean("FairMeans", !var10000.getBoolean("FairMeans"))
            }
         } else if (source.is(ModTags.DamageTypes.PROJECTILE)) {
            var10000.putBoolean("FairMeans", !var10000.getBoolean("FairMeans"))
         }
      }
   }
}

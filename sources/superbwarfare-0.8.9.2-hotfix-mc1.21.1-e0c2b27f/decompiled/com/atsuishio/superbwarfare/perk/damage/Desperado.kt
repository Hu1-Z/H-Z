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

public object Desperado : Perk("desperado", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("DesperadoTimePost") > 0) {
            val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
            modifier.set(
               GunProp.RPM, (int)(modifier.get(GunProp.RPM).doubleValue() * (1.285 + 0.015 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE)))
            )
         }
      }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "DesperadoTime")
      data.perk.reduceCooldown(this, "DesperadoTimePost")
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      if (DamageTypeTool.isHeadshotDamage(source)) {
         val var10000: CompoundTag = data.perk.getTag(this)
         if (var10000 != null) {
            var10000.putInt("DesperadoTime", 90 + instance.level * 10)
         }
      }
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("DesperadoTime") > 0) {
            var10000.remove("DesperadoTime")
            var10000.putBoolean("Desperado", true)
         } else {
            var10000.remove("Desperado")
         }
      }
   }

   public override fun postReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getBoolean("Desperado")) {
            var10000.putInt("DesperadoTimePost", 110 + instance.level * 10)
         }
      }
   }
}

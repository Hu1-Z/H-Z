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

public object KillClip : Perk("kill_clip", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("KillClipTime") > 0) {
            modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (1.2 + 0.05 * (double)(modifier.data as GunData).perk.getLevel(this)))
         }
      }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      data.perk.reduceCooldown(this, "KillClipReloadTime")
      data.perk.reduceCooldown(this, "KillClipTime")
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("KillClipReloadTime") > 0) {
            var10000.remove("KillClipReloadTime")
            var10000.putBoolean("KillClip", true)
         } else {
            var10000.remove("KillClip")
         }
      }
   }

   public override fun postReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getBoolean("KillClip")) {
            var10000.putInt("KillClipTime", 90 + 10 * instance.level)
         }
      }
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (DamageTypeTool.isGunDamage(source) && instance.level != 0) {
            var10000.putInt("KillClipReloadTime", 80)
         }
      }
   }
}

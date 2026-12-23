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

public object MagnificentHowl : Perk("magnificent_howl", Perk.Type.DAMAGE) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val var10000: CompoundTag = (modifier.data as GunData).perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("MagnificentHowlDamageCount") > 0) {
            modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * 1.5)
         }
      }
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (DamageTypeTool.isHeadshotDamage(source)) {
            var10000.putInt("MagnificentHowlCount", RangesKt.coerceAtMost(var10000.getInt("MagnificentHowlCount") + 1 + instance.level / 5, 9 + instance.level))
         }
      }
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         var10000.putInt("MagnificentHowlDamageCount", var10000.getInt("MagnificentHowlCount"))
         var10000.remove("MagnificentHowlCount")
      }
   }

   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: CompoundTag = data.perk.getTag(this)
      if (var10000 != null) {
         if (var10000.getInt("MagnificentHowlDamageCount") > 0) {
            data.perk.reduceCooldown(this, "MagnificentHowlDamageCount")
         }
      }
   }
}

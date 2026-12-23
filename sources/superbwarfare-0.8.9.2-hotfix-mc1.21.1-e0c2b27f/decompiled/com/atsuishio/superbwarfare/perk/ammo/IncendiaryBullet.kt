package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.init.ModMobEffects
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity

public object IncendiaryBullet : AmmoPerk(
      AmmoPerk.Builder("incendiary_bullet", Perk.Type.AMMO)
         .bypassArmorRate(-0.4)
         .damageRate(0.7)
         .speedRate(0.75)
         .slug()
         .rgb(230, 131, 65)
         .mobEffect(ModMobEffects.BURN)
   ) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(GunProp.VELOCITY, if ((modifier.data as GunData).isShotgun) 4.5 else modifier.get(GunProp.VELOCITY).doubleValue())
   }

   public override fun getEffectDuration(instance: PerkInstance): Int {
      return 60 + 20 * instance.level
   }

   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      super.modifyProjectile(data, instance, entity)
      if (entity is ProjectileEntity) {
         (entity as ProjectileEntity).fireBullet(instance.level, data.isShotgun)
      }
   }
}

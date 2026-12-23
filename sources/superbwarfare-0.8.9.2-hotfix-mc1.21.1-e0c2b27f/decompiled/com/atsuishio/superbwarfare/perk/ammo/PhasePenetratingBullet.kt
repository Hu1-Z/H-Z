package com.atsuishio.superbwarfare.perk.ammo

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity
import com.atsuishio.superbwarfare.perk.AmmoPerk
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import net.minecraft.world.entity.Entity

public object PhasePenetratingBullet : AmmoPerk(AmmoPerk.Builder("phase_penetrating_bullet", Perk.Type.AMMO).speedRate(1.1).rgb(255, 255, 255)) {
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      super.modifyProperty(modifier)
      val `$this$modifyProperty_u24lambda_u240`: GunProp.Companion = GunProp.Companion
      modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (0.2 + 0.04 * (double)(modifier.data as GunData).perk.getLevel(INSTANCE)))
   }

   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      super.modifyProjectile(data, instance, entity)
      if (entity is ProjectileEntity) {
         (entity as ProjectileEntity).setPenetrating(true)
      }
   }
}

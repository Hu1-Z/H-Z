package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import com.atsuishio.superbwarfare.entity.projectile.TaserBulletEntity
import net.minecraft.world.entity.Entity

public class ProjectileProxy(entity: Entity) {
   private final val entity: Entity

   init {
      this.entity = entity
   }

   private final val projectile: IBulletProperties?
      private final get() {
         return this.entity as? IBulletProperties
      }


   private final val taser: TaserBulletEntity?
      private final get() {
         return this.entity as? TaserBulletEntity
      }


   public fun setRGB(r: Number, g: Number, b: Number) {
      val var10000: IBulletProperties = this.projectile
      if (var10000 != null) {
         var10000.setRGB(floatArrayOf(r.floatValue(), g.floatValue(), b.floatValue()))
      }
   }

   public fun beast() {
      val var10000: IBulletProperties = this.projectile
      if (var10000 != null) {
         var10000.setBeast(true)
      }
   }

   public fun fireBullet(fireLevel: Number, dragonBreath: Boolean) {
      var var10000: IBulletProperties = this.projectile
      if (var10000 != null) {
         var10000.setFireLevel(fireLevel.intValue())
      }

      var10000 = this.projectile
      if (var10000 != null) {
         var10000.setDragonBreath(dragonBreath)
      }
   }

   public fun setPenetrating(penetrating: Boolean) {
      val var10000: IBulletProperties = this.projectile
      if (var10000 != null) {
         var10000.setPenetrating(penetrating)
      }
   }

   public fun setNoGravity(noGravity: Boolean) {
      this.entity.setNoGravity(noGravity)
   }

   public fun setWireLength(length: Number) {
      val var10000: TaserBulletEntity = this.taser
      if (var10000 != null) {
         var10000.wireLength = length.intValue()
      }
   }

   public fun setVolt(volt: Number) {
      val var10000: TaserBulletEntity = this.taser
      if (var10000 != null) {
         var10000.volt = volt.intValue()
      }
   }

   public fun isZoom(): Boolean {
      val var10000: IBulletProperties = this.projectile
      return var10000 != null && var10000.isZoom()
   }
}

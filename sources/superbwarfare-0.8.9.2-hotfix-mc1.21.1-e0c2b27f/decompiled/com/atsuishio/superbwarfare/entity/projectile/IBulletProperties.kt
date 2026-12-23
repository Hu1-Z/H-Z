package com.atsuishio.superbwarfare.entity.projectile

import java.util.HashSet
import net.minecraft.world.effect.MobEffectInstance

public interface IBulletProperties {
   @JvmStatic
   IBulletProperties.Companion Companion = IBulletProperties.Companion.$$INSTANCE;

   public abstract fun getDamage(): Float {
   }

   public abstract fun setDamage(value: Float) {
   }

   public open fun getExplosionDamage(): Float {
   }

   public open fun setExplosionDamage(value: Float) {
   }

   public open fun getExplosionRadius(): Float {
   }

   public open fun setExplosionRadius(value: Float) {
   }

   public open fun getLife(): Int {
   }

   public open fun setLife(value: Int) {
   }

   public open fun getHeadShot(): Float {
   }

   public open fun setHeadShot(value: Float) {
   }

   public open fun getLegShot(): Float {
   }

   public open fun setLegShot(value: Float) {
   }

   public open fun getBypassArmorRate(): Float {
   }

   public open fun setBypassArmorRate(value: Float) {
   }

   public open fun getKnockback(): Float {
   }

   public open fun setKnockback(value: Float) {
   }

   public open fun getVelocity(): Float {
   }

   public open fun setVelocity(value: Float) {
   }

   public open fun isBeast(): Boolean {
   }

   public open fun setBeast(value: Boolean) {
   }

   public open fun isZoom(): Boolean {
   }

   public open fun setZoom(value: Boolean) {
   }

   public open fun isForceKnockback(): Boolean {
   }

   public open fun setForceKnockback(value: Boolean) {
   }

   public open fun getFireLevel(): Int {
   }

   public open fun setFireLevel(value: Int) {
   }

   public open fun isDragonBreath(): Boolean {
   }

   public open fun setDragonBreath(value: Boolean) {
   }

   public open fun isPenetrating(): Boolean {
   }

   public open fun setPenetrating(value: Boolean) {
   }

   public open fun setRGB(rgb: FloatArray) {
   }

   public open fun getRGB(): FloatArray {
   }

   public open fun setEffects(effects: List<MobEffectInstance>) {
   }

   public open fun getEffects(): Set<MobEffectInstance> {
   }

   public open fun getCustomGravity(): Float {
   }

   public open fun setCustomGravity(gravity: Float) {
   }

   public open fun getUnderwaterMotionScale(): Float {
   }

   public open fun setUnderwaterMotionScale(value: Float) {
   }

   public open fun hasExplosionDestroy(): Boolean {
   }

   public open fun setExplosionDestroy(value: Boolean) {
   }

   public open fun getNoHitTicks(): Int {
   }

   public companion object {
      public const val DEFAULT_R: Float = 1.0F
      public const val DEFAULT_G: Float = 0.87058824F
      public const val DEFAULT_B: Float = 0.15294118F
   }

   // $VF: Class flags could not be determined
   internal class DefaultImpls {
      @JvmStatic
      fun getExplosionDamage(`$this`: IBulletProperties): Float {
         0.0F
      }

      @JvmStatic
      fun setExplosionDamage(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getExplosionRadius(`$this`: IBulletProperties): Float {
         0.0F
      }

      @JvmStatic
      fun setExplosionRadius(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getLife(`$this`: IBulletProperties): Int {
         40
      }

      @JvmStatic
      fun setLife(`$this`: IBulletProperties, value: Int) {
      }

      @JvmStatic
      fun getHeadShot(`$this`: IBulletProperties): Float {
         1.0F
      }

      @JvmStatic
      fun setHeadShot(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getLegShot(`$this`: IBulletProperties): Float {
         0.5F
      }

      @JvmStatic
      fun setLegShot(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getBypassArmorRate(`$this`: IBulletProperties): Float {
         0.0F
      }

      @JvmStatic
      fun setBypassArmorRate(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getKnockback(`$this`: IBulletProperties): Float {
         0.05F
      }

      @JvmStatic
      fun setKnockback(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun getVelocity(`$this`: IBulletProperties): Float {
         1.0F
      }

      @JvmStatic
      fun setVelocity(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun isBeast(`$this`: IBulletProperties): Boolean {
         false
      }

      @JvmStatic
      fun setBeast(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun isZoom(`$this`: IBulletProperties): Boolean {
         false
      }

      @JvmStatic
      fun setZoom(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun isForceKnockback(`$this`: IBulletProperties): Boolean {
         false
      }

      @JvmStatic
      fun setForceKnockback(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun getFireLevel(`$this`: IBulletProperties): Int {
         0
      }

      @JvmStatic
      fun setFireLevel(`$this`: IBulletProperties, value: Int) {
      }

      @JvmStatic
      fun isDragonBreath(`$this`: IBulletProperties): Boolean {
         false
      }

      @JvmStatic
      fun setDragonBreath(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun isPenetrating(`$this`: IBulletProperties): Boolean {
         false
      }

      @JvmStatic
      fun setPenetrating(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun setRGB(`$this`: IBulletProperties, rgb: FloatArray) {
      }

      @JvmStatic
      fun getRGB(`$this`: IBulletProperties): FloatArray {
         floatArrayOf(1.0F, 0.87058824F, 0.15294118F)
      }

      @JvmStatic
      fun setEffects(`$this`: IBulletProperties, effects: MutableList<MobEffectInstance>) {
      }

      @JvmStatic
      fun getEffects(`$this`: IBulletProperties): MutableSet<MobEffectInstance> {
         HashSet() as java.util.Set
      }

      @JvmStatic
      fun getCustomGravity(`$this`: IBulletProperties): Float {
         0.0F
      }

      @JvmStatic
      fun setCustomGravity(`$this`: IBulletProperties, gravity: Float) {
      }

      @JvmStatic
      fun getUnderwaterMotionScale(`$this`: IBulletProperties): Float {
         0.75F
      }

      @JvmStatic
      fun setUnderwaterMotionScale(`$this`: IBulletProperties, value: Float) {
      }

      @JvmStatic
      fun hasExplosionDestroy(`$this`: IBulletProperties): Boolean {
         true
      }

      @JvmStatic
      fun setExplosionDestroy(`$this`: IBulletProperties, value: Boolean) {
      }

      @JvmStatic
      fun getNoHitTicks(`$this`: IBulletProperties): Int {
         0
      }
   }
}

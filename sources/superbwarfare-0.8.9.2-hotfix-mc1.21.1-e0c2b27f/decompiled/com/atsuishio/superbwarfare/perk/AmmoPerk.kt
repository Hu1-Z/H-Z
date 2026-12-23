package com.atsuishio.superbwarfare.perk

import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DamageReduce
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import com.atsuishio.superbwarfare.perk.Perk.Type
import java.util.ArrayList
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Holder
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity

@SourceDebugExtension(["SMAP\nAmmoPerk.kt\nKotlin\n*S Kotlin\n*F\n+ 1 AmmoPerk.kt\ncom/atsuishio/superbwarfare/perk/AmmoPerk\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,132:1\n1869#2,2:133\n*S KotlinDebug\n*F\n+ 1 AmmoPerk.kt\ncom/atsuishio/superbwarfare/perk/AmmoPerk\n*L\n60#1:133,2\n*E\n"])
public open class AmmoPerk : Perk {
   public final val bypassArmorRate: Double
   public final val damageRate: Double
   public final val speedRate: Double
   public final val slug: Boolean
   public final val rgb: FloatArray
   public final val hideParticle: Boolean
   public final val mobEffects: ArrayList<Holder<MobEffect>>

   public constructor(builder: com.atsuishio.superbwarfare.perk.AmmoPerk.Builder) : super(builder.descriptionId, builder.type) {
      this.bypassArmorRate = builder.bypassArmorRate
      this.damageRate = builder.damageRate
      this.speedRate = builder.speedRate
      this.slug = builder.slug
      this.rgb = builder.rgb
      this.hideParticle = builder.hideParticle
      this.mobEffects = builder.mobEffects
   }

   public constructor(descriptionId: String, type: Type) : this(AmmoPerk.Builder(descriptionId, type))
   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      modifier.set(GunProp.BYPASSES_ARMOR, RangesKt.coerceAtLeast(modifier.get(GunProp.BYPASSES_ARMOR).doubleValue() + this.bypassArmorRate, 0.0))
      modifier.set(GunProp.VELOCITY, RangesKt.coerceAtLeast(modifier.get(GunProp.VELOCITY).doubleValue() * this.speedRate, 0.0))
      if (this.slug) {
         modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * (this.damageRate * modifier.get(GunProp.PROJECTILE_AMOUNT).doubleValue()))
         modifier.set(GunProp.PROJECTILE_AMOUNT, 1)
         modifier.set(GunProp.ZOOM_SPREAD_RATE, 0.15)
      } else {
         modifier.set(GunProp.DAMAGE, modifier.get(GunProp.DAMAGE).doubleValue() * this.damageRate)
      }
   }

   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      if (entity is IBulletProperties) {
         (entity as IBulletProperties).setRGB(this.rgb)
         if (!this.mobEffects.isEmpty()) {
            val amplifier: Int = this.getEffectAmplifier(instance)
            val duration: Int = this.getEffectDuration(instance)
            val mobEffectInstances: ArrayList = ArrayList()

            for (`element$iv` in this.mobEffects) {
               mobEffectInstances.add(MobEffectInstance(`element$iv` as Holder, duration, amplifier, false, !this.hideParticle))
            }

            (entity as IBulletProperties).setEffects(mobEffectInstances)
         }
      }
   }

   public open fun getEffectAmplifier(instance: PerkInstance): Int {
      return instance.level - 1
   }

   public open fun getEffectDuration(instance: PerkInstance): Int {
      return 70 + 30 * instance.level
   }

   public override fun getModifiedDamageReduceRate(reduce: DamageReduce?): Double {
      return if (this.slug && (if (reduce != null) reduce.type else null) === DamageReduce.ReduceType.SHOTGUN)
         0.015
         else
         super.getModifiedDamageReduceRate(reduce)
      }

   public override fun getModifiedDamageReduceMinDistance(reduce: DamageReduce?): Double {
      return if (this.slug && (if (reduce != null) reduce.type else null) === DamageReduce.ReduceType.SHOTGUN)
         super.getModifiedDamageReduceMinDistance(reduce) * 2
         else
         super.getModifiedDamageReduceMinDistance(reduce)
      }

   public class Builder(descriptionId: String, type: Type) {
      public final val descriptionId: String
      public final val type: Type

      public final var bypassArmorRate: Double
         internal set

      public final var damageRate: Double
         internal set

      public final var speedRate: Double
         internal set

      public final var slug: Boolean
         internal set

      public final var rgb: FloatArray
         internal set

      public final var hideParticle: Boolean
         internal set

      public final val mobEffects: ArrayList<Holder<MobEffect>>

      init {
         this.descriptionId = descriptionId
         this.type = type
         this.damageRate = 1.0
         this.speedRate = 1.0
         this.rgb = floatArrayOf(1.0F, 0.87058824F, 0.15294118F)
         this.mobEffects = ArrayList<>()
      }

      public fun bypassArmorRate(bypassArmorRate: Double): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.bypassArmorRate = RangesKt.coerceIn(bypassArmorRate, -1.0, 1.0)
         return this
      }

      public fun damageRate(damageRate: Double): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.damageRate = RangesKt.coerceIn(damageRate, 0.0, java.lang.Double.POSITIVE_INFINITY)
         return this
      }

      public fun speedRate(speedRate: Double): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.speedRate = RangesKt.coerceIn(speedRate, 0.0, java.lang.Double.POSITIVE_INFINITY)
         return this
      }

      public fun slug(): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.slug = true
         return this
      }

      public fun rgb(r: Int, g: Int, b: Int): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.rgb[0] = r / 255.0F
         this.rgb[1] = g / 255.0F
         this.rgb[2] = b / 255.0F
         return this
      }

      public fun mobEffect(mobEffect: Holder<MobEffect>): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.mobEffects.add(mobEffect)
         return this
      }

      public fun hideParticle(): com.atsuishio.superbwarfare.perk.AmmoPerk.Builder {
         this.hideParticle = true
         return this
      }
   }
}

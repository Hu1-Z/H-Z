package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.PMC
import com.atsuishio.superbwarfare.data.gun.DamageReduce
import com.atsuishio.superbwarfare.data.gun.DefaultGunData
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.entity.projectile.IBulletProperties
import com.atsuishio.superbwarfare.perk.IAmmoStat
import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.PerkInstance
import com.atsuishio.superbwarfare.script.ScriptManager
import com.atsuishio.superbwarfare.script.ScriptManager.CustomScript
import java.io.BufferedReader
import java.io.Closeable
import java.io.InputStream
import java.io.InputStreamReader
import java.io.Reader
import java.util.ArrayList
import java.util.Optional
import java.util.function.Supplier
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity

@SourceDebugExtension(["SMAP\nJsPerk.kt\nKotlin\n*S Kotlin\n*F\n+ 1 JsPerk.kt\ncom/atsuishio/superbwarfare/perk/js/JsPerk\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n+ 3 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,336:1\n1#2:337\n1563#3:338\n1634#3,3:339\n1563#3:342\n1634#3,3:343\n1869#3,2:346\n*S KotlinDebug\n*F\n+ 1 JsPerk.kt\ncom/atsuishio/superbwarfare/perk/js/JsPerk\n*L\n84#1:338\n84#1:339,3\n87#1:342\n87#1:343,3\n34#1:346,2\n*E\n"])
public open class JsPerk(perkId: String, descriptor: PerkDescriptor) : Perk(perkId, descriptor.perkType), IAmmoStat {
   public final val perkId: String
   private final val descriptor: PerkDescriptor

   private final val ammoConfig: com.atsuishio.superbwarfare.perk.js.JsPerk.AmmoConfig?
      private final get() {
         return this.ammoConfig$delegate.getValue() as JsPerk.AmmoConfig
      }


   private final val script: CustomScript?
      private final get() {
         return this.script$delegate.getValue() as ScriptManager.CustomScript
      }


   init {
      this.perkId = perkId
      this.descriptor = descriptor
      this.ammoConfig$delegate = LazyKt.lazy({ 
         val var12: JsPerk.AmmoConfig
         if (`this$0`.getType() === Perk.Type.AMMO) {
            val effects: java.util.List = ArrayList()
            val var10000: java.util.List = `this$0`.descriptor.mobEffects
            if (var10000 != null) {
               for (`element$iv` in var10000) {
                  val name: java.lang.String = `element$iv` as java.lang.String
                  val var11: ResourceLocation = ResourceLocation.tryParse(`element$iv` as java.lang.String)
                  if (var11 != null) {
                     val effect: Optional = BuiltInRegistries.MOB_EFFECT.getHolder(var11)
                     if (effect.isPresent()) {
                        val var10001: Any = effect.get()
                        effects.add(var10001)
                     } else {
                        Mod.LOGGER.warn("Unknown mob effect '{}' in perk '{}'", name, `this$0`.perkId)
                     }
                  }
               }
            }

            var12 = JsPerk.AmmoConfig
            val var10002: Double = `this$0`.descriptor.bypassArmorRate
            val var10003: Double = `this$0`.descriptor.damageRate
            val var10004: Double = `this$0`.descriptor.speedRate
            val var10005: Boolean = `this$0`.descriptor.slug
            var var10006: java.util.List = `this$0`.descriptor.rgb
            if (var10006 == null) {
               var10006 = CollectionsKt.listOf(arrayOf(255, 222, 39))
            }

            var12./* $VF: Unable to resugar constructor */<init>(var10002, var10003, var10004, var10005, var10006, effects, `this$0`.descriptor.hideParticle)
         } else {
            var12 = null
         }

         var12
      })
      this.script$delegate = LazyKt.lazy(lambda_4@{ 
         val var10000: ResourceLocation = `this$0`.descriptor.script
         val var9: ScriptManager.CustomScript
         if (var10000 != null) {
            val var7: java.lang.String = `this$0`.loadScriptSource(var10000)
            if (var7 == null) {
               return@lambda_4 null
            }

            val var8: ScriptManager.CustomScript = ScriptManager.INSTANCE.createSafeScript("sbw/perk/${`this$0`.perkId}", var7)
            if (var8 != null) {
               var8.exec()
               var9 = var8
            } else {
               var9 = null
            }
         } else {
            var9 = null
         }

         return@lambda_4 var9
      })
   }

   public open val damageRate: Double
      public open get() {
         return this.descriptor.damageRate
      }


   public open val speedRate: Double
      public open get() {
         return this.descriptor.speedRate
      }


   public open val slug: Boolean
      public open get() {
         return this.descriptor.slug
      }


   public override fun modifyProperty(modifier: PMC<GunData, DefaultGunData>) {
      val var10000: JsPerk.AmmoConfig = this.ammoConfig
      if (var10000 != null) {
         this.applyAmmoConfig(modifier, var10000)
      }

      val var11: ScriptManager.CustomScript = this.script
      if (var11 != null) {
         val pmcProxy: PmcProxy = PmcProxy(modifier)
         val var9: Int = (modifier.data as GunData).perk.getLevel(this)
         val var12: CompoundTag = (modifier.data as GunData).perk.getTag(this)
         if (var12 != null) {
            var11.callFunction("modifyProperty", pmcProxy, var9, PerkTagProxy(var12), GunDataProxy(modifier.data as GunData))
         }
      }
   }

   public override fun modifyProjectile(data: GunData, instance: PerkInstance, entity: Entity) {
      val config: JsPerk.AmmoConfig = this.ammoConfig
      if (config != null && entity is IBulletProperties) {
         val s: java.util.List = config.rgb
         (entity as IBulletProperties)
            .setRGB(
               floatArrayOf(
                  (s.get(0) as java.lang.Number).floatValue() / 255.0F,
                  (s.get(1) as java.lang.Number).floatValue() / 255.0F,
                  (s.get(2) as java.lang.Number).floatValue() / 255.0F
               )
            )
            if (!config.mobEffects.isEmpty()) {
            val var21: Int = this.getEffectAmplifier(instance)
            val level: Int = this.getEffectDuration(instance)
            var `$this$map$iv`: java.lang.Iterable = config.mobEffects
            var `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

            for (`item$iv$iv` in `$this$map$iv`) {
               `destination$iv$iv`.add({ 
                  MobEffectInstance(`$it`, `$duration`, `$amplifier`, false, !`$config`.hideParticle)
               })
            }

            val instances: java.util.List = `destination$iv$iv` as java.util.List
            val var35: IBulletProperties = entity as IBulletProperties
            `$this$map$iv` = instances
            `destination$iv$iv` = ArrayList(CollectionsKt.collectionSizeOrDefault(instances, 10))

            for (var31 in `$this$map$iv`) {
               val var36: Any = (var31 as Supplier).get()
               `destination$iv$iv`.add(var36 as MobEffectInstance)
            }

            var35.setEffects(`destination$iv$iv` as MutableList<MobEffectInstance>)
         }
      }

      val var37: ScriptManager.CustomScript = this.script
      if (var37 != null) {
         var37.callFunction("modifyProjectile", ProjectileProxy(entity), Integer.valueOf(instance.level), data.isShotgun)
      }
   }

   public override fun getModifiedDamage(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource): Float {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 == null) {
         return damage
      } else {
         val level: Int = instance.level
         val targetInfo: TargetProxy = TargetProxy(target)
         val var14: CompoundTag = data.perk.getTag(this)
         if (var14 == null) {
            return damage
         } else {
            val var15: Any = var10000.callFunction("getModifiedDamage", damage, targetInfo, level, PerkTagProxy(var14), DamageSourceProxy(source))
            if (var15 == null) {
               return damage
            } else {
               return if ((var15 as? java.lang.Number) != null) (var15 as? java.lang.Number).floatValue() else damage
            }
         }
      }
   }

   public override fun tick(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var11: CompoundTag = data.perk.getTag(this)
         if (var11 != null) {
            var10000.callFunction("tick", PerkTagProxy(var11), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(entity))
         }
      }
   }

   public override fun onKill(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var13: CompoundTag = data.perk.getTag(this)
         if (var13 != null) {
            var10000.callFunction(
               "onKill", PerkTagProxy(var13), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(target), DamageSourceProxy(source)
            )
         }
      }
   }

   public override fun preReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var11: CompoundTag = data.perk.getTag(this)
         if (var11 != null) {
            var10000.callFunction("preReload", PerkTagProxy(var11), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(entity))
         }
      }
   }

   public override fun postReload(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var11: CompoundTag = data.perk.getTag(this)
         if (var11 != null) {
            var10000.callFunction("postReload", PerkTagProxy(var11), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(entity))
         }
      }
   }

   public override fun onHurtEntity(damage: Float, data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var14: CompoundTag = data.perk.getTag(this)
         if (var14 != null) {
            var10000.callFunction(
               "onHurtEntity", damage, PerkTagProxy(var14), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(target), DamageSourceProxy(source)
            )
         }
      }
   }

   public override fun getModifiedCustomRPM(rpm: Int, data: GunData, instance: PerkInstance): Int {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 == null) {
         return rpm
      } else {
         val var9: Any = var10000.callFunction("getModifiedCustomRPM", rpm, Integer.valueOf(instance.level), GunDataProxy(data))
         if (var9 == null) {
            return rpm
         } else {
            return if ((var9 as? java.lang.Number) != null) (var9 as? java.lang.Number).intValue() else rpm
         }
      }
   }

   public override fun onMeleeAttack(data: GunData, instance: PerkInstance, target: Entity, source: DamageSource) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var13: CompoundTag = data.perk.getTag(this)
         if (var13 != null) {
            var10000.callFunction(
               "onMeleeAttack", PerkTagProxy(var13), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(target), DamageSourceProxy(source)
            )
         }
      }
   }

   public override fun onMeleeSwing(data: GunData, instance: PerkInstance, entity: Entity?) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var11: CompoundTag = data.perk.getTag(this)
         if (var11 != null) {
            var10000.callFunction("onMeleeSwing", PerkTagProxy(var11), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(entity))
         }
      }
   }

   public override fun onChangeSlot(data: GunData, instance: PerkInstance, living: Entity?) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var11: CompoundTag = data.perk.getTag(this)
         if (var11 != null) {
            var10000.callFunction("onChangeSlot", PerkTagProxy(var11), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(living))
         }
      }
   }

   public override fun onHit(attacker: LivingEntity, data: GunData, instance: PerkInstance, target: Entity) {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 != null) {
         val var13: CompoundTag = data.perk.getTag(this)
         if (var13 != null) {
            var10000.callFunction(
               "onHit", EntityProxy(attacker as Entity), Integer.valueOf(instance.level), GunDataProxy(data), EntityProxy(target), PerkTagProxy(var13)
            )
         }
      }
   }

   public fun getEffectAmplifier(instance: PerkInstance): Int {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 == null) {
         return instance.level - 1
      } else {
         val var6: Any = var10000.callFunction("getEffectAmplifier", Integer.valueOf(instance.level))
         if (var6 == null) {
            return instance.level - 1
         } else {
            return if ((var6 as? java.lang.Number) != null) (var6 as? java.lang.Number).intValue() else instance.level - 1
         }
      }
   }

   public fun getEffectDuration(instance: PerkInstance): Int {
      val var10000: ScriptManager.CustomScript = this.script
      if (var10000 == null) {
         return 70 + 30 * instance.level
      } else {
         val var6: Any = var10000.callFunction("getEffectDuration", Integer.valueOf(instance.level))
         if (var6 == null) {
            return 70 + 30 * instance.level
         } else {
            return if ((var6 as? java.lang.Number) != null) (var6 as? java.lang.Number).intValue() else 70 + 30 * instance.level
         }
      }
   }

   public override fun getModifiedDamageReduceRate(reduce: DamageReduce?): Double {
      val var10000: JsPerk.AmmoConfig = this.ammoConfig
      if (var10000 == null) {
         return super.getModifiedDamageReduceRate(reduce)
      } else {
         return if (var10000.slug && (if (reduce != null) reduce.type else null) === DamageReduce.ReduceType.SHOTGUN)
            0.015
            else
            super.getModifiedDamageReduceRate(reduce)
         }
   }

   public override fun getModifiedDamageReduceMinDistance(reduce: DamageReduce?): Double {
      val var10000: JsPerk.AmmoConfig = this.ammoConfig
      if (var10000 == null) {
         return super.getModifiedDamageReduceMinDistance(reduce)
      } else {
         return if (var10000.slug && (if (reduce != null) reduce.type else null) === DamageReduce.ReduceType.SHOTGUN)
            super.getModifiedDamageReduceMinDistance(reduce) * 2
            else
            super.getModifiedDamageReduceMinDistance(reduce)
         }
   }

   private fun applyAmmoConfig(modifier: PMC<GunData, DefaultGunData>, config: com.atsuishio.superbwarfare.perk.js.JsPerk.AmmoConfig) {
      val pmc: PmcProxy = PmcProxy(modifier)
      pmc.add("BypassesArmor", config.bypassArmorRate)
      pmc.clampMin("BypassesArmor", 0.0)
      pmc.mul("Velocity", config.speedRate)
      pmc.clampMin("Velocity", 0.0)
      if (config.slug) {
         val var10002: Double = config.damageRate
         val var10003: Any = pmc.get("ProjectileAmount")
         pmc.mul("Damage", var10002 * (var10003 as java.lang.Number).doubleValue())
         pmc.set("ProjectileAmount", 1)
         pmc.set("ZoomSpreadRate", 0.15)
      } else {
         pmc.mul("Damage", config.damageRate)
      }
   }

   private fun loadScriptSource(location: ResourceLocation): String? {
      val path: java.lang.String = "/data/${location.getNamespace()}/${location.getPath()}"

      var var3: java.lang.String
      try {
         val var10000: InputStream = JsPerk.class.getResourceAsStream(path)
         val var20: java.lang.String
         if (var10000 != null) {
            val it: Reader = InputStreamReader(var10000, Charsets.UTF_8)
            val var15: Closeable = if (it is BufferedReader) it as BufferedReader else BufferedReader(it, 8192)
            var var16: java.lang.Throwable = null

            try {
               var18 = TextStreamsKt.readText(var15 as BufferedReader)
            } catch (var12: java.lang.Throwable) {
               var16 = var12
               throw var12
            } finally {
               CloseableKt.closeFinally(var15, var16)
            }

            var20 = var18
         } else {
            var20 = null
         }

         var3 = var20
      } catch (var14: Exception) {
         Mod.LOGGER.error("Failed to load perk script: $path", var14)
         var3 = null
      }

      return var3
   }

   private class AmmoConfig(bypassArmorRate: Double,
      damageRate: Double,
      speedRate: Double,
      slug: Boolean,
      rgb: List<Int>,
      mobEffects: List<Holder<MobEffect>>,
      hideParticle: Boolean
   ) {
      public final val bypassArmorRate: Double
      public final val damageRate: Double
      public final val speedRate: Double
      public final val slug: Boolean
      public final val rgb: List<Int>
      public final val mobEffects: List<Holder<MobEffect>>
      public final val hideParticle: Boolean

      init {
         this.bypassArmorRate = bypassArmorRate
         this.damageRate = damageRate
         this.speedRate = speedRate
         this.slug = slug
         this.rgb = rgb
         this.mobEffects = mobEffects
         this.hideParticle = hideParticle
      }
   }
}

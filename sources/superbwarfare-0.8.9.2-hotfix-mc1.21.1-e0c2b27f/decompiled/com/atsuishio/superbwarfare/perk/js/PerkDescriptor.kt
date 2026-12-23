package com.atsuishio.superbwarfare.perk.js

import com.atsuishio.superbwarfare.perk.Perk
import com.atsuishio.superbwarfare.perk.Perk.Type
import com.mojang.datafixers.kinds.App
import com.mojang.datafixers.kinds.Applicative
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance
import java.util.Locale
import java.util.Optional
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.resources.ResourceLocation

@SourceDebugExtension(["SMAP\nPerkDescriptor.kt\nKotlin\n*S Kotlin\n*F\n+ 1 PerkDescriptor.kt\ncom/atsuishio/superbwarfare/perk/js/PerkDescriptor\n+ 2 fake.kt\nkotlin/jvm/internal/FakeKt\n*L\n1#1,57:1\n1#2:58\n*E\n"])
public class PerkDescriptor(type: String,
   script: ResourceLocation?,
   bypassArmorRate: Double,
   damageRate: Double,
   speedRate: Double,
   slug: Boolean,
   rgb: List<Int>?,
   mobEffects: List<String>?,
   hideParticle: Boolean
) {
   public final val type: String
   public final val script: ResourceLocation?
   public final val bypassArmorRate: Double
   public final val damageRate: Double
   public final val speedRate: Double
   public final val slug: Boolean
   public final val rgb: List<Int>?
   public final val mobEffects: List<String>?
   public final val hideParticle: Boolean

   public final val perkType: Type
      public final get() {
         return this.perkType$delegate.getValue() as Perk.Type
      }


   init {
      this.type = type
      this.script = script
      this.bypassArmorRate = bypassArmorRate
      this.damageRate = damageRate
      this.speedRate = speedRate
      this.slug = slug
      this.rgb = rgb
      this.mobEffects = mobEffects
      this.hideParticle = hideParticle
      this.perkType$delegate = LazyKt.lazy({ 
         val var2: java.lang.String = `this$0`.type
val var10000: Locale = Locale.ROOT
val var3: java.lang.String = var2.toLowerCase(var10000)
var var4: Perk.Type
         when (var3.hashCode()) {
            -1339126929 -> {
               if (!var3.equals("damage")) {
                  throw IllegalArgumentException("Unknown perk type: '${`this$0`.type}'. Valid: ammo, functional, damage")
               }

               var4 = Perk.Type.DAMAGE
               break
            }
            -62789117 -> {
               if (!var3.equals("functional")) {
                  throw IllegalArgumentException("Unknown perk type: '${`this$0`.type}'. Valid: ammo, functional, damage")
               }

               var4 = Perk.Type.FUNCTIONAL
               break
            }
            2997966 -> {
               if (var3.equals("ammo")) {
                  var4 = Perk.Type.AMMO
                  break
               }

               throw IllegalArgumentException("Unknown perk type: '${`this$0`.type}'. Valid: ammo, functional, damage")
            }
            else -> throw IllegalArgumentException("Unknown perk type: '${`this$0`.type}'. Valid: ammo, functional, damage")
         }

         var4
      })
   }

   @JvmStatic
   fun {
      val var10000: Codec = RecordCodecBuilder.create(
         { instance: Instance ->
            instance.group(Codec.STRING.fieldOf("Type").forGetter({ it: PerkDescriptor ->
                  it.type
               }) as App, ResourceLocation.CODEC.optionalFieldOf("Script").forGetter(lambda_14_lambda_3@{ it: PerkDescriptor ->
                  if (it.script != null) {
                     val var10000: Optional = Optional.of(it.script)
                     if (var10000 != null) {
                        return@lambda_14_lambda_3 var10000
                     }
                  }

                  val var3: Optional = Optional.empty()
                  return@lambda_14_lambda_3 var3
               }) as App, Codec.DOUBLE.optionalFieldOf("BypassArmorRate", 0.0).forGetter({ it: PerkDescriptor ->
                  it.bypassArmorRate
               }) as App, Codec.DOUBLE.optionalFieldOf("DamageRate", 1.0).forGetter({ it: PerkDescriptor ->
                  it.damageRate
               }) as App, Codec.DOUBLE.optionalFieldOf("SpeedRate", 1.0).forGetter({ it: PerkDescriptor ->
                  it.speedRate
               }) as App, Codec.BOOL.optionalFieldOf("Slug", false).forGetter({ it: PerkDescriptor ->
                  it.slug
               }) as App, Codec.INT.listOf().optionalFieldOf("RGB").forGetter(lambda_14_lambda_9@{ it: PerkDescriptor ->
                  if (it.rgb != null) {
                     val var10000: Optional = Optional.of(it.rgb)
                     if (var10000 != null) {
                        return@lambda_14_lambda_9 var10000
                     }
                  }

                  val var3: Optional = Optional.empty()
                  return@lambda_14_lambda_9 var3
               }) as App, Codec.STRING.listOf().optionalFieldOf("MobEffects").forGetter(lambda_14_lambda_11@{ it: PerkDescriptor ->
                  if (it.mobEffects != null) {
                     val var10000: Optional = Optional.of(it.mobEffects)
                     if (var10000 != null) {
                        return@lambda_14_lambda_11 var10000
                     }
                  }

                  val var3: Optional = Optional.empty()
                  return@lambda_14_lambda_11 var3
               }) as App, Codec.BOOL.optionalFieldOf("HideParticle", false).forGetter({ it: PerkDescriptor ->
                  it.hideParticle
               }) as App)
               .apply(
                  instance as Applicative,
                  { type: java.lang.String, script: Optional, bypassArmorRate: java.lang.Double, damageRate: java.lang.Double, speedRate: java.lang.Double, slug: java.lang.Boolean, rgb: Optional, mobEffects: Optional, hideParticle: java.lang.Boolean ->
                     val var10003: ResourceLocation = script.orElse(null) as ResourceLocation
                     val var10004: Double = bypassArmorRate
                     val var10005: Double = damageRate
                     val var10006: Double = speedRate
                     val var10007: Boolean = slug
                     val var10008: java.util.List = rgb.orElse(null) as java.util.List
                     val var10009: java.util.List = mobEffects.orElse(null) as java.util.List
                     PerkDescriptor(type, var10003, var10004, var10005, var10006, var10007, var10008, var10009, hideParticle)
                  }
               )
            }
      )
      CODEC = var10000
   }

   public companion object {
      public final val CODEC: Codec<PerkDescriptor>
   }
}

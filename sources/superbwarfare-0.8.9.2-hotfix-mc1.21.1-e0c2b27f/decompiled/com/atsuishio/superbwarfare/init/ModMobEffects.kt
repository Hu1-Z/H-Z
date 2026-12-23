package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.mobeffect.BurnMobEffect
import com.atsuishio.superbwarfare.mobeffect.PhosphorusFireMobEffect
import com.atsuishio.superbwarfare.mobeffect.ShockMobEffect
import com.atsuishio.superbwarfare.mobeffect.StrikeProtectionMobEffect
import com.atsuishio.superbwarfare.mobeffect.TraumaMobEffect
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.effect.MobEffect
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModMobEffects {
   public final val REGISTRY: DeferredRegister<MobEffect>

   @JvmField
   @NotNull
   public final val SHOCK: Holder<MobEffect> = INSTANCE.register("shock", ShockMobEffect.INSTANCE)

   @JvmField
   @NotNull
   public final val BURN: Holder<MobEffect> = INSTANCE.register("burn", BurnMobEffect.INSTANCE)

   @JvmField
   @NotNull
   public final val STRIKE_PROTECTION: Holder<MobEffect> = INSTANCE.register("strike_protection", StrikeProtectionMobEffect.INSTANCE)

   @JvmField
   @NotNull
   public final val TRAUMA: Holder<MobEffect> = INSTANCE.register("trauma", TraumaMobEffect.INSTANCE)

   @JvmField
   @NotNull
   public final val PHOSPHORUS_FIRE: Holder<MobEffect> = INSTANCE.register("phosphorus_fire", PhosphorusFireMobEffect.INSTANCE)

   public fun <T : MobEffect> register(name: String, effect: T): Holder<MobEffect> {
      val var10000: DeferredHolder = REGISTRY.register(name, { 
         `$effect`
      })
      return var10000 as Holder<MobEffect>
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, "superbwarfare")
      REGISTRY = var10000
   }
}

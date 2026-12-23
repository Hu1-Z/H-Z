package com.atsuishio.superbwarfare.init

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.item.alchemy.Potion
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredHolder
import net.neoforged.neoforge.registries.DeferredRegister
import org.jetbrains.annotations.NotNull

public object ModPotions {
   public final val POTIONS: DeferredRegister<Potion>

   @JvmField
   @NotNull
   public final val SHOCK: DeferredHolder<Potion, out Potion> = INSTANCE.registerPotion("superbwarfare_shock", { 
      Potion(arrayOf(MobEffectInstance(ModMobEffects.SHOCK, 100, 0)))
   })

   @JvmField
   @NotNull
   public final val STRONG_SHOCK: DeferredHolder<Potion, out Potion> = INSTANCE.registerPotion("superbwarfare_strong_shock", { 
      Potion(arrayOf(MobEffectInstance(ModMobEffects.SHOCK, 100, 1)))
   })

   @JvmField
   @NotNull
   public final val LONG_SHOCK: DeferredHolder<Potion, out Potion> = INSTANCE.registerPotion("superbwarfare_long_shock", { 
      Potion(arrayOf(MobEffectInstance(ModMobEffects.SHOCK, 400, 0)))
   })

   private fun registerPotion(id: String, potion: () -> Potion): DeferredHolder<Potion, out Potion> {
      val var10000: DeferredHolder = POTIONS.register(id, { 
         `$tmp0`() as Potion
      })
      return var10000
   }

   public fun register(bus: IEventBus) {
      POTIONS.register(bus)
   }

   @JvmStatic
   fun {
      val var10000: DeferredRegister = DeferredRegister.create(BuiltInRegistries.POTION, "superbwarfare")
      POTIONS = var10000
   }
}

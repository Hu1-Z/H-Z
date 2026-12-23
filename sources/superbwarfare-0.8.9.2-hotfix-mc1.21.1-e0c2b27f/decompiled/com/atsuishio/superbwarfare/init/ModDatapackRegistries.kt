package com.atsuishio.superbwarfare.init

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.perk.js.PerkDescriptor
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.neoforged.neoforge.registries.DataPackRegistryEvent.NewRegistry

public object ModDatapackRegistries {
   public final val PERKS_KEY: ResourceKey<Registry<PerkDescriptor>>

   public fun onNewRegistry(event: NewRegistry) {
      event.dataPackRegistry(PERKS_KEY, PerkDescriptor.Companion.CODEC)
   }

   @JvmStatic
   fun {
      val var10000: ResourceKey = ResourceKey.createRegistryKey(Mod.Companion.loc("sbw/perks"))
      PERKS_KEY = var10000
   }
}

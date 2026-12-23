package com.atsuishio.superbwarfare.compat

import com.atsuishio.superbwarfare.compat.clothconfig.ClothConfigHelper
import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.ModList
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent
import net.neoforged.fml.loading.FMLEnvironment

@EventBusSubscriber(modid = "superbwarfare")
public object CompatHolder {
   public const val DMV: String = "dreamaticvoyage"
   public const val VRC: String = "virtuarealcraft"
   public const val CLOTH_CONFIG: String = "cloth_config"
   public const val COLD_SWEAT: String = "cold_sweat"
   public const val REALCAMERA: String = "realcamera"
   public const val NET_MUSIC: String = "netmusic"
   public const val SABLE: String = "sable"

   @SubscribeEvent
   public fun onInterModEnqueue(event: InterModEnqueueEvent) {
      event.enqueueWork({ 
         INSTANCE.hasMod("cloth_config", { 
            if (FMLEnvironment.dist === Dist.CLIENT) {
               ClothConfigHelper.INSTANCE.registerScreen()
            }
         })
      })
   }

   public fun hasMod(modid: String, runnable: Runnable) {
      if (ModList.get().isLoaded(modid)) {
         runnable.run()
      }
   }
}

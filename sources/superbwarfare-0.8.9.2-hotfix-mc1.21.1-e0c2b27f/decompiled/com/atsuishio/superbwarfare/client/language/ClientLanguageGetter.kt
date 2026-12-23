package com.atsuishio.superbwarfare.client.language

import net.minecraft.client.resources.language.ClientLanguage
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.SimplePreparableReloadListener
import net.minecraft.util.profiling.ProfilerFiller
import net.neoforged.api.distmarker.Dist
import net.neoforged.api.distmarker.OnlyIn
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber([Dist.CLIENT])
public object ClientLanguageGetter {
   @JvmStatic
   public final lateinit var EN_US: ClientLanguage

   @SubscribeEvent
   public fun onResourcePackReload(event: RegisterClientReloadListenersEvent) {
      event.registerReloadListener(object : SimplePreparableReloadListener<ClientLanguage> {
         protected open fun prepare(pResourceManager: ResourceManager, pProfiler: ProfilerFiller): ClientLanguage {
            val var10000: ClientLanguage = ClientLanguage.loadFrom(pResourceManager, CollectionsKt.listOf("en_us"), false)
            return var10000
         }

         protected open fun apply(pObject: ClientLanguage, pResourceManager: ResourceManager, pProfiler: ProfilerFiller) {
            EN_US = pObject
         }
      } as PreparableReloadListener)
   }
}

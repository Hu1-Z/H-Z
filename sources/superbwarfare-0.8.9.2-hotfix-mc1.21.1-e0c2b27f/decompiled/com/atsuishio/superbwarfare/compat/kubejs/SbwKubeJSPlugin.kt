package com.atsuishio.superbwarfare.compat.kubejs

import com.atsuishio.superbwarfare.compat.kubejs.event.SbwKJSEventHandler
import dev.latvian.mods.kubejs.event.EventGroupRegistry
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin
import kotlin.jvm.internal.SourceDebugExtension
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.NeoForge

@SourceDebugExtension(["SMAP\nSbwKubeJSPlugin.kt\nKotlin\n*S Kotlin\n*F\n+ 1 SbwKubeJSPlugin.kt\ncom/atsuishio/superbwarfare/compat/kubejs/SbwKubeJSPlugin\n+ 2 Forge.kt\nthedarkcolour/kotlinforforge/neoforge/forge/ForgeKt\n*L\n1#1,13:1\n17#2:14\n*S KotlinDebug\n*F\n+ 1 SbwKubeJSPlugin.kt\ncom/atsuishio/superbwarfare/compat/kubejs/SbwKubeJSPlugin\n*L\n11#1:14\n*E\n"])
public class SbwKubeJSPlugin : KubeJSPlugin {
   public open fun registerEvents(registry: EventGroupRegistry) {
      registry.register(SbwKJSEventHandler.INSTANCE.GROUP)
      val var10000: IEventBus = NeoForge.EVENT_BUS
      var10000.register(SbwKJSEventHandler.INSTANCE)
   }
}

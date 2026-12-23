package com.atsuishio.superbwarfare.tools

import com.atsuishio.superbwarfare.Mod
import java.util.ArrayList
import java.util.HashSet
import java.util.function.Consumer
import kotlin.jvm.internal.SourceDebugExtension
import net.minecraft.server.packs.resources.PreparableReloadListener
import net.minecraft.server.packs.resources.ResourceManager
import net.minecraft.server.packs.resources.ResourceManagerReloadListener
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent
import org.apache.logging.log4j.Logger

public class ResourceOnceLogger {
   private final val logged: HashSet<Any> = HashSet()

   public fun log(obj: Any, logger: Consumer<Logger>) {
      if (!this.logged.contains(obj)) {
         this.logged.add(obj)
         logger.accept(Mod.LOGGER)
      }
   }

   @EventBusSubscriber(modid = "superbwarfare")
   public companion object {
      private final val INSTANCE: com.atsuishio.superbwarfare.tools.ResourceOnceLogger.ReloadListener
      private final val LOGGERS: ArrayList<ResourceOnceLogger?>

      @SubscribeEvent
      public fun onRegisterReloadListeners(event: RegisterClientReloadListenersEvent) {
         event.registerReloadListener(ResourceOnceLogger.INSTANCE as PreparableReloadListener)
      }
   }

   @SourceDebugExtension(["SMAP\nResourceOnceLogger.kt\nKotlin\n*S Kotlin\n*F\n+ 1 ResourceOnceLogger.kt\ncom/atsuishio/superbwarfare/tools/ResourceOnceLogger$ReloadListener\n+ 2 _Collections.kt\nkotlin/collections/CollectionsKt___CollectionsKt\n*L\n1#1,44:1\n1869#2,2:45\n*S KotlinDebug\n*F\n+ 1 ResourceOnceLogger.kt\ncom/atsuishio/superbwarfare/tools/ResourceOnceLogger$ReloadListener\n*L\n30#1:45,2\n*E\n"])
   internal class ReloadListener : ResourceManagerReloadListener {
      public open fun onResourceManagerReload(resourceManager: ResourceManager) {
         for (`element$iv` in ResourceOnceLogger.LOGGERS) {
            val it: ResourceOnceLogger = `element$iv` as ResourceOnceLogger
            if (`element$iv` as ResourceOnceLogger != null) {
               val var10000: HashSet = it.logged
               if (var10000 != null) {
                  var10000.clear()
               }
            }
         }
      }
   }
}

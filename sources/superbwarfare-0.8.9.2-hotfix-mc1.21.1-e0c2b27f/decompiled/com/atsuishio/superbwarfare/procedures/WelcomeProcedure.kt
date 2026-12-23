package com.atsuishio.superbwarfare.procedures

import com.atsuishio.superbwarfare.Mod
import java.util.stream.Stream
import net.neoforged.bus.api.Event
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.InterModComms.IMCMessage
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.fml.loading.LoadingModList
import net.neoforged.fml.loading.moddiscovery.ModFileInfo
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.apache.maven.artifact.versioning.DefaultArtifactVersion

@EventBusSubscriber
public object WelcomeProcedure {
   @SubscribeEvent
   public fun onFMLCommonSetup(event: FMLCommonSetupEvent?) {
      if (event != null) {
         this.execute(event as Event, event.getIMCStream())
      }
   }

   public fun execute(stream: Stream<IMCMessage?>?) {
      this.execute(null, stream)
   }

   private fun execute(event: Event?, stream: Stream<IMCMessage?>?) {
      if (event != null) {
         if (Mod.LOGGER != null) {
            val var13: WelcomeProcedure = this
            val var10000: Logger = if (Mod.LOGGER == null) Mod.LOGGER else LogManager.getLogger(Mod.class)
            val var10002: ModFileInfo = LoadingModList.get().getModFileById("superbwarfare")
            var10000.info(
               StringsKt.trimIndent(
                  "Now Loading...\n* This Mod used to be made by MCreator *\n  _____  ______  __          __ \n / ____| |  __ \\ \\ \\        / / \n| (___   | |__) | \\ \\  /\\  / /  \n \\___ \\  |  __ (   \\ \\/  \\/ /   \n ____) | | |__) |   \\  /\\  /    \n|_____/  |_____/     \\/  \\/\n* Superb Warfare - Version: ${DefaultArtifactVersion(
                     if (var10002 != null) var10002.versionString() else null
                  )} *\n                "
               )
            )
         }
      }
   }
}

package com.atsuishio.superbwarfare.event

import net.neoforged.api.distmarker.Dist
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.EventBusSubscriber
import net.neoforged.neoforge.event.ModMismatchEvent
import org.apache.maven.artifact.versioning.ArtifactVersion
import org.jetbrains.annotations.Nullable

@EventBusSubscriber([Dist.CLIENT])
public object ModVersionEventHandler {
   @JvmField
   @Nullable
   public final var previousVersion: ArtifactVersion?
      private set

   @JvmField
   @Nullable
   public final var currentVersion: ArtifactVersion?
      private set

   @SubscribeEvent
   public fun onModMismatch(event: ModMismatchEvent) {
      previousVersion = event.getPreviousVersion("superbwarfare")
      currentVersion = event.getCurrentVersion("superbwarfare")
   }
}

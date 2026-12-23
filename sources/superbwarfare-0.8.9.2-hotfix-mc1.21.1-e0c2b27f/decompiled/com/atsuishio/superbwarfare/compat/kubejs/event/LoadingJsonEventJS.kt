package com.atsuishio.superbwarfare.compat.kubejs.event

import com.atsuishio.superbwarfare.api.event.LoadingJsonEvent
import dev.latvian.mods.kubejs.event.KubeEvent

public class LoadingJsonEventJS(event: LoadingJsonEvent) : KubeEvent {
   public final val event: LoadingJsonEvent

   init {
      this.event = event
   }
}

package com.atsuishio.superbwarfare.compat.ponder

import com.atsuishio.superbwarfare.compat.ponder.GeneratedPonderSupport.Context
import net.createmod.ponder.api.scene.SceneBuilder

public inline fun SceneBuilder.ponder(context: Context = GeneratedPonderSupport.Context(), block: (PonderSupport) -> Unit): Context {
   block(PonderSupport(`$this$ponder`, context))
   return context
}

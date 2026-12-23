package com.atsuishio.superbwarfare.tools

import net.minecraft.world.damagesource.DamageSource
import net.minecraft.world.entity.Entity

public fun Entity?.forceHurt(source: DamageSource, damage: Float): Boolean {
   return `$this$forceHurt` != null && DamageHandler.doDamage(`$this$forceHurt`, source, damage)
}
